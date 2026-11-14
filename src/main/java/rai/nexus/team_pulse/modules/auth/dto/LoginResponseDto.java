package rai.nexus.team_pulse.modules.auth.dto;

import rai.nexus.team_pulse.modules.user.enums.Role;

import java.util.UUID;

public record LoginResponseDto(
    UUID id,
    String email,
    Role role,
    Boolean isActive
) {
}
