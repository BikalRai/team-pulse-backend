package rai.nexus.team_pulse.modules.auth.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import rai.nexus.team_pulse.common.config.response.ApiResponse;
import rai.nexus.team_pulse.common.service.user.SecurityUser;
import rai.nexus.team_pulse.modules.auth.dto.LoggedInUserResponse;
import rai.nexus.team_pulse.modules.auth.dto.LoginRequestDto;
import rai.nexus.team_pulse.modules.auth.dto.LoginResponseDto;
import rai.nexus.team_pulse.modules.auth.dto.ForgotPasswordRequest;
import rai.nexus.team_pulse.modules.auth.service.AuthService;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDto>> login (
        @Valid @RequestBody LoginRequestDto dto,
        HttpServletRequest request,
        HttpServletResponse response
    ) {

        LoginResponseDto result = authService.authenticate(dto, response);

      return ResponseEntity.ok(
              ApiResponse.success(
                      "Authenticated successfully.",
                      result,
                      request
              )
      );
    };

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<Void>> refreshToken (
            @CookieValue(name = "refresh_token", required = false) String refreshToken,
            HttpServletResponse response,
            HttpServletRequest request
    ) {

        authService.refreshToken(refreshToken, response);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Token refreshed successfully",
                        null,
                        request
                )
        );
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<LoggedInUserResponse>> getLoggedInUser (
            @AuthenticationPrincipal SecurityUser user,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Logged in user retrieved successfully",
                        authService.getLoggedInUser(user),
                        request
                )
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword (
            @Valid @RequestBody ForgotPasswordRequest dto,
            HttpServletRequest request
    ) {
        authService.forgotPasswordRequest(dto.email());
        return ResponseEntity.ok(
                ApiResponse.success(
                        "If email exists, the reset url has been sent",
                        null,
                        request
                )
        );
    }
}
