package rai.nexus.team_pulse.modules.email.event;

public record UserRegisteredEvent(
        Long userId,
        String email,
        String name,
        String rawToken
) {
}
