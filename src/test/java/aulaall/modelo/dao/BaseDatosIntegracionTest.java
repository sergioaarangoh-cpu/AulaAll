package aulaall.modelo.dao;

import aulaall.controlador.CatalogoControlador;
import aulaall.controlador.LecturaControlador;
import aulaall.controlador.LoginControlador;
import aulaall.modelo.entidades.Area;
import aulaall.modelo.entidades.Lectura;
import aulaall.modelo.entidades.Material;
import aulaall.modelo.entidades.Rol;
import aulaall.modelo.entidades.Usuario;
import aulaall.util.CifradoContrasenia;
import aulaall.util.SesionActual;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Pruebas funcionales contra la base de datos real (casos de éxito y de fallo de los RF).
 * Sólo se ejecutan si hay conexión con MySQL y existen áreas (scripts de src/main/resources/sql);
 * si no, se omiten. Crean sus propios usuarios y materiales y los borran al terminar.
 */
class BaseDatosIntegracionTest {

    private static final String SUFIJO = String.valueOf(System.currentTimeMillis());
    private static final String CORREO_ESTUDIANTE = "prueba.est." + SUFIJO + "@autonoma.edu.co";
    private static final String CORREO_DOCENTE = "prueba.doc." + SUFIJO + "@autonoma.edu.co";
    private static final String CORREO_DOCENTE2 = "prueba.doc2." + SUFIJO + "@autonoma.edu.co";
    private static final String CLAVE = "ClavePrueba2026";

    private static final UsuarioDAO usuarios = new UsuarioDAO();
    private static final MaterialDAO materiales = new MaterialDAO();
    private static final FavoritoDAO favoritos = new FavoritoDAO();
    private static final LecturaDAO lecturas = new LecturaDAO();

    private static int idEstudiante;
    private static int idDocente;
    private static int idDocente2;
    private static Area area;
    private static Material material;

    @BeforeAll
    static void preparar() throws SQLException {
        assumeTrue(ConexionBD.probarConexion(), "Sin conexión con MySQL: se omiten las pruebas de integración");
        List<Area> areas = new AreaDAO().listarTodas();
        assumeTrue(!areas.isEmpty(), "No hay áreas cargadas: ejecute 02_datos_prueba.sql");
        area = areas.get(0);

        idEstudiante = usuarios.registrar("Estudiante Prueba", CORREO_ESTUDIANTE, CifradoContrasenia.hashear(CLAVE), Rol.ESTUDIANTE);
        idDocente = usuarios.registrar("Docente Prueba", CORREO_DOCENTE, CifradoContrasenia.hashear(CLAVE), Rol.DOCENTE);
        idDocente2 = usuarios.registrar("Docente Dos", CORREO_DOCENTE2, CifradoContrasenia.hashear(CLAVE), Rol.DOCENTE);

        material = new Material(0, "Prueba Sistemas " + SUFIJO, "Texto de prueba ".repeat(50), 2, area, idDocente);
        materiales.insertar(material);
    }

    @AfterAll
    static void limpiar() throws SQLException {
        if (!ConexionBD.probarConexion()) {
            return;
        }
        try (Connection c = ConexionBD.getConexion()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE m FROM material m JOIN usuario u ON u.id_usuario = m.id_docente WHERE u.email LIKE ?")) {
                ps.setString(1, "prueba.%." + SUFIJO + "@autonoma.edu.co");
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM usuario WHERE email LIKE ?")) {
                ps.setString(1, "prueba.%." + SUFIJO + "@autonoma.edu.co");
                ps.executeUpdate();
            }
        }
        SesionActual.cerrar();
    }

    @Test
    void laContraseniaSeGuardaCifrada() throws SQLException {
        Usuario u = usuarios.buscarPorEmail(CORREO_ESTUDIANTE);
        assertNotNull(u);
        assertNotEquals(CLAVE, u.getContraseniaHash());
        assertTrue(u.getContraseniaHash().startsWith("$2a$"));
        assertTrue(u.esEstudiante());
    }

    @Test
    void loginCorrectoEIncorrecto() throws SQLException {
        LoginControlador login = new LoginControlador(usuarios);
        assertNotNull(login.autenticar(CORREO_ESTUDIANTE, CLAVE));
        assertNull(login.autenticar(CORREO_ESTUDIANTE, "ClaveIncorrecta"));
        assertNull(login.autenticar("noexiste." + SUFIJO + "@autonoma.edu.co", CLAVE));
    }

    @Test
    void registroRechazaCorreoRepetidoYContraseniaCorta() throws SQLException {
        LoginControlador login = new LoginControlador(usuarios);
        assertNotNull(login.registrar("X", CORREO_ESTUDIANTE, CLAVE, CLAVE));
        assertNotNull(login.registrar("X", "otro." + SUFIJO + "@autonoma.edu.co", "corta", "corta"));
    }

    @Test
    void catalogoBusquedaYFiltro() throws SQLException {
        List<Material> porTitulo = materiales.buscar("Prueba Sistemas " + SUFIJO, null);
        assertEquals(1, porTitulo.size());
        assertNull(porTitulo.get(0).getContenido(), "El listado no debe traer el contenido (RNF-01)");

        assertTrue(materiales.listarPorArea(area.getIdArea()).stream()
                .anyMatch(m -> m.getIdMaterial() == material.getIdMaterial()));

        CatalogoControlador catalogo = new CatalogoControlador();
        CatalogoControlador.ResultadoCatalogo sinResultados = catalogo.consultar("qwertyuiopasdfghjklñ", null);
        assertTrue(sinResultados.estaVacio());
        assertEquals(CatalogoControlador.MSG_SIN_RESULTADOS, sinResultados.mensajeVacio());
        // Los comodines de LIKE se buscan literalmente.
        assertTrue(materiales.buscar("%_%_%" + SUFIJO, null).isEmpty());
    }

    @Test
    void favoritosNoSeDuplican() throws SQLException {
        assertTrue(favoritos.agregar(idEstudiante, material.getIdMaterial()));
        assertFalse(favoritos.agregar(idEstudiante, material.getIdMaterial()), "No debe duplicarse (RF-08)");
        assertEquals(1, favoritos.listarPorUsuario(idEstudiante).size());
        assertTrue(favoritos.eliminar(idEstudiante, material.getIdMaterial()));
        assertTrue(favoritos.listarPorUsuario(idEstudiante).isEmpty());
    }

    @Test
    void progresoEHistorial() throws SQLException {
        lecturas.registrarApertura(idEstudiante, material.getIdMaterial());
        lecturas.guardarProgreso(idEstudiante, material.getIdMaterial(), 120);
        Lectura l = lecturas.obtener(idEstudiante, material.getIdMaterial());
        assertEquals(120, l.getPosicion());
        // Abrirlo de nuevo no borra la posición.
        lecturas.registrarApertura(idEstudiante, material.getIdMaterial());
        assertEquals(120, lecturas.obtener(idEstudiante, material.getIdMaterial()).getPosicion());
        assertFalse(lecturas.historial(idEstudiante).isEmpty());
    }

    @Test
    void retomarLecturaDesdeElControlador() throws SQLException {
        SesionActual.iniciar(usuarios.buscarPorEmail(CORREO_ESTUDIANTE));
        LecturaControlador lectura = new LecturaControlador();
        LecturaControlador.Apertura primera = lectura.abrir(material.getIdMaterial());
        assertTrue(primera.exitosa());
        lectura.guardarProgreso(material.getIdMaterial(), 300);
        LecturaControlador.Apertura segunda = lectura.abrir(material.getIdMaterial());
        assertEquals(300, segunda.posicionInicial());
        assertNull(segunda.aviso());

        LecturaControlador.Apertura inexistente = lectura.abrir(-1);
        assertFalse(inexistente.exitosa());
        assertEquals(LecturaControlador.MSG_NO_SE_PUDO_ABRIR, inexistente.aviso());
    }

    @Test
    void soloElAutorEditaYElimina() throws SQLException {
        Material otro = new Material(0, "Material ajeno " + SUFIJO, "Contenido", 1, area, idDocente2);
        materiales.insertar(otro);

        otro.setTitulo("Intento de cambio");
        assertFalse(materiales.actualizar(otro, idDocente), "Otro docente no puede editar (RF-13)");
        assertFalse(materiales.eliminar(otro.getIdMaterial(), idDocente), "Otro docente no puede eliminar (RF-14)");

        otro.setTitulo("Título actualizado " + SUFIJO);
        assertTrue(materiales.actualizar(otro, idDocente2));
        assertEquals("Título actualizado " + SUFIJO, materiales.buscarPorId(otro.getIdMaterial()).getTitulo());

        favoritos.agregar(idEstudiante, otro.getIdMaterial());
        assertTrue(materiales.eliminar(otro.getIdMaterial(), idDocente2));
        assertNull(materiales.buscarPorId(otro.getIdMaterial()));
        assertFalse(favoritos.existe(idEstudiante, otro.getIdMaterial()), "Se borra en cascada");
    }

    @Test
    void preferenciasDeLectura() throws SQLException {
        usuarios.actualizarPreferencias(idEstudiante, 24, "oscuro");
        Usuario u = usuarios.buscarPorEmail(CORREO_ESTUDIANTE);
        assertEquals(24, u.getTamanioLetra());
        assertEquals("oscuro", u.getTemaColor());
    }
}
