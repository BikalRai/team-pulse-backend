package rai.nexus.team_pulse.modules.email.event;

public record UserRegisteredEvent(
        String userId,
        String email
) {
}
