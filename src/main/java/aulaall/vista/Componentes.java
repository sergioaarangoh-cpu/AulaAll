package aulaall.vista;

import aulaall.AulaAllApp;
import aulaall.modelo.entidades.Material;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Piezas de interfaz que se repiten en varias pantallas: iconos, encabezados,
 * pie de página y diálogos con el estilo de AulaAll.
 */
public final class Componentes {

    // Iconos (trazos SVG de 24x24 de Material Design, licencia Apache 2.0).
    public static final String ICONO_LIBRO = "M21 5c-1.11-.35-2.33-.5-3.5-.5-1.95 0-4.05.4-5.5 1.5-1.45-1.1-3.55-1.5-5.5-1.5S2.45 4.9 1 6v14.65c0 .25.25.5.5.5.1 0 .15-.05.25-.05C3.1 20.45 5.05 20 6.5 20c1.95 0 4.05.4 5.5 1.5 1.35-.85 3.8-1.5 5.5-1.5 1.65 0 3.35.3 4.75 1.05.1.05.15.05.25.05.25 0 .5-.25.5-.5V6c-.6-.45-1.25-.75-2-1zm0 13.5c-1.1-.35-2.3-.5-3.5-.5-1.7 0-4.15.65-5.5 1.5V8c1.35-.85 3.8-1.5 5.5-1.5 1.2 0 2.4.15 3.5.5v11.5z";
    public static final String ICONO_CORAZON_LLENO = "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z";
    public static final String ICONO_CORAZON = "M16.5 3c-1.74 0-3.41.81-4.5 2.09C10.91 3.81 9.24 3 7.5 3 4.42 3 2 5.42 2 8.5c0 3.78 3.4 6.86 8.55 11.54L12 21.35l1.45-1.32C18.6 15.36 22 12.28 22 8.5 22 5.42 19.58 3 16.5 3zm-4.4 15.55l-.1.1-.1-.1C7.14 14.24 4 11.39 4 8.5 4 6.5 5.5 5 7.5 5c1.54 0 3.04.99 3.57 2.36h1.87C13.46 5.99 14.96 5 16.5 5c2 0 3.5 1.5 3.5 3.5 0 2.89-3.14 5.74-7.9 10.05z";
    public static final String ICONO_RELOJ = "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z";
    public static final String ICONO_HISTORIAL = "M13 3c-4.97 0-9 4.03-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06l-1.42 1.42C8.27 19.99 10.51 21 13 21c4.97 0 9-4.03 9-9s-4.03-9-9-9zm-1 5v5l4.28 2.54.72-1.21-3.5-2.08V8H12z";
    public static final String ICONO_SALIR = "M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z";
    public static final String ICONO_BUSCAR = "M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z";
    public static final String ICONO_SUBIR = "M9 16h6v-6h4l-7-7-7 7h4zm-4 2h14v2H5z";
    public static final String ICONO_EDITAR = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    public static final String ICONO_BORRAR = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";
    public static final String ICONO_ATRAS = "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z";
    public static final String ICONO_ADELANTE = "M12 4l-1.41 1.41L16.17 11H4v2h12.17l-5.58 5.59L12 20l8-8z";
    public static final String ICONO_CHECK = "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z";
    public static final String ICONO_ALERTA = "M11 15h2v2h-2zm0-8h2v6h-2zm.99-5C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8z";

    private Componentes() {
    }

    /**
     * Crea un icono vectorial.
     *
     * @param trazo  trazo SVG de 24x24
     * @param tamanio tamaño deseado en píxeles
     * @return nodo del icono (su color es el -fx-background-color de la clase CSS "icono")
     */
    public static Region icono(String trazo, double tamanio) {
        SVGPath forma = new SVGPath();
        forma.setContent(trazo);
        Region icono = new Region();
        icono.setShape(forma);
        icono.setScaleShape(true);
        icono.setMinSize(tamanio, tamanio);
        icono.setPrefSize(tamanio, tamanio);
        icono.setMaxSize(tamanio, tamanio);
        icono.getStyleClass().add("icono");
        return icono;
    }

    /**
     * Cambia el color de un icono creado con {@link #icono(String, double)}.
     *
     * @param icono icono
     * @param color color CSS (por ejemplo "#1D4E89")
     * @return el mismo icono
     */
    public static Region colorear(Region icono, String color) {
        icono.setStyle("-fx-background-color: " + color + ";");
        return icono;
    }

    /**
     * Crea un botón con icono y texto.
     *
     * @param texto      texto del botón
     * @param trazo      icono (puede ser {@code null})
     * @param claseEstilo clase CSS del botón
     * @return el botón
     */
    public static Button boton(String texto, String trazo, String claseEstilo) {
        Button b = new Button(texto);
        if (trazo != null) {
            b.setGraphic(icono(trazo, 18));
            b.setGraphicTextGap(8);
        }
        b.getStyleClass().add(claseEstilo);
        return b;
    }

    /**
     * Logo de AulaAll para el encabezado.
     *
     * @return nodo con icono y nombre
     */
    public static HBox logo() {
        Region icono = colorear(icono(ICONO_LIBRO, 28), "white");
        Label nombre = new Label("AulaAll");
        nombre.getStyleClass().add("logo");
        HBox caja = new HBox(10, icono, nombre);
        caja.setAlignment(Pos.CENTER_LEFT);
        return caja;
    }

    /** @return región que ocupa todo el espacio horizontal libre. */
    public static Region espaciador() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    /** @return botón "Cerrar sesión" del encabezado (RF-15). */
    public static Button botonCerrarSesion() {
        Button b = boton("Cerrar sesión", ICONO_SALIR, "boton-cerrar-sesion");
        b.setOnAction(e -> AulaAllApp.cerrarSesion());
        return b;
    }

    /**
     * Encabezado de las pantallas del estudiante: logo, búsqueda, favoritos, historial y cerrar sesión.
     *
     * @param busquedaInicial texto inicial de la búsqueda
     * @param alBuscar        acción al escribir en la búsqueda (recibe el texto)
     * @return encabezado
     */
    public static HBox encabezadoEstudiante(String busquedaInicial, Consumer<String> alBuscar) {
        TextField campoBusqueda = new TextField(busquedaInicial == null ? "" : busquedaInicial);
        campoBusqueda.setPromptText("Buscar material");
        campoBusqueda.setId("campoBusqueda");
        Region lupa = colorear(icono(ICONO_BUSCAR, 20), "#4B5563");
        HBox busqueda = new HBox(lupa, campoBusqueda);
        busqueda.getStyleClass().add("busqueda");

        // Se busca mientras se escribe, con una pequeña pausa para no consultar en cada tecla.
        PauseTransition pausa = new PauseTransition(Duration.millis(300));
        pausa.setOnFinished(e -> alBuscar.accept(campoBusqueda.getText()));
        campoBusqueda.textProperty().addListener((obs, a, b) -> pausa.playFromStart());
        campoBusqueda.setOnAction(e -> {
            pausa.stop();
            alBuscar.accept(campoBusqueda.getText());
        });

        Button favoritos = boton("Favoritos", ICONO_CORAZON, "boton-encabezado");
        favoritos.setOnAction(e -> AulaAllApp.mostrarFavoritosHistorial(false));
        Button historial = boton("Historial", ICONO_HISTORIAL, "boton-encabezado");
        historial.setOnAction(e -> AulaAllApp.mostrarFavoritosHistorial(true));

        HBox encabezado = new HBox(logo(), busqueda, espaciador(), favoritos, historial, botonCerrarSesion());
        encabezado.getStyleClass().add("encabezado");
        return encabezado;
    }

    /**
     * Tarjeta de un material como en los mockups: área, acción superior (corazón o "Quitar de favoritos"),
     * título, tiempo de lectura, línea extra opcional y botón para leer.
     *
     * @param material        material a mostrar
     * @param accionSuperior  nodo de la esquina superior derecha (puede ser {@code null})
     * @param lineaExtra      texto adicional, por ejemplo "Leído hoy · 10:30" (puede ser {@code null})
     * @param destacada       si es {@code true}, el botón es amarillo y dice "Estudiar ahora"
     * @param alLeer          acción del botón de lectura
     * @return tarjeta
     */
    public static VBox tarjetaMaterial(Material material, Node accionSuperior, String lineaExtra,
                                       boolean destacada, Runnable alLeer) {
        Label area = new Label(material.getNombreArea());
        area.getStyleClass().add("tarjeta-area");
        HBox filaSuperior = new HBox(area, espaciador());
        filaSuperior.setAlignment(Pos.CENTER_LEFT);
        filaSuperior.setMinHeight(36);
        if (accionSuperior != null) {
            filaSuperior.getChildren().add(accionSuperior);
        }

        Label titulo = new Label(material.getTitulo());
        titulo.getStyleClass().add("tarjeta-titulo");
        titulo.setWrapText(true);
        titulo.setMinHeight(Region.USE_PREF_SIZE);

        Label tiempo = new Label(material.getTiempoLecturaMin() + " min de lectura",
                colorear(icono(ICONO_RELOJ, 18), "#4B5563"));
        tiempo.getStyleClass().add("texto-meta");
        tiempo.setGraphicTextGap(8);

        VBox tarjeta = new VBox(filaSuperior, titulo, tiempo);
        if (lineaExtra != null && !lineaExtra.isEmpty()) {
            Label extra = new Label(lineaExtra);
            extra.getStyleClass().add("texto-meta");
            tarjeta.getChildren().add(extra);
        }
        Region relleno = new Region();
        VBox.setVgrow(relleno, Priority.ALWAYS);

        Button leer = destacada
                ? boton("Estudiar ahora", null, "boton-primario")
                : boton("Leer material", null, "boton-secundario");
        Region flecha = icono(ICONO_ADELANTE, 18);
        leer.setGraphic(flecha);
        leer.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
        leer.setGraphicTextGap(10);
        leer.setOnAction(e -> alLeer.run());
        leer.setAccessibleText("Leer " + material.getTitulo());

        tarjeta.getChildren().addAll(relleno, leer);
        tarjeta.getStyleClass().add("tarjeta");
        return tarjeta;
    }

    /**
     * Botón con forma de corazón para guardar en favoritos.
     *
     * @param lleno si el material ya está en favoritos
     * @return botón
     */
    public static Button botonCorazon(boolean lleno) {
        Button b = new Button();
        b.getStyleClass().add("boton-icono");
        actualizarCorazon(b, lleno);
        return b;
    }

    /**
     * Cambia el icono del botón de corazón.
     *
     * @param boton botón creado con {@link #botonCorazon(boolean)}
     * @param lleno si el material está en favoritos
     */
    public static void actualizarCorazon(Button boton, boolean lleno) {
        boton.setGraphic(icono(lleno ? ICONO_CORAZON_LLENO : ICONO_CORAZON, 20));
        String texto = lleno ? "En favoritos" : "Guardar en favoritos";
        boton.setTooltip(new Tooltip(texto));
        boton.setAccessibleText(texto);
    }

    /**
     * Mensaje grande para listas vacías.
     *
     * @param texto mensaje
     * @return etiqueta
     */
    public static Label mensajeVacio(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("mensaje-vacio");
        l.setWrapText(true);
        return l;
    }

    /**
     * Pie de página con el nombre de la universidad.
     *
     * @param espacio texto de la derecha ("Espacio del estudiante" o "Espacio docente")
     * @return pie
     */
    public static HBox pie(String espacio) {
        HBox pie = new HBox(new Label("Universidad Autónoma de Manizales"), espaciador(), new Label(espacio));
        pie.getStyleClass().add("pie");
        return pie;
    }

    /**
     * Etiqueta en negrilla para un campo de formulario.
     *
     * @param texto texto de la etiqueta
     * @return etiqueta
     */
    public static Label etiquetaCampo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("etiqueta-campo");
        return l;
    }

    /**
     * Etiqueta de error con icono, oculta hasta que se le asigne un texto.
     *
     * @return etiqueta de error
     */
    public static Label etiquetaError() {
        Label l = new Label();
        l.setGraphic(colorear(icono(ICONO_ALERTA, 16), "#C62828"));
        l.getStyleClass().add("mensaje-error");
        l.setWrapText(true);
        l.setVisible(false);
        l.setManaged(false);
        return l;
    }

    /**
     * Muestra u oculta una etiqueta de error.
     *
     * @param etiqueta etiqueta creada con {@link #etiquetaError()}
     * @param mensaje  mensaje, o {@code null} para ocultarla
     */
    public static void mostrarErrorCampo(Label etiqueta, String mensaje) {
        boolean visible = mensaje != null;
        etiqueta.setText(visible ? mensaje : "");
        etiqueta.setVisible(visible);
        etiqueta.setManaged(visible);
    }

    // ------------------------------------------------------------------
    // Diálogos
    // ------------------------------------------------------------------

    /**
     * Aplica la hoja de estilos de AulaAll y la ventana dueña a un diálogo.
     *
     * @param dialogo diálogo a preparar
     */
    public static void prepararDialogo(Dialog<?> dialogo) {
        Stage dueno = AulaAllApp.getEscenario();
        if (dueno != null && dueno.isShowing()) {
            dialogo.initOwner(dueno);
        }
        if (dueno != null && dueno.getScene() != null && !dueno.getScene().getStylesheets().isEmpty()) {
            dialogo.getDialogPane().getStylesheets().addAll(dueno.getScene().getStylesheets());
        } else {
            URL css = Componentes.class.getResource("/estilos/aulaall.css");
            if (css != null) {
                dialogo.getDialogPane().getStylesheets().add(css.toExternalForm());
            }
        }
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param titulo  título
     * @param mensaje mensaje
     */
    public static void mostrarError(String titulo, String mensaje) {
        mostrar(Alert.AlertType.ERROR, titulo, mensaje);
    }

    /**
     * Muestra un aviso.
     *
     * @param titulo  título
     * @param mensaje mensaje
     */
    public static void mostrarAviso(String titulo, String mensaje) {
        mostrar(Alert.AlertType.WARNING, titulo, mensaje);
    }

    /**
     * Muestra un mensaje informativo.
     *
     * @param titulo  título
     * @param mensaje mensaje
     */
    public static void mostrarInformacion(String titulo, String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, titulo, mensaje);
    }

    /**
     * Pide confirmación con dos botones.
     *
     * @param titulo  título
     * @param mensaje pregunta
     * @param textoSi texto del botón afirmativo
     * @param textoNo texto del botón negativo
     * @return {@code true} si el usuario eligió el botón afirmativo
     */
    public static boolean confirmar(String titulo, String mensaje, String textoSi, String textoNo) {
        ButtonType si = new ButtonType(textoSi, ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType(textoNo, ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, no, si);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        prepararDialogo(alerta);
        ((Button) alerta.getDialogPane().lookupButton(si)).getStyleClass().add("boton-primario");
        ((Button) alerta.getDialogPane().lookupButton(no)).getStyleClass().add("boton-secundario");
        // Por seguridad, el botón por defecto (Enter) es el negativo.
        ((Button) alerta.getDialogPane().lookupButton(si)).setDefaultButton(false);
        ((Button) alerta.getDialogPane().lookupButton(no)).setDefaultButton(true);
        Optional<ButtonType> r = alerta.showAndWait();
        return r.isPresent() && r.get() == si;
    }

    /**
     * Pide confirmación mostrando un contenido personalizado.
     *
     * @param titulo    título (pregunta)
     * @param contenido nodo con el detalle
     * @param textoSi   texto del botón afirmativo
     * @param textoNo   texto del botón negativo
     * @return {@code true} si el usuario eligió el botón afirmativo
     */
    public static boolean confirmar(String titulo, Node contenido, String textoSi, String textoNo) {
        ButtonType si = new ButtonType(textoSi, ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType(textoNo, ButtonBar.ButtonData.CANCEL_CLOSE);
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle(titulo);
        dialogo.setHeaderText(titulo);
        dialogo.getDialogPane().setContent(contenido);
        dialogo.getDialogPane().getButtonTypes().addAll(no, si);
        prepararDialogo(dialogo);
        Button botonSi = (Button) dialogo.getDialogPane().lookupButton(si);
        Button botonNo = (Button) dialogo.getDialogPane().lookupButton(no);
        botonSi.getStyleClass().add("boton-primario");
        botonNo.getStyleClass().add("boton-secundario");
        botonSi.setDefaultButton(false);
        botonNo.setDefaultButton(true);
        Optional<ButtonType> r = dialogo.showAndWait();
        return r.isPresent() && r.get() == si;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        prepararDialogo(alerta);
        ((Button) alerta.getDialogPane().lookupButton(ButtonType.OK)).getStyleClass().add("boton-primario");
        alerta.showAndWait();
    }
}
