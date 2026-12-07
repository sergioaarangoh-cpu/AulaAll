package aulaall;

import aulaall.modelo.dao.ConexionBD;
import aulaall.modelo.entidades.Material;
import aulaall.modelo.entidades.Usuario;
import aulaall.util.SesionActual;
import aulaall.util.Validador;
import aulaall.vista.Componentes;
import aulaall.vista.FormularioMaterial;
import aulaall.vista.VentanaCatalogo;
import aulaall.vista.VentanaDocente;
import aulaall.vista.VentanaFavoritosHistorial;
import aulaall.vista.VentanaLectura;
import aulaall.vista.VentanaLogin;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.function.Supplier;

/**
 * Aplicación JavaFX de AulaAll: crea la ventana, verifica el sistema operativo (RNF-04)
 * y la conexión con la base de datos, y se encarga de navegar entre pantallas.
 */
public class AulaAllApp extends Application {

    /** Propiedad para omitir la verificación de sistema operativo (sólo para desarrollo). */
    public static final String PROPIEDAD_OMITIR_SO = "aulaall.omitirVerificacionSO";

    private static final String HOJA_ESTILOS = "/estilos/aulaall.css";
    private static final String[] FUENTES_LEXEND = {
            "/fuentes/Lexend-Regular.ttf", "/fuentes/Lexend-Bold.ttf", "/fuentes/Lexend-SemiBold.ttf"};

    private static Stage escenario;
    private static Scene escena;
    private static boolean lexendDisponible;
    /** Acción a ejecutar antes de salir de la pantalla actual (por ejemplo, guardar el progreso de lectura). */
    private static Runnable alSalirDePantalla;
    /** Acción para cancelar una carga de archivo en curso. */
    private static Runnable cancelarCarga;

    @Override
    public void start(Stage stage) {
        escenario = stage;

        // RNF-04: la aplicación sólo es compatible con Windows 10 y 11.
        if (!Boolean.getBoolean(PROPIEDAD_OMITIR_SO)
                && !Validador.esSistemaOperativoCompatible(System.getProperty("os.name"))) {
            Componentes.mostrarError("Sistema no compatible",
                    "AulaAll sólo es compatible con Windows 10 y Windows 11.\nSistema detectado: "
                            + System.getProperty("os.name"));
            Platform.exit();
            return;
        }

        cargarFuentes();
        escena = new Scene(new javafx.scene.layout.StackPane(), 1180, 760);
        URL css = AulaAllApp.class.getResource(HOJA_ESTILOS);
        if (css != null) {
            escena.getStylesheets().add(css.toExternalForm());
        }
        aplicarFuente(escena);

        stage.setTitle("AulaAll");
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.setScene(escena);
        stage.setOnCloseRequest(evento -> {
            if (!confirmarSalidaConCarga()) {
                evento.consume();
                return;
            }
            ejecutarSalidaDePantalla();
        });

        mostrarLogin();
        stage.show();

        if (!ConexionBD.probarConexion()) {
            Componentes.mostrarError("Sin conexión con la base de datos",
                    "No se pudo conectar con MySQL en:\n" + ConexionBD.getUrl()
                            + "\n\nVerifica que el servidor esté encendido, que exista la base de datos "
                            + "'aulaall' (scripts en src/main/resources/sql) y que el usuario y la "
                            + "contraseña estén en el archivo aulaall-db.properties.");
        }
    }

    // ------------------------------------------------------------------
    // Navegación
    // ------------------------------------------------------------------

    /** Muestra la pantalla de inicio de sesión. */
    public static void mostrarLogin() {
        cambiarRaiz(() -> new VentanaLogin().construir(), "AulaAll - Iniciar sesión");
    }

    /** Muestra la pantalla principal según el rol del usuario con sesión iniciada (RF-01). */
    public static void mostrarPantallaPrincipal() {
        Usuario u = SesionActual.getUsuario();
        if (u == null) {
            mostrarLogin();
        } else if (u.esDocente()) {
            mostrarDocente();
        } else {
            mostrarCatalogo("");
        }
    }

    /**
     * Muestra el catálogo del estudiante.
     *
     * @param busqueda texto de búsqueda inicial (puede ser vacío)
     */
    public static void mostrarCatalogo(String busqueda) {
        cambiarRaiz(() -> new VentanaCatalogo(busqueda).construir(), "AulaAll - Catálogo");
    }

    /**
     * Muestra la pantalla de favoritos e historial.
     *
     * @param historial {@code true} para abrir en la pestaña de historial
     */
    public static void mostrarFavoritosHistorial(boolean historial) {
        cambiarRaiz(() -> new VentanaFavoritosHistorial(historial).construir(), "AulaAll - Tus materiales");
    }

    /**
     * Abre un material en modo lectura sin distracciones (RF-05).
     *
     * @param idMaterial material a abrir
     * @param alVolver   pantalla a la que se regresa al cerrar la lectura
     */
    public static void mostrarLectura(int idMaterial, Runnable alVolver) {
        cambiarRaiz(() -> new VentanaLectura(idMaterial, alVolver).construir(), "AulaAll - Lectura");
    }

    /** Muestra la pantalla principal del docente. */
    public static void mostrarDocente() {
        cambiarRaiz(() -> new VentanaDocente().construir(), "AulaAll - Mis materiales");
    }

    /**
     * Muestra el formulario para subir o editar material.
     *
     * @param material material a editar, o {@code null} para subir uno nuevo
     */
    public static void mostrarFormularioMaterial(Material material) {
        cambiarRaiz(() -> new FormularioMaterial(material).construir(),
                material == null ? "AulaAll - Subir material" : "AulaAll - Editar material");
    }

    /**
     * Cierra la sesión y vuelve al inicio de sesión (RF-15). Si se está subiendo un archivo,
     * avisa que se perderá la carga y pide confirmación.
     */
    public static void cerrarSesion() {
        if (!confirmarSalidaConCarga()) {
            return;
        }
        ejecutarSalidaDePantalla();
        SesionActual.cerrar();
        mostrarLogin();
    }

    /**
     * Registra lo que se debe hacer antes de salir de la pantalla actual o cerrar la ventana.
     *
     * @param accion acción a ejecutar (por ejemplo, guardar el progreso de lectura)
     */
    public static void setAlSalirDePantalla(Runnable accion) {
        alSalirDePantalla = accion;
    }

    /**
     * Registra cómo cancelar la carga de archivo en curso.
     *
     * @param accion acción de cancelación, o {@code null} cuando termina la carga
     */
    public static void setCancelarCarga(Runnable accion) {
        cancelarCarga = accion;
    }

    /** @return la ventana principal. */
    public static Stage getEscenario() {
        return escenario;
    }

    /** @return {@code true} si la fuente Lexend se cargó desde los recursos. */
    public static boolean isLexendDisponible() {
        return lexendDisponible;
    }

    private static boolean confirmarSalidaConCarga() {
        if (!SesionActual.isCargaEnCurso()) {
            return true;
        }
        boolean continuar = Componentes.confirmar("Hay una carga en curso",
                "Se está subiendo un archivo. Si sales ahora se perderá la carga.\n¿Deseas continuar?",
                "Sí, salir", "No, seguir subiendo");
        if (continuar && cancelarCarga != null) {
            cancelarCarga.run();
            cancelarCarga = null;
        }
        return continuar;
    }

    private static void ejecutarSalidaDePantalla() {
        Runnable accion = alSalirDePantalla;
        alSalirDePantalla = null;
        if (accion != null) {
            accion.run();
        }
    }

    /**
     * Cambia la pantalla visible. Primero se ejecuta la acción de salida de la pantalla anterior
     * (por ejemplo, guardar el progreso) y después se construye la nueva, para que ésta vea los datos al día.
     */
    private static void cambiarRaiz(Supplier<Parent> constructor, String titulo) {
        ejecutarSalidaDePantalla();
        escena.setRoot(constructor.get());
        escenario.setTitle(titulo);
    }

    private static void cargarFuentes() {
        for (String ruta : FUENTES_LEXEND) {
            try (InputStream in = AulaAllApp.class.getResourceAsStream(ruta)) {
                if (in != null && Font.loadFont(in, 14) != null) {
                    lexendDisponible = true;
                }
            } catch (Exception ignorada) {
                // Si la fuente no está, se usa la del sistema.
            }
        }
        if (!lexendDisponible && Font.getFamilies().contains("Lexend")) {
            lexendDisponible = true;
        }
    }

    /** Si Lexend está disponible, se agrega una hoja de estilos que la usa en toda la aplicación. */
    private static void aplicarFuente(Scene s) {
        if (lexendDisponible) {
            String css = ".root { -fx-font-family: \"Lexend\"; }";
            s.getStylesheets().add("data:text/css;base64,"
                    + Base64.getEncoder().encodeToString(css.getBytes(StandardCharsets.UTF_8)));
        }
    }
}
