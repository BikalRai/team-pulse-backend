package rai.nexus.team_pulse.modules.auth.service;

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
import rai.nexus.team_pulse.common.config.exception.ResourceNotFoundException;
import rai.nexus.team_pulse.common.config.jwt.CookieEncryptionUtil;
import rai.nexus.team_pulse.common.config.jwt.JwtService;
import rai.nexus.team_pulse.common.service.user.SecurityUser;
import rai.nexus.team_pulse.modules.auth.dto.LoginRequestDto;
import rai.nexus.team_pulse.modules.auth.dto.LoginResponseDto;
import rai.nexus.team_pulse.modules.user.entity.User;
import rai.nexus.team_pulse.modules.user.repository.UserRepository;
import rai.nexus.team_pulse.modules.user.service.UserService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;

@RequiredArgsConstructor
@Slf4j
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final UserService userService;
    private final CookieEncryptionUtil cookieEncryptionUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public LoginResponseDto authenticate(
            LoginRequestDto dto,
            HttpServletResponse response
    ) {

        // check if user exists
        User user = userRepository.findByEmail(dto.email().trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        // validate account status
        if (user.getIsActive() == false) {
            throw new AccessDeniedException(
                    "Your account is currently inactive. Please contact the administrator."
            );
        }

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
            throw new BadCredentialsException("Invalid credentials");
        } catch (Exception e) {
            log.error("Authentication failed: {}", e.getMessage());
            throw e;
        }

        SecurityUser securedUser = SecurityUser.from(user);

        // generate tokens
        log.debug("Generating secure access and refresh token pairs...");
        String accessToken = jwtService.generateAccessToken(securedUser);
        String refreshToken = jwtService.generateRefreshToken(securedUser);

        // attach token to cookies
        ResponseCookie accessCookie = createCookie(accessToken, "access_token", "/");
        ResponseCookie refreshCookie = createCookie(refreshToken, "refresh_token", "/api/v1/auth/refresh");

        setCookieHeader(accessCookie.toString(), response);

        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

        return new LoginResponseDto(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getIsActive()
        );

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
