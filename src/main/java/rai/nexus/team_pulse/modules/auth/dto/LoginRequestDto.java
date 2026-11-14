package rai.nexus.team_pulse.modules.auth.dto;

public record LoginRequestDto (
        String email,
        String password
) {
}
