package aulaall.controlador;

import aulaall.controlador.LecturaControlador.Tema;
import aulaall.modelo.entidades.Area;
import aulaall.modelo.entidades.Material;
import aulaall.modelo.entidades.Rol;
import aulaall.modelo.entidades.Usuario;
import aulaall.util.SesionActual;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de la lógica de los controladores que no necesita base de datos. */
class ControladoresTest {

    @TempDir
    Path carpeta;

    @AfterEach
    void cerrarSesion() {
        SesionActual.cerrar();
    }

    // ---------------- Catálogo (RF-02, RF-03, RF-04) ----------------

    @Test
    void mensajesDeCatalogoVacio() {
        assertEquals("Aún no hay material disponible", CatalogoControlador.mensajeSinResultados(false, false, 0));
        assertEquals("Aún no hay material disponible de esta área", CatalogoControlador.mensajeSinResultados(false, true, 5));
        assertEquals("No se encontraron resultados", CatalogoControlador.mensajeSinResultados(true, false, 5));
        assertEquals("No se encontraron resultados", CatalogoControlador.mensajeSinResultados(true, true, 5));
    }

    // ---------------- Lectura (RF-06, RF-07, RF-09) ----------------

    @Test
    void noSePuedeAgrandarMasDelMaximo() {
        LecturaControlador.AjusteTamanio ajuste = LecturaControlador.ajustarTamanio(32, 2);
        assertEquals(32, ajuste.tamanio());
        assertEquals(LecturaControlador.MSG_TAMANIO_MAXIMO, ajuste.aviso());
    }

    @Test
    void agrandarHastaElMaximoSinPasarse() {
        LecturaControlador.AjusteTamanio ajuste = LecturaControlador.ajustarTamanio(31, 2);
        assertEquals(32, ajuste.tamanio());
        assertNull(ajuste.aviso());
    }

    @Test
    void noSePuedeAchicarMenosDe16() {
        LecturaControlador.AjusteTamanio ajuste = LecturaControlador.ajustarTamanio(16, -2);
        assertEquals(16, ajuste.tamanio());
        assertNotNull(ajuste.aviso());
        assertEquals(20, LecturaControlador.ajustarTamanio(18, 2).tamanio());
    }

    @Test
    void retomaLaLecturaDondeQuedo() {
        LocalDateTime publicado = LocalDateTime.of(2026, 11, 1, 8, 0);
        LocalDateTime leido = LocalDateTime.of(2026, 11, 2, 8, 0);
        assertEquals(500, LecturaControlador.calcularPosicionInicial(500, 1000, leido, publicado));
        assertEquals(0, LecturaControlador.calcularPosicionInicial(0, 1000, leido, publicado));
    }

    @Test
    void siElMaterialCambioSeAbreDesdeElInicio() {
        LocalDateTime leido = LocalDateTime.of(2026, 11, 2, 8, 0);
        LocalDateTime editado = LocalDateTime.of(2026, 11, 3, 8, 0);
        // El texto es ahora más corto que la posición guardada.
        assertEquals(-1, LecturaControlador.calcularPosicionInicial(900, 400, leido, leido.minusDays(1)));
        // El docente reemplazó el contenido después de la última lectura.
        assertEquals(-1, LecturaControlador.calcularPosicionInicial(100, 400, leido, editado));
    }

    @Test
    void conversionEntreScrollYPosicion() {
        assertEquals(500, LecturaControlador.fraccionAPosicion(0.5, 1000));
        assertEquals(0, LecturaControlador.fraccionAPosicion(Double.NaN, 1000));
        assertEquals(1000, LecturaControlador.fraccionAPosicion(1.5, 1000));
        assertEquals(0.25, LecturaControlador.posicionAFraccion(250, 1000), 1e-9);
        assertEquals(0, LecturaControlador.posicionAFraccion(10, 0), 1e-9);
    }

    @Test
    void temasDesdeCodigoYContrasteMinimo() {
        assertEquals(Tema.OSCURO, Tema.desdeCodigo("oscuro"));
        assertEquals(Tema.AZUL, Tema.desdeCodigo("inexistente"));
        for (Tema t : Tema.values()) {
            double contraste = contraste(t.getTexto(), t.getFondo());
            assertTrue(contraste >= 4.5, "El tema " + t + " tiene contraste " + contraste + " (< 4.5:1, RNF-03)");
            assertTrue(contraste(t.getTitulo(), t.getFondo()) >= 4.5, "Título del tema " + t);
        }
    }

    // ---------------- Favoritos e historial (RF-08, RF-10) ----------------

    @Test
    void describeLaFechaDeLaUltimaLectura() {
        LocalDate hoy = LocalDate.of(2026, 11, 14);
        assertEquals("Leído hoy · 10:30",
                FavoritosControlador.describirFechaLectura(LocalDateTime.of(2026, 11, 14, 10, 30), hoy));
        assertEquals("Leído ayer · 16:15",
                FavoritosControlador.describirFechaLectura(LocalDateTime.of(2026, 11, 13, 16, 15), hoy));
        assertEquals("Leído el 23 de octubre · 09:00",
                FavoritosControlador.describirFechaLectura(LocalDateTime.of(2026, 10, 23, 9, 0), hoy));
    }

    // ---------------- Docente (RF-11, RF-12, RF-13) ----------------

    @Test
    void formularioSinAreaNoSeDejaGuardar() throws IOException {
        File txt = carpeta.resolve("m.txt").toFile();
        Files.writeString(txt.toPath(), "Contenido");
        DocenteControlador.ErroresFormulario errores =
                new DocenteControlador().validar("Título", null, txt, false);
        assertTrue(errores.hayErrores());
        assertEquals(DocenteControlador.MSG_SELECCIONA_AREA, errores.area());
        assertNull(errores.titulo());
        assertNull(errores.archivo());
    }

    @Test
    void alEditarElArchivoEsOpcional() {
        DocenteControlador.ErroresFormulario errores =
                new DocenteControlador().validar("Título", new Area(1, "Negocios"), null, true);
        assertFalse(errores.hayErrores());
        assertNotNull(new DocenteControlador().validar("Título", new Area(1, "Negocios"), null, false).archivo());
    }

    @Test
    void leeArchivosEnUtf8YWindows1252() throws IOException {
        File utf8 = carpeta.resolve("utf8.txt").toFile();
        Files.writeString(utf8.toPath(), "﻿Área de diseño\r\nLínea dos");
        DocenteControlador.ArchivoLeido leido = new DocenteControlador().leerArchivo(utf8);
        assertEquals("Área de diseño\nLínea dos", leido.contenido());
        assertEquals(1, leido.tiempoEstimado());

        File ansi = carpeta.resolve("ansi.txt").toFile();
        Files.write(ansi.toPath(), "Diseño y educación".getBytes(Charset.forName("windows-1252")));
        assertEquals("Diseño y educación", new DocenteControlador().leerArchivo(ansi).contenido());
    }

    @Test
    void archivoSoloConEspaciosSeRechaza() throws IOException {
        File blanco = carpeta.resolve("blanco.txt").toFile();
        Files.writeString(blanco.toPath(), "   \n\n  ");
        assertThrows(IOException.class, () -> new DocenteControlador().leerArchivo(blanco));
    }

    @Test
    void soloElAutorPuedeModificarSuMaterial() {
        Usuario docente = new Usuario(7, "Docente", "docente@autonoma.edu.co", new Rol(2, Rol.DOCENTE));
        SesionActual.iniciar(docente);
        DocenteControlador controlador = new DocenteControlador();
        Material propio = new Material(1, "Propio", null, 3, new Area(1, "Negocios"), 7);
        Material ajeno = new Material(2, "Ajeno", null, 3, new Area(1, "Negocios"), 8);
        assertTrue(controlador.puedeModificar(propio));
        assertFalse(controlador.puedeModificar(ajeno));
    }

    // Contraste WCAG 2.1 entre dos colores #RRGGBB.
    private static double contraste(String a, String b) {
        double la = luminancia(a);
        double lb = luminancia(b);
        return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
    }

    private static double luminancia(String hex) {
        int rgb = Integer.parseInt(hex.substring(1), 16);
        double r = canal((rgb >> 16) & 0xff);
        double g = canal((rgb >> 8) & 0xff);
        double bl = canal(rgb & 0xff);
        return 0.2126 * r + 0.7152 * g + 0.0722 * bl;
    }

    private static double canal(int c) {
        double s = c / 255.0;
        return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    }
}
