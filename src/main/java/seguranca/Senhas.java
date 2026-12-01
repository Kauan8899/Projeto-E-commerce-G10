package seguranca;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Senhas {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder BASE64 = Base64.getEncoder();
    private Senhas() {}

    public static String criar(String senha) {
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        return "pbkdf2-sha256$600000$" + BASE64.encodeToString(sal) + "$" + BASE64.encodeToString(derivar(senha, sal));
    }

    public static boolean conferir(String senha, String hash) {
        if (hash == null || senha == null) return false;
        String[] campos = hash.split("\\$", -1);
        if (campos.length != 4 || !campos[0].equals("pbkdf2-sha256") || !campos[1].equals("600000")) return false;
        try {
            byte[] sal = Base64.getDecoder().decode(campos[2]);
            return MessageDigest.isEqual(derivar(senha, sal), Base64.getDecoder().decode(campos[3]));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivar(String senha, byte[] sal) {
        PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), sal, 600000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }
}
