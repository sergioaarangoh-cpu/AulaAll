package aulaall.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Cifrado de contraseñas con BCrypt (RNF-02).
 * En la base de datos sólo se guarda el hash; la contraseña original nunca se almacena.
 */
public final class CifradoContrasenia {

    /** Costo de BCrypt: 2^10 iteraciones, buen equilibrio entre seguridad y velocidad. */
    private static final int COSTO = 10;

    private CifradoContrasenia() {
    }

    /**
     * Genera el hash de una contraseña.
     *
     * @param contrasenia contraseña en texto plano
     * @return hash BCrypt (60 caracteres, incluye la sal)
     * @throws IllegalArgumentException si la contraseña es {@code null}
     */
    public static String hashear(String contrasenia) {
        if (contrasenia == null) {
            throw new IllegalArgumentException("La contraseña no puede ser nula");
        }
        return BCrypt.hashpw(contrasenia, BCrypt.gensalt(COSTO));
    }

    /**
     * Verifica una contraseña contra el hash guardado.
     *
     * @param contrasenia contraseña escrita por el usuario
     * @param hash        hash guardado en la base de datos
     * @return {@code true} si coinciden; {@code false} si no coinciden o el hash no es válido
     */
    public static boolean verificar(String contrasenia, String hash) {
        if (contrasenia == null || hash == null || hash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(contrasenia, hash);
        } catch (IllegalArgumentException hashInvalido) {
            return false;
        }
    }
}
