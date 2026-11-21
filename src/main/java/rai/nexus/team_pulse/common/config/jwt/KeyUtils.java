package rai.nexus.team_pulse.common.config.jwt;


import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class KeyUtils {

    private static final String KEY_ALGORITHM = "AES";

    private KeyUtils() {}

    public static byte[] decodeBase64Secret(String base64Secret) {
        return Base64.getDecoder().decode(base64Secret);
    }

    public static boolean isValidAesKeyLength(byte[] secretBytes) {
        return secretBytes.length == 16 || secretBytes.length == 24 || secretBytes.length == 32;
    }

    public static SecretKeySpec toAesKeyStrict(String base64Secret) {
        byte[] bytes = decodeBase64Secret(base64Secret);

        if(!isValidAesKeyLength(bytes)) {
            throw new IllegalStateException("JWT encryption secret must decode to 16/24/32 bytes, got +" + bytes.length);
        }

        return new SecretKeySpec(bytes, KEY_ALGORITHM);
    }

    public static SecretKeySpec toAesKeyDerived(String secret) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(secret.getBytes(StandardCharsets.UTF_8));

            return new SecretKeySpec(digest, KEY_ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is not available", e);
        }
    }
}
