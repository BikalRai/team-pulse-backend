package rai.nexus.team_pulse.modules.auth.dto;

import jakarta.validation.constraints.NotNull;

public record ForgotPasswordRequest(
        @NotNull(message = "Email is required") String email
) {
}
