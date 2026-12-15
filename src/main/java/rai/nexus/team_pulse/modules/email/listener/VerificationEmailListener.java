package rai.nexus.team_pulse.modules.email.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import rai.nexus.team_pulse.common.config.security.VerificationTokenGenerator;
import rai.nexus.team_pulse.modules.email.event.UserRegisteredEvent;

@Component
@RequiredArgsConstructor
public class VerificationEmailListener {

    private final VerificationTokenGenerator verificationTokenGenerator;

    @TransactionalEventListener()
    public void sendEmail(UserRegisteredEvent event) {
        String email = event.email();
        String userId = event.userId();

        // generate token
        String token = verificationTokenGenerator.generateRawToken();

        // hash token
        String hashedToken = verificationTokenGenerator.hash(token);

        String verificationUrl = "https://teampulse.com/verify?token=" + token;
    }
}
