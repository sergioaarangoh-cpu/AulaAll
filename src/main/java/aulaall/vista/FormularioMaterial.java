package aulaall.vista;

import aulaall.AulaAllApp;
import aulaall.controlador.DocenteControlador;
import aulaall.modelo.entidades.Area;
import aulaall.modelo.entidades.Material;
import aulaall.util.SesionActual;
import aulaall.util.Validador;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Formulario "Subir o editar material" del docente.
 * <ul>
 *     <li>RF-11: el archivo debe tener formato y tamaño permitidos; si no, se rechaza
 *     indicando el problema y, si es por tamaño, el límite.</li>
 *     <li>RF-12: el área es obligatoria; si falta, no deja guardar y pide elegirla.</li>
 *     <li>RF-13: al editar, el archivo es opcional (sólo si se quiere reemplazar el contenido).</li>
 *     <li>RF-15: mientras se sube, cerrar sesión pide confirmación porque se perdería la carga.</li>
 * </ul>
 */
public class FormularioMaterial {

    private final DocenteControlador controlador = new DocenteControlador();
    /** Material a editar, o {@code null} si se está subiendo uno nuevo. */
    private final Material original;

    private TextField campoTitulo;
    private ComboBox<Area> comboArea;
    private Label nombreArchivo;
    private Spinner<Integer> spinnerTiempo;
    private Label errorTitulo;
    private Label errorArea;
    private Label errorArchivo;
    private Button botonGuardar;
    private Button botonCancelar;
    private ProgressIndicator indicador;
    private Label estadoCarga;

    private File archivo;
    private DocenteControlador.ArchivoLeido archivoLeido;

    /**
     * @param material material a editar, o {@code null} para subir uno nuevo
     */
    public FormularioMaterial(Material material) {
        this.original = material;
    }

    /**
     * Construye la pantalla.
     *
     * @return raíz de la pantalla
     */
    public Parent construir() {
        boolean esEdicion = original != null;

        HBox encabezado = new HBox(Componentes.logo(), Componentes.espaciador(), Componentes.botonCerrarSesion());
        encabezado.getStyleClass().add("encabezado");

        Label titulo = new Label(esEdicion ? "Editar material" : "Subir material");
        titulo.getStyleClass().add("titulo-pagina");
        Label nota = new Label("Los campos con * son obligatorios.");
        nota.getStyleClass().add("subtitulo");

        // Título
        campoTitulo = new TextField(esEdicion ? original.getTitulo() : "");
        campoTitulo.setPromptText("Ej: Límites y continuidad");
        campoTitulo.getStyleClass().add("campo");
        errorTitulo = Componentes.etiquetaError();
        VBox cajaTitulo = new VBox(6, Componentes.etiquetaCampo("Título *"), campoTitulo, errorTitulo);

        // Área (RF-12)
        comboArea = new ComboBox<>();
        comboArea.setPromptText("Seleccionar área");
        comboArea.getStyleClass().add("campo");
        comboArea.setMaxWidth(Double.MAX_VALUE);
        try {
            comboArea.getItems().addAll(controlador.listarAreas());
        } catch (SQLException e) {
            Componentes.mostrarError("Error", "No se pudieron cargar las áreas.");
        }
        if (esEdicion) {
            comboArea.setValue(original.getArea());
        }
        errorArea = Componentes.etiquetaError();
        VBox cajaArea = new VBox(6, Componentes.etiquetaCampo("Área *"), comboArea, errorArea);

        // Archivo (RF-11)
        Button elegir = Componentes.boton("Elegir archivo", null, "boton-secundario");
        elegir.setOnAction(e -> elegirArchivo());
        nombreArchivo = new Label(esEdicion ? "Se conserva el contenido actual" : "Ningún archivo seleccionado");
        nombreArchivo.getStyleClass().add("texto-meta");
        HBox filaArchivo = new HBox(14, elegir, nombreArchivo);
        filaArchivo.setAlignment(Pos.CENTER_LEFT);
        Label ayudaArchivo = new Label("Formatos permitidos: " + String.join(", ", Validador.EXTENSIONES_PERMITIDAS)
                + " · Tamaño máximo: " + (Validador.TAMANIO_MAXIMO_ARCHIVO_BYTES / 1024) + " KB"
                + (esEdicion ? " · Elige un archivo sólo si quieres reemplazar el contenido." : ""));
        ayudaArchivo.getStyleClass().add("texto-meta");
        ayudaArchivo.setWrapText(true);
        errorArchivo = Componentes.etiquetaError();
        VBox cajaArchivo = new VBox(6, Componentes.etiquetaCampo(esEdicion ? "Archivo" : "Archivo *"),
                filaArchivo, ayudaArchivo, errorArchivo);

        // Tiempo de lectura
        spinnerTiempo = new Spinner<>(1, 600, esEdicion ? Math.max(1, original.getTiempoLecturaMin()) : 1);
        spinnerTiempo.setEditable(true);
        spinnerTiempo.setPrefWidth(120);
        Label ayudaTiempo = new Label("Se calcula solo al elegir el archivo; puedes ajustarlo.");
        ayudaTiempo.getStyleClass().add("texto-meta");
        VBox cajaTiempo = new VBox(6, Componentes.etiquetaCampo("Tiempo de lectura (min) *"), spinnerTiempo, ayudaTiempo);

        GridPane grid = new GridPane();
        grid.setHgap(24);
        grid.setVgap(22);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);
        grid.add(cajaTitulo, 0, 0);
        grid.add(cajaArea, 1, 0);
        grid.add(cajaArchivo, 0, 1, 2, 1);
        grid.add(cajaTiempo, 0, 2);

        // Botones
        indicador = new ProgressIndicator();
        indicador.setPrefSize(28, 28);
        indicador.setVisible(false);
        estadoCarga = new Label();
        estadoCarga.getStyleClass().add("texto-meta");
        botonCancelar = Componentes.boton("Cancelar", null, "boton-secundario");
        botonCancelar.setOnAction(e -> AulaAllApp.mostrarDocente());
        botonGuardar = Componentes.boton(esEdicion ? "Guardar cambios" : "Guardar", null, "boton-primario");
        botonGuardar.setDefaultButton(true);
        botonGuardar.setOnAction(e -> guardar());
        HBox botones = new HBox(12, indicador, estadoCarga, Componentes.espaciador(), botonCancelar, botonGuardar);
        botones.setAlignment(Pos.CENTER_RIGHT);

        VBox tarjeta = new VBox(26, grid, botones);
        tarjeta.getStyleClass().add("tarjeta-formulario");

        VBox contenido = new VBox(8, titulo, nota, tarjeta);
        VBox.setMargin(tarjeta, new Insets(16, 0, 0, 0));
        contenido.setMaxWidth(820);
        contenido.setPadding(new Insets(28, 32, 20, 32));
        HBox centrado = new HBox(contenido);
        centrado.setAlignment(Pos.TOP_CENTER);
        HBox.setHgrow(contenido, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(centrado);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-transparente");

        BorderPane raiz = new BorderPane(scroll);
        raiz.setTop(encabezado);
        raiz.setBottom(Componentes.pie("Espacio docente"));
        raiz.getStyleClass().add("raiz");

        // Al corregir un campo, su error desaparece.
        campoTitulo.textProperty().addListener((o, a, b) -> marcarError(campoTitulo, errorTitulo, null));
        comboArea.valueProperty().addListener((o, a, b) -> marcarError(comboArea, errorArea, null));
        return raiz;
    }

    /** Abre el selector de archivos y valida formato y tamaño de inmediato (RF-11). */
    private void elegirArchivo() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Elegir archivo de material");
        selector.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Texto (*.txt, *.md)", "*.txt", "*.md"),
                new FileChooser.ExtensionFilter("Todos los archivos", "*.*"));
        File elegido = selector.showOpenDialog(AulaAllApp.getEscenario());
        if (elegido == null) {
            return;
        }
        archivo = elegido;
        archivoLeido = null;
        nombreArchivo.setText(elegido.getName() + " (" + Math.max(1, elegido.length() / 1024) + " KB)");

        String error = Validador.validarArchivoMaterial(elegido);
        if (error == null) {
            try {
                archivoLeido = controlador.leerArchivo(elegido);
                spinnerTiempo.getValueFactory().setValue(archivoLeido.tiempoEstimado());
            } catch (IOException e) {
                error = e.getMessage();
            }
        }
        marcarError(null, errorArchivo, error);
    }

    /** Valida el formulario y, si todo está bien, publica o actualiza el material en segundo plano. */
    private void guardar() {
        boolean esEdicion = original != null;
        DocenteControlador.ErroresFormulario errores =
                controlador.validar(campoTitulo.getText(), comboArea.getValue(), archivo, esEdicion);
        String errorArchivoLeido = errores.archivo();
        if (errorArchivoLeido == null && archivo != null && archivoLeido == null) {
            errorArchivoLeido = "No se pudo leer el archivo. Elige otro.";
        }
        marcarError(campoTitulo, errorTitulo, errores.titulo());
        marcarError(comboArea, errorArea, errores.area());
        marcarError(null, errorArchivo, errorArchivoLeido);
        if (errores.hayErrores() || errorArchivoLeido != null) {
            return;
        }

        String titulo = campoTitulo.getText().trim();
        Area area = comboArea.getValue();
        String contenido = archivoLeido == null ? null : archivoLeido.contenido();
        int tiempo = leerTiempo();

        Task<Boolean> carga = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                if (isCancelled()) {
                    return false;
                }
                if (esEdicion) {
                    return controlador.actualizar(original, titulo, area, contenido, tiempo);
                }
                Material publicado = controlador.publicar(titulo, area, contenido, tiempo);
                if (isCancelled()) {
                    // Se canceló mientras se guardaba (por ejemplo, al cerrar sesión): se deshace.
                    controlador.deshacerPublicacion(publicado);
                    return false;
                }
                return true;
            }
        };

        SesionActual.setCargaEnCurso(true);
        AulaAllApp.setCancelarCarga(carga::cancel);
        enProceso(true);

        carga.setOnSucceeded(e -> {
            terminarCarga();
            if (Boolean.TRUE.equals(carga.getValue())) {
                Componentes.mostrarInformacion(esEdicion ? "Material actualizado" : "Material publicado",
                        esEdicion ? "Los cambios ya se ven en el catálogo."
                                : "\"" + titulo + "\" ya está disponible en el catálogo.");
                AulaAllApp.mostrarDocente();
            } else if (esEdicion) {
                Componentes.mostrarAviso("No se guardó", DocenteControlador.MSG_SOLO_PROPIOS);
            }
        });
        carga.setOnFailed(e -> {
            terminarCarga();
            Throwable error = carga.getException();
            Componentes.mostrarError("No se pudo guardar",
                    "Ocurrió un error al guardar el material"
                            + (error != null && error.getMessage() != null ? ":\n" + error.getMessage() : "."));
        });
        carga.setOnCancelled(e -> terminarCarga());

        Thread hilo = new Thread(carga, "carga-material");
        hilo.setDaemon(true);
        hilo.start();
    }

    private int leerTiempo() {
        try {
            spinnerTiempo.increment(0);
            Integer valor = spinnerTiempo.getValue();
            return valor == null ? 1 : Math.max(1, valor);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private void enProceso(boolean activo) {
        indicador.setVisible(activo);
        estadoCarga.setText(activo ? "Subiendo material..." : "");
        botonGuardar.setDisable(activo);
        botonCancelar.setDisable(activo);
    }

    private void terminarCarga() {
        SesionActual.setCargaEnCurso(false);
        AulaAllApp.setCancelarCarga(null);
        enProceso(false);
    }

    private void marcarError(javafx.scene.control.Control campo, Label etiqueta, String mensaje) {
        Componentes.mostrarErrorCampo(etiqueta, mensaje);
        if (campo != null) {
            if (mensaje != null) {
                if (!campo.getStyleClass().contains("campo-error")) {
                    campo.getStyleClass().add("campo-error");
                }
            } else {
                campo.getStyleClass().remove("campo-error");
            }
        }
    }
}
