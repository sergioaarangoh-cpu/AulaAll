package aulaall.vista;

import aulaall.AulaAllApp;
import aulaall.controlador.FavoritosControlador;
import aulaall.controlador.LecturaControlador;
import aulaall.controlador.LecturaControlador.Tema;
import aulaall.modelo.entidades.Material;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;

import java.sql.SQLException;

/**
 * Modo lectura sin distracciones (RF-05): sólo se muestra el texto, sin menús, anuncios
 * ni notificaciones. Una barra mínima permite volver, ajustar la letra (RF-06), cambiar
 * el tema de color (RF-07) y guardar en favoritos (RF-08).
 * <p>
 * El progreso se guarda en la base de datos mientras se lee y al salir (RF-09, RNF-05).
 * El material se carga en segundo plano mostrando un indicador de carga (RNF-01).
 */
public class VentanaLectura {

    private static final double ANCHO_LECTURA = 760;
    private static final Duration ESPERA_GUARDADO = Duration.seconds(1.2);

    private final LecturaControlador controlador = new LecturaControlador();
    private final FavoritosControlador favoritos = new FavoritosControlador();
    private final int idMaterial;
    private final Runnable alVolver;

    private Material material;
    private int tamanio;
    private Tema tema;
    private boolean cerrada;
    private boolean cambiandoTemaInternamente;
    private int ultimaPosicionGuardada = -1;
    private final PauseTransition guardadoDiferido = new PauseTransition(ESPERA_GUARDADO);

    private BorderPane raiz;
    private ScrollPane scroll;
    private VBox hoja;
    private Label titulo;
    private Text texto;
    private TextFlow flujo;
    private ProgressBar progreso;
    private Label porcentaje;
    private Label avisoProgreso;
    private Label etiquetaTamanio;
    private VBox capaCarga;
    private HBox piePagina;
    private Button botonMenos;
    private Button botonMas;
    private ComboBox<Tema> comboTema;
    private Button botonFavorito;

    /**
     * @param idMaterial material a abrir
     * @param alVolver   acción para volver a la pantalla anterior
     */
    public VentanaLectura(int idMaterial, Runnable alVolver) {
        this.idMaterial = idMaterial;
        this.alVolver = alVolver;
    }

    /**
     * Construye la pantalla y empieza a cargar el material en segundo plano.
     *
     * @return raíz de la pantalla
     */
    public Parent construir() {
        tamanio = controlador.tamanioActual();
        tema = controlador.temaActual();

        raiz = new BorderPane();
        raiz.getStyleClass().add("raiz");
        raiz.setTop(construirBarra());

        titulo = new Label();
        titulo.setWrapText(true);
        texto = new Text();
        flujo = new TextFlow(texto);
        hoja = new VBox(24, titulo, flujo);
        hoja.setMaxWidth(ANCHO_LECTURA);
        hoja.setPadding(new Insets(40, 24, 60, 24));

        StackPane centrado = new StackPane(hoja);
        StackPane.setAlignment(hoja, Pos.TOP_CENTER);
        scroll = new ScrollPane(centrado);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-lectura");

        ProgressIndicator indicador = new ProgressIndicator();
        indicador.setPrefSize(56, 56);
        Label cargando = new Label("Cargando material...");
        cargando.getStyleClass().add("subtitulo");
        capaCarga = new VBox(14, indicador, cargando);
        capaCarga.setAlignment(Pos.CENTER);
        capaCarga.getStyleClass().add("capa-carga");

        raiz.setCenter(new StackPane(scroll, capaCarga));
        raiz.setBottom(construirPie());

        habilitarControles(false);
        aplicarEstilo();

        raiz.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                alVolver.run();
            }
        });

        // Antes de salir de esta pantalla o cerrar la ventana, se guarda el progreso (RNF-05).
        AulaAllApp.setAlSalirDePantalla(this::alSalir);
        guardadoDiferido.setOnFinished(e -> guardarProgreso(false));

        cargarMaterial();
        return raiz;
    }

    private HBox construirBarra() {
        Button volver = Componentes.boton("Volver", Componentes.ICONO_ATRAS, "boton-volver");
        volver.setOnAction(e -> alVolver.run());
        volver.setTooltip(new Tooltip("Volver (Esc)"));

        botonMenos = new Button("A−");
        botonMenos.getStyleClass().add("boton-letra");
        botonMenos.setTooltip(new Tooltip("Letra más pequeña"));
        botonMenos.setOnAction(e -> cambiarTamanio(-LecturaControlador.PASO_TAMANIO));

        botonMas = new Button("A+");
        botonMas.getStyleClass().add("boton-letra");
        botonMas.setTooltip(new Tooltip("Letra más grande"));
        botonMas.setOnAction(e -> cambiarTamanio(LecturaControlador.PASO_TAMANIO));

        etiquetaTamanio = new Label();
        etiquetaTamanio.getStyleClass().add("texto-meta");
        etiquetaTamanio.setMinWidth(130);
        etiquetaTamanio.setAlignment(Pos.CENTER);

        comboTema = new ComboBox<>();
        comboTema.getItems().addAll(Tema.values());
        comboTema.setValue(tema);
        comboTema.getStyleClass().add("campo");
        comboTema.valueProperty().addListener((obs, anterior, nuevo) -> {
            if (!cambiandoTemaInternamente && nuevo != null && anterior != null) {
                cambiarTema(anterior, nuevo);
            }
        });

        botonFavorito = Componentes.boton("Guardar", Componentes.ICONO_CORAZON, "boton-favorito-lectura");
        botonFavorito.setOnAction(e -> guardarEnFavoritos());

        HBox barra = new HBox(volver, Componentes.espaciador(), botonMenos, etiquetaTamanio, botonMas,
                comboTema, botonFavorito);
        HBox.setMargin(comboTema, new Insets(0, 12, 0, 12));
        barra.getStyleClass().add("barra-lectura");
        return barra;
    }

    private HBox construirPie() {
        progreso = new ProgressBar(0);
        progreso.getStyleClass().add("barra-progreso");
        progreso.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(progreso, Priority.ALWAYS);
        porcentaje = new Label("0 % leído");
        porcentaje.getStyleClass().add("texto-meta");
        porcentaje.setMinWidth(90);
        porcentaje.setAlignment(Pos.CENTER_RIGHT);
        avisoProgreso = Componentes.etiquetaError();

        HBox fila = new HBox(14, progreso, porcentaje);
        fila.setAlignment(Pos.CENTER);
        VBox contenido = new VBox(4, avisoProgreso, fila);
        contenido.setMaxWidth(ANCHO_LECTURA);
        HBox.setHgrow(contenido, Priority.ALWAYS);

        piePagina = new HBox(contenido);
        piePagina.setAlignment(Pos.CENTER);
        piePagina.setPadding(new Insets(10, 24, 16, 24));
        return piePagina;
    }

    /** Carga el material en segundo plano para no congelar la ventana (RNF-01). */
    private void cargarMaterial() {
        long inicio = System.currentTimeMillis();
        Task<LecturaControlador.Apertura> tarea = new Task<>() {
            @Override
            protected LecturaControlador.Apertura call() {
                return controlador.abrir(idMaterial);
            }
        };
        tarea.setOnSucceeded(e -> {
            long duracion = System.currentTimeMillis() - inicio;
            if (duracion > LecturaControlador.TIEMPO_MAXIMO_APERTURA_MS) {
                System.err.println("[RNF-01] El material " + idMaterial + " tardó " + duracion + " ms en abrir.");
            }
            mostrarApertura(tarea.getValue());
        });
        tarea.setOnFailed(e -> mostrarApertura(new LecturaControlador.Apertura(null, 0,
                LecturaControlador.MSG_NO_SE_PUDO_ABRIR)));
        Thread hilo = new Thread(tarea, "carga-material-" + idMaterial);
        hilo.setDaemon(true);
        hilo.start();
    }

    private void mostrarApertura(LecturaControlador.Apertura apertura) {
        if (cerrada) {
            return;
        }
        if (!apertura.exitosa()) {
            // Caso de fallo de RF-05: se avisa y se regresa al catálogo.
            Componentes.mostrarError("Material no disponible", apertura.aviso());
            alVolver.run();
            return;
        }
        material = apertura.material();
        titulo.setText(material.getTitulo());
        texto.setText(material.getContenido());
        aplicarEstilo();
        actualizarFavorito();
        habilitarControles(true);
        capaCarga.setVisible(false);

        int longitud = material.getContenido().length();
        double fraccionInicial = LecturaControlador.posicionAFraccion(apertura.posicionInicial(), longitud);
        ultimaPosicionGuardada = apertura.posicionInicial();

        // Se espera a que el texto tenga su tamaño final para ubicar el scroll donde quedó (RF-09).
        Platform.runLater(() -> {
            raiz.applyCss();
            raiz.layout();
            scroll.setVvalue(fraccionInicial);
            actualizarIndicador();
            scroll.vvalueProperty().addListener((obs, a, b) -> {
                actualizarIndicador();
                guardadoDiferido.playFromStart();
            });
            scroll.requestFocus();
            if (apertura.aviso() != null) {
                if (LecturaControlador.MSG_ERROR_PROGRESO.equals(apertura.aviso())) {
                    Componentes.mostrarErrorCampo(avisoProgreso, apertura.aviso());
                } else {
                    Componentes.mostrarAviso("Aviso", apertura.aviso());
                }
            }
        });
    }

    private void habilitarControles(boolean habilitar) {
        botonMenos.setDisable(!habilitar);
        botonMas.setDisable(!habilitar);
        comboTema.setDisable(!habilitar);
        botonFavorito.setDisable(!habilitar);
    }

    /** Aplica el tamaño de letra y el tema actuales al texto. */
    private void aplicarEstilo() {
        String familia = AulaAllApp.isLexendDisponible() ? "Lexend" : "Segoe UI";
        texto.setStyle("-fx-font-family: \"" + familia + "\"; -fx-font-size: " + tamanio + "px; -fx-fill: "
                + tema.getTexto() + ";");
        flujo.setLineSpacing(Math.round(tamanio * 0.55));
        titulo.setStyle("-fx-font-size: " + (tamanio + 10) + "px; -fx-font-weight: bold; -fx-text-fill: "
                + tema.getTitulo() + ";");
        scroll.setStyle("-fx-background: " + tema.getFondo() + "; -fx-background-color: " + tema.getFondo() + ";");
        piePagina.setStyle("-fx-background-color: " + tema.getFondo() + ";");
        porcentaje.setStyle("-fx-text-fill: " + tema.getTexto() + ";");
        progreso.setStyle("-fx-accent: " + tema.getAcento() + ";");
        etiquetaTamanio.setText(LecturaControlador.describirTamanio(tamanio) + " (" + tamanio + " px)");
    }

    /** RF-06: cambia el tamaño de la letra y lo guarda para todos los materiales. */
    private void cambiarTamanio(int cambio) {
        LecturaControlador.AjusteTamanio ajuste = LecturaControlador.ajustarTamanio(tamanio, cambio);
        if (ajuste.aviso() != null) {
            Componentes.mostrarAviso("Tamaño de letra", ajuste.aviso());
            return;
        }
        tamanio = ajuste.tamanio();
        aplicarEstilo();
        try {
            controlador.guardarPreferencias(tamanio, tema);
        } catch (SQLException e) {
            Componentes.mostrarErrorCampo(avisoProgreso,
                    "No se pudo guardar el tamaño de letra; se usará sólo en esta lectura.");
        }
    }

    /** RF-07: aplica el tema elegido; si falla, vuelve al tema anterior y avisa. */
    private void cambiarTema(Tema anterior, Tema nuevo) {
        try {
            tema = nuevo;
            aplicarEstilo();
            controlador.guardarPreferencias(tamanio, nuevo);
        } catch (Exception e) {
            tema = anterior;
            aplicarEstilo();
            cambiandoTemaInternamente = true;
            comboTema.setValue(anterior);
            cambiandoTemaInternamente = false;
            Componentes.mostrarAviso("Tema de color", LecturaControlador.MSG_ERROR_TEMA);
        }
    }

    /** RF-08: guarda el material en favoritos; si ya estaba, avisa y no lo duplica. */
    private void guardarEnFavoritos() {
        if (material == null) {
            return;
        }
        try {
            if (favoritos.guardar(material.getIdMaterial())) {
                actualizarFavorito();
            } else {
                boolean quitar = Componentes.confirmar("Ya está en favoritos",
                        FavoritosControlador.MSG_YA_EN_FAVORITOS + "\n¿Quieres quitarlo de tus favoritos?",
                        "Quitar de favoritos", "Mantener");
                if (quitar) {
                    favoritos.quitar(material.getIdMaterial());
                    actualizarFavorito();
                }
            }
        } catch (SQLException e) {
            Componentes.mostrarError("Favoritos", "No se pudo guardar el favorito. Intenta de nuevo.");
        }
    }

    private void actualizarFavorito() {
        boolean guardado = false;
        try {
            guardado = material != null && favoritos.esFavorito(material.getIdMaterial());
        } catch (SQLException ignorada) {
            // Si no se puede consultar, se muestra como no guardado.
        }
        botonFavorito.setText(guardado ? "Guardado" : "Guardar");
        botonFavorito.setGraphic(Componentes.icono(
                guardado ? Componentes.ICONO_CORAZON_LLENO : Componentes.ICONO_CORAZON, 20));
    }

    /** Actualiza la barra de progreso y el porcentaje leído. */
    private void actualizarIndicador() {
        double alto = hoja.getBoundsInLocal().getHeight();
        double visible = scroll.getViewportBounds().getHeight();
        double fraccion = alto <= visible ? 1 : scroll.getVvalue();
        progreso.setProgress(fraccion);
        porcentaje.setText(Math.round(fraccion * 100) + " % leído");
    }

    /**
     * Guarda la posición actual de la lectura (RF-09, RNF-05).
     *
     * @param alSalir si es {@code true} y falla, se avisa con un diálogo
     */
    private void guardarProgreso(boolean alSalir) {
        if (material == null) {
            return;
        }
        int posicion = LecturaControlador.fraccionAPosicion(scroll.getVvalue(), material.getContenido().length());
        if (posicion == ultimaPosicionGuardada) {
            return;
        }
        try {
            controlador.guardarProgreso(material.getIdMaterial(), posicion);
            ultimaPosicionGuardada = posicion;
            Componentes.mostrarErrorCampo(avisoProgreso, null);
        } catch (SQLException e) {
            Componentes.mostrarErrorCampo(avisoProgreso, LecturaControlador.MSG_ERROR_PROGRESO);
            if (alSalir) {
                Componentes.mostrarError("Progreso de lectura", LecturaControlador.MSG_ERROR_PROGRESO);
            }
        }
    }

    private void alSalir() {
        cerrada = true;
        guardadoDiferido.stop();
        guardarProgreso(true);
    }
}
