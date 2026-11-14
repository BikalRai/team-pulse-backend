package rai.nexus.team_pulse.modules.auth.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rai.nexus.team_pulse.common.config.response.ApiResponse;
import rai.nexus.team_pulse.modules.auth.dto.LoginRequestDto;
import rai.nexus.team_pulse.modules.auth.dto.LoginResponseDto;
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
}
