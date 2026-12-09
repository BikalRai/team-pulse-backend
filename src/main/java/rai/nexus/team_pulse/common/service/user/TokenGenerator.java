package rai.nexus.team_pulse.common.service.user;

import lombok.RequiredArgsConstructor;

import java.security.SecureRandom;
import java.util.Base64;

public class TokenGenerator {

    private static final SecureRandom random = new SecureRandom();

    // url safe encoder avoids '+', '/', and '=' characters that break links
    private static final Base64.Encoder urlEncoder = Base64.getUrlEncoder().withoutPadding();

    public static String generateToken() {

        byte[] randomBytes = new byte[32];
        random.nextBytes(randomBytes);

        return urlEncoder.encodeToString(randomBytes);
    }
}
