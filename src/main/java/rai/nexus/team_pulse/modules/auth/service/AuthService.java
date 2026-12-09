package rai.nexus.team_pulse.modules.auth.service;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rai.nexus.team_pulse.common.config.exception.BadRequestException;
import rai.nexus.team_pulse.common.config.exception.UnauthorizedException;
import rai.nexus.team_pulse.common.config.jwt.CookieEncryptionUtil;
import rai.nexus.team_pulse.common.config.jwt.JwtService;
import rai.nexus.team_pulse.common.service.user.SecurityUser;
import rai.nexus.team_pulse.common.service.user.TokenGenerator;
import rai.nexus.team_pulse.modules.auth.dto.LoggedInUserResponse;
import rai.nexus.team_pulse.modules.auth.dto.LoginRequestDto;
import rai.nexus.team_pulse.modules.auth.dto.LoginResponseDto;
import rai.nexus.team_pulse.modules.auth.entity.PasswordResetToken;
import rai.nexus.team_pulse.modules.auth.entity.RefreshToken;
import rai.nexus.team_pulse.modules.auth.repository.PasswordResetTokenRepository;
import rai.nexus.team_pulse.modules.auth.repository.RefreshTokenRepository;
import rai.nexus.team_pulse.modules.user.entity.User;
import rai.nexus.team_pulse.modules.user.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Service
public class AuthService {

    private static final String INVALID_REFRESH = "Invalid refresh token";

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final CookieEncryptionUtil cookieEncryptionUtil;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    @Transactional
    public LoginResponseDto authenticate(
            LoginRequestDto dto,
            HttpServletResponse response
    ) {

        // check if user exists
        User user = userRepository.findByEmail(dto.email().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        // validate password
        try {
            log.debug("Validating password authentication...");
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            dto.email(),
                            dto.password()
                    )
            );
        } catch (BadCredentialsException e) {
            log.warn("Authentication failed: Invalid credentials");
            throw new BadCredentialsException("Invalid email or password");
        } catch (Exception e) {
            log.error("Authentication failed: {}", e.getMessage());
            throw e;
        }

        // validate account status
        if (user.getIsActive() == false) {
            throw new AccessDeniedException(
                    "Your account is currently inactive. Please contact the administrator."
            );
        }

        SecurityUser securedUser = SecurityUser.from(user);

        // generate tokens
        log.debug("Generating secure access and refresh token pairs...");
        String accessToken = jwtService.generateAccessToken(securedUser);
        String refreshToken = jwtService.generateRefreshToken(securedUser);

        // attach token to cookies
        ResponseCookie accessCookie = createCookie(accessToken, "access_token", "/");
        ResponseCookie refreshCookie = createCookie(refreshToken, "refresh_token", "/api/v1/auth/refresh-token");

        // set the expiry date of the refresh token
        Instant expiry = jwtService.extractExpiration(refreshToken);

        // save the hashed refresh token in the DB
        refreshTokenRepository.save(new RefreshToken(user, hashToken(refreshToken), expiry));

        setCookieHeader(accessCookie.toString(), response);

        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

        log.info("User authenticated successfully");

        return new LoginResponseDto(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getIsActive()
        );
    }

    @Transactional
    public void refreshToken(String refreshToken, HttpServletResponse response) {
        // check if the refresh token is null or blank
        if(refreshToken == null || refreshToken.isBlank()) {
            throw new UnauthorizedException(INVALID_REFRESH);
        }

        String decryptedRefreshToken;

        try {
            decryptedRefreshToken = cookieEncryptionUtil.decryptToken(refreshToken);
        } catch (Exception e) {
            log.warn("Failed to decrypt refresh token: {}", e.getMessage());
            throw new UnauthorizedException(INVALID_REFRESH);
        }

        // check for signature, expiry and token type
        try {
            if(!jwtService.isRefreshToken(decryptedRefreshToken)) {
                throw new UnauthorizedException(INVALID_REFRESH);
            }
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthorizedException(INVALID_REFRESH);
        }

        // check if token exists in DB, is not revoked, not expired
        RefreshToken storedRefreshToken = refreshTokenRepository.findByTokenHashed(hashToken(decryptedRefreshToken))
                .orElseThrow(() -> new UnauthorizedException(INVALID_REFRESH));

        if(storedRefreshToken.getRevoked() || storedRefreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException(INVALID_REFRESH);
        }

        // still allow user in
        User user = storedRefreshToken.getUser();
        SecurityUser securedUser = SecurityUser.from(user);

        if(!securedUser.isEnabled() || !securedUser.isAccountNonLocked()) {
            throw new UnauthorizedException(INVALID_REFRESH);
        }

        // rotate, retire the old token, issue a new pair
        storedRefreshToken.setRevoked(true);

        // generate tokens
        log.debug("Generating secure access and refresh token pairs...");
        String newAccessToken = jwtService.generateAccessToken(securedUser);
        String newRefreshToken = jwtService.generateRefreshToken(securedUser);

        ResponseCookie accessCookie = createCookie(newAccessToken, "access_token", "/");
        ResponseCookie refreshCookie = createCookie(newRefreshToken, "refresh_token", "/api/v1/auth/refresh-token");

        Instant expiry = jwtService.extractExpiration(newRefreshToken);

        refreshTokenRepository.save(new RefreshToken(user, hashToken(newRefreshToken), expiry));

        setCookieHeader(accessCookie.toString(), response);

        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }

    @Transactional(readOnly = true)
    public LoggedInUserResponse getLoggedInUser(
            SecurityUser user
    ) {
        User existingUser = userRepository.findByEmail(user.getUsername())
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        return new LoggedInUserResponse(
                existingUser.getId(),
                existingUser.getEmail(),
                existingUser.getRole(),
                existingUser.getIsActive(),
                existingUser.getCreatedAt()
        );
    }

    @Transactional
    public void forgotPasswordRequest(String email) {

        Optional<User> userOpt = userRepository.findByEmail(email);

        if(userOpt.isEmpty()) {
            return;
        }

        User user =  userOpt.get();

        // find all existing tokens if exists
        List<PasswordResetToken> existingTokens = passwordResetTokenRepository.findAllByUserAndConsumedAtIsNull(user);

        // invalidate all existing
        for(PasswordResetToken token : existingTokens) {
            token.setConsumedAt(Instant.now());
        }
        passwordResetTokenRepository.saveAll(existingTokens);

        // create new token
        String token = TokenGenerator.generateToken();
        String hashedToken = hashToken(token);

        PasswordResetToken newToken = new PasswordResetToken();
        newToken.setTokenHashed(hashedToken);
        newToken.setUser(user);
        newToken.setExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES));

        PasswordResetToken savedToken = passwordResetTokenRepository.save(newToken);

        // set url
        String resetUrl = "http://frontend-url/reset-password?token=" + token;

    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not found", e);
        }
    }

    private void setCookieHeader(
            String cookie,
            HttpServletResponse response
    ) {
        response.setHeader(HttpHeaders.SET_COOKIE, cookie);
    }

    private ResponseCookie clearCookie(
            String name,
            String path
    ) {
        return ResponseCookie
                .from(name, "")
                .httpOnly(true)
                .secure(true)
                .path(path)
                .maxAge(0)
                .sameSite("Strict")
                .build();
    }


    private ResponseCookie createCookie(
            String token,
            String tokenType,
            String path
    ) {
        Duration maxAge = Duration.between(Instant.now(), jwtService.extractExpiration(token));

        String encryptedToken = cookieEncryptionUtil.encryptToken(token);

        return ResponseCookie
                .from(tokenType, encryptedToken)
                .httpOnly(true)
                .secure(false)
                .path(path)
                .maxAge(maxAge)
                .sameSite("Lax")
                .build();
    }

}
