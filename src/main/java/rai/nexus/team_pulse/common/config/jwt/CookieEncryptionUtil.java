package rai.nexus.team_pulse.common.config.jwt;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@RequiredArgsConstructor
@Component
public class CookieEncryptionUtil {

    private final JwtProperties jwtProperties;

    public String encryptToken(String token) {
        try {
            SecretKeySpec secretKey = new SecretKeySpec(
                    jwtProperties.getEncryptionSecret()
                    .getBytes(StandardCharsets.UTF_8), jwtProperties.getEncryptionAlgorithm()
            );
            Cipher cipher = Cipher.getInstance(jwtProperties.getEncryptionAlgorithm());
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);

            byte[] encryptedBytes = cipher.doFinal(token.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to encrypt token", e);
        }
    }

    public String decryptToken(String encryptedToken) {
        try {
            SecretKeySpec secretKey = new SecretKeySpec(
                    jwtProperties.getEncryptionSecret()
                            .getBytes(StandardCharsets.UTF_8), jwtProperties.getEncryptionAlgorithm()
            );
            Cipher cipher = Cipher.getInstance(jwtProperties.getEncryptionAlgorithm());
            cipher.init(Cipher.DECRYPT_MODE, secretKey);

            byte[] decodedBytes = Base64.getDecoder().decode(encryptedToken);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to decrypt token", e);
        }
    }
}
