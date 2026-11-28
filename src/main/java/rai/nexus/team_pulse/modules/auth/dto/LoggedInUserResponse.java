package rai.nexus.team_pulse.modules.auth.dto;

import rai.nexus.team_pulse.modules.user.enums.Role;

import java.time.Instant;
import java.util.UUID;

public record LoggedInUserResponse(
        UUID id,
        String email,
        Role role,
        Boolean isActive,
        Instant createdAt
) {
}
