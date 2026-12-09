package aulaall.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del cifrado hash de contraseñas.
 *
 * @author Sergio Arango y Juan Echeverri
 * @version 1.0
 */
class CifradoContraseniaTest {

    @Test
    void elHashNoEsLaContraseniaEnTextoPlano() {
        String hash = CifradoContrasenia.hashear("MiClave2026");
        assertNotEquals("MiClave2026", hash);
        assertFalse(hash.contains("MiClave2026"));
        assertTrue(hash.startsWith("$2a$"), "Debe ser un hash BCrypt");
    }

    @Test
    void verificaLaContraseniaCorrecta() {
        String hash = CifradoContrasenia.hashear("MiClave2026");
        assertTrue(CifradoContrasenia.verificar("MiClave2026", hash));
        assertFalse(CifradoContrasenia.verificar("OtraClave2026", hash));
    }

    @Test
    void dosHashesDeLaMismaContraseniaSonDistintos() {
        assertNotEquals(CifradoContrasenia.hashear("MiClave2026"), CifradoContrasenia.hashear("MiClave2026"));
    }

    @Test
    void hashInvalidoONuloNoLanzaExcepcion() {
        assertFalse(CifradoContrasenia.verificar("algo", "no-es-un-hash"));
        assertFalse(CifradoContrasenia.verificar("algo", null));
        assertFalse(CifradoContrasenia.verificar(null, "$2a$10$abc"));
    }
}
