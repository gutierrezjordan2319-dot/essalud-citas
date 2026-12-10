package pe.edu.utp.essalud.util;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Hash de contrasenas con PBKDF2 (incluido en el JDK, no requiere librerias externas). */
public final class Seguridad {
    private static final int ITERACIONES = 65_536;
    private static final int BITS = 256;

    private Seguridad() { }

    public static String hash(String password) {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal) + ":" + Base64.getEncoder().encodeToString(derivar(password, sal));
    }

    public static boolean verificar(String password, String almacenado) {
        try {
            String[] partes = almacenado.split(":");
            byte[] sal = Base64.getDecoder().decode(partes[0]);
            byte[] esperado = Base64.getDecoder().decode(partes[1]);
            byte[] actual = derivar(password, sal);
            return java.security.MessageDigest.isEqual(esperado, actual);
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static byte[] derivar(String password, byte[] sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), sal, ITERACIONES, BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo calcular el hash de la contrasena", e);
        }
    }
}
