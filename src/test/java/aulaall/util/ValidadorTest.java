package aulaall.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de las validaciones de datos.
 *
 * @author Sergio Arango y Juan Echeverri
 * @version
 */
class ValidadorTest {

    @TempDir
    Path carpeta;

    @Test
    void aceptaCorreoInstitucional() {
        assertNull(Validador.validarCorreo("estudiante@autonoma.edu.co"));
        assertNull(Validador.validarCorreo("  Docente.Prueba@AUTONOMA.edu.co "));
    }

    @Test
    void rechazaCorreoNoInstitucional() {
        assertNotNull(Validador.validarCorreo("alguien@gmail.com"));
        assertNotNull(Validador.validarCorreo("alguien@otra.edu.co"));
        assertNotNull(Validador.validarCorreo("sin-arroba"));
        assertNotNull(Validador.validarCorreo(""));
    }

    @Test
    void contraseniaDeMenosDeOchoCaracteresSeRechazaIndicandoElMinimo() {
        String error = Validador.validarContrasenia("1234567");
        assertNotNull(error);
        assertTrue(error.contains("8"), "El mensaje debe indicar que 8 es el mínimo (RNF-02)");
        assertNull(Validador.validarContrasenia("12345678"));
    }

    @Test
    void tituloObligatorioYConLongitudMaxima() {
        assertNotNull(Validador.validarTitulo("   "));
        assertNotNull(Validador.validarTitulo("x".repeat(151)));
        assertNull(Validador.validarTitulo("Límites y continuidad"));
    }

    @Test
    void archivoConFormatoNoPermitidoSeRechaza() throws IOException {
        File pdf = carpeta.resolve("libro.pdf").toFile();
        Files.writeString(pdf.toPath(), "contenido");
        String error = Validador.validarArchivoMaterial(pdf);
        assertNotNull(error);
        assertTrue(error.toLowerCase().contains("formato"));
    }

    @Test
    void archivoDemasiadoGrandeIndicaElTamanioLimite() throws IOException {
        File grande = carpeta.resolve("grande.txt").toFile();
        Files.write(grande.toPath(), "a".repeat(70 * 1024).getBytes(StandardCharsets.UTF_8));
        String error = Validador.validarArchivoMaterial(grande);
        assertNotNull(error);
        assertTrue(error.contains("60 KB"), "Debe indicar el tamaño límite (RF-11): " + error);
    }

    @Test
    void archivoDeTextoValido() throws IOException {
        File txt = carpeta.resolve("material.TXT").toFile();
        Files.writeString(txt.toPath(), "Hola mundo");
        assertNull(Validador.validarArchivoMaterial(txt));
    }

    @Test
    void archivoVacioSeRechaza() throws IOException {
        File vacio = carpeta.resolve("vacio.txt").toFile();
        Files.writeString(vacio.toPath(), "");
        assertNotNull(Validador.validarArchivoMaterial(vacio));
    }

    @Test
    void limitesDeTamanioDeLetra() {
        assertFalse(Validador.esTamanioLetraValido(15));
        assertTrue(Validador.esTamanioLetraValido(16));
        assertTrue(Validador.esTamanioLetraValido(32));
        assertFalse(Validador.esTamanioLetraValido(33));
    }

    @Test
    void sistemaOperativoCompatible() {
        assertTrue(Validador.esSistemaOperativoCompatible("Windows 10"));
        assertTrue(Validador.esSistemaOperativoCompatible("Windows 11"));
        assertFalse(Validador.esSistemaOperativoCompatible("Linux"));
        assertFalse(Validador.esSistemaOperativoCompatible("Mac OS X"));
        assertFalse(Validador.esSistemaOperativoCompatible("Windows 7"));
        assertFalse(Validador.esSistemaOperativoCompatible(null));
    }

    @Test
    void estimaTiempoDeLecturaMinimoUnMinuto() {
        assertEquals(1, Validador.estimarTiempoLectura("pocas palabras"));
        assertEquals(1, Validador.estimarTiempoLectura(""));
        assertEquals(3, Validador.estimarTiempoLectura("palabra ".repeat(450)));
    }
}
