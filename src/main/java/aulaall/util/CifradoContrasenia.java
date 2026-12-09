package aulaall.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Cifrado de contraseñas con BCrypt (RNF-02).
 *
 * @author Sergio Arango y Juan Echeverri
 * @version 1.0
 */
public final class CifradoContrasenia {

    private static final int COSTO = 10;

    private CifradoContrasenia() {
    }

    /**
     * Genera el hash de una contraseña.
     *
     * @param contrasenia contraseña en texto plano
     * @return hash BCrypt (60 caracteres, incluye la sal)
     * @throws IllegalArgumentException si la contraseña es null
     */
    public static String hashear(String contrasenia) {
        if (contrasenia == null) {
            throw new IllegalArgumentException("La contraseña no puede ser nula");
        }
        return BCrypt.hashpw(contrasenia, BCrypt.gensalt(COSTO));
    }

    /**
     * Verifica una contraseña contra el hash
     *
     * @param contrasenia contraseña escrita por el usuario
     * @param hash hash guardado en la base de datos
     * @return true si coinciden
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
