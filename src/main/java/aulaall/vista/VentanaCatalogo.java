package aulaall.vista;

import aulaall.AulaAllApp;
import aulaall.controlador.CatalogoControlador;
import aulaall.controlador.FavoritosControlador;
import aulaall.modelo.entidades.Area;
import aulaall.modelo.entidades.Material;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Pantalla principal del estudiante: catálogo de material (RF-03), filtro por área (RF-02),
 * búsqueda (RF-04) y botón de favoritos (RF-08). Desde aquí cualquier material está a un clic
 * de abrirse en modo lectura (RNF-03).
 */
public class VentanaCatalogo {

    private final CatalogoControlador controlador = new CatalogoControlador();
    private final FavoritosControlador favoritos = new FavoritosControlador();

    private final String busquedaInicial;
    private String busqueda;
    private Area areaSeleccionada;
    private Set<Integer> idsFavoritos = new HashSet<>();

    private FlowPane tarjetas;
    private Label mensajeVacio;

    /**
     * @param busquedaInicial texto de búsqueda con el que abre (puede ser vacío)
     */
    public VentanaCatalogo(String busquedaInicial) {
        this.busquedaInicial = busquedaInicial == null ? "" : busquedaInicial;
        this.busqueda = this.busquedaInicial;
    }

    /**
     * Construye la pantalla.
     *
     * @return raíz de la pantalla
     */
    public Parent construir() {
        Label titulo = new Label("Tu material de estudio");
        titulo.getStyleClass().add("titulo-pagina");
        Label subtitulo = new Label("Lecturas cortas para aprender a tu ritmo. Elige un tema y empieza.");
        subtitulo.getStyleClass().add("subtitulo");

        HBox filtroAreas = construirFiltroAreas();

        mensajeVacio = Componentes.mensajeVacio("");
        mensajeVacio.setVisible(false);
        mensajeVacio.setManaged(false);

        tarjetas = new FlowPane(20, 20);
        tarjetas.setPrefWrapLength(1000);

        VBox contenido = new VBox(8, titulo, subtitulo, filtroAreas, mensajeVacio, tarjetas);
        VBox.setMargin(filtroAreas, new Insets(16, 0, 12, 0));
        contenido.setPadding(new Insets(28, 32, 20, 32));

        ScrollPane scroll = new ScrollPane(contenido);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-transparente");
        tarjetas.prefWrapLengthProperty().bind(scroll.widthProperty().subtract(80));

        BorderPane raiz = new BorderPane(scroll);
        raiz.setTop(Componentes.encabezadoEstudiante(busquedaInicial, texto -> {
            busqueda = texto;
            refrescar();
        }));
        raiz.setBottom(Componentes.pie("Espacio del estudiante"));
        raiz.getStyleClass().add("raiz");

        refrescar();
        return raiz;
    }

    private HBox construirFiltroAreas() {
        Label etiqueta = new Label("Área");
        etiqueta.getStyleClass().add("etiqueta-campo");
        etiqueta.setMinWidth(60);

        FlowPane chips = new FlowPane(10, 10);
        ToggleGroup grupo = new ToggleGroup();
        ToggleButton todas = crearChip("Todas", null, grupo);
        todas.setSelected(true);
        chips.getChildren().add(todas);
        try {
            for (Area area : controlador.listarAreas()) {
                chips.getChildren().add(crearChip(area.getNombre(), area, grupo));
            }
        } catch (SQLException e) {
            Componentes.mostrarError("Error", "No se pudieron cargar las áreas.");
        }
        // Siempre debe haber un área seleccionada (o "Todas").
        grupo.selectedToggleProperty().addListener((obs, anterior, nueva) -> {
            if (nueva == null) {
                anterior.setSelected(true);
            }
        });

        etiqueta.setPadding(new Insets(8, 0, 0, 0));
        HBox fila = new HBox(16, etiqueta, chips);
        fila.setAlignment(Pos.TOP_LEFT);
        return fila;
    }

    private ToggleButton crearChip(String texto, Area area, ToggleGroup grupo) {
        ToggleButton chip = new ToggleButton(texto);
        chip.getStyleClass().add("chip");
        chip.setToggleGroup(grupo);
        chip.selectedProperty().addListener((obs, antes, ahora) -> {
            chip.setGraphic(ahora ? Componentes.colorear(Componentes.icono(Componentes.ICONO_CHECK, 16), "white") : null);
            if (ahora) {
                areaSeleccionada = area;
                refrescar();
            }
        });
        return chip;
    }

    /** Vuelve a consultar el catálogo con la búsqueda y el área actuales. */
    private void refrescar() {
        if (tarjetas == null) {
            return;
        }
        tarjetas.getChildren().clear();
        try {
            idsFavoritos = new HashSet<>(controlador.idsFavoritos());
            CatalogoControlador.ResultadoCatalogo resultado = controlador.consultar(busqueda, areaSeleccionada);
            if (resultado.estaVacio()) {
                mensajeVacio.setText(resultado.mensajeVacio());
                mensajeVacio.setVisible(true);
                mensajeVacio.setManaged(true);
                return;
            }
            mensajeVacio.setVisible(false);
            mensajeVacio.setManaged(false);
            List<Material> materiales = resultado.materiales();
            for (int i = 0; i < materiales.size(); i++) {
                tarjetas.getChildren().add(crearTarjeta(materiales.get(i), i == 0));
            }
        } catch (SQLException e) {
            mensajeVacio.setText("No se pudo cargar el catálogo. Revisa la conexión con la base de datos.");
            mensajeVacio.setVisible(true);
            mensajeVacio.setManaged(true);
        }
    }

    private VBox crearTarjeta(Material material, boolean destacada) {
        Button corazon = Componentes.botonCorazon(idsFavoritos.contains(material.getIdMaterial()));
        corazon.setOnAction(e -> alternarFavorito(material, corazon));
        String busquedaActual = busqueda;
        return Componentes.tarjetaMaterial(material, corazon, null, destacada,
                () -> AulaAllApp.mostrarLectura(material.getIdMaterial(),
                        () -> AulaAllApp.mostrarCatalogo(busquedaActual)));
    }

    /**
     * Guarda el material en favoritos (RF-08). Si ya estaba guardado, avisa que no se duplica
     * y ofrece quitarlo.
     */
    private void alternarFavorito(Material material, Button corazon) {
        try {
            if (favoritos.guardar(material.getIdMaterial())) {
                idsFavoritos.add(material.getIdMaterial());
                Componentes.actualizarCorazon(corazon, true);
            } else {
                boolean quitar = Componentes.confirmar("Ya está en favoritos",
                        "\"" + material.getTitulo() + "\"\n\n" + FavoritosControlador.MSG_YA_EN_FAVORITOS
                                + "\n¿Quieres quitarlo de tus favoritos?",
                        "Quitar de favoritos", "Mantener");
                if (quitar && favoritos.quitar(material.getIdMaterial())) {
                    idsFavoritos.remove(material.getIdMaterial());
                    Componentes.actualizarCorazon(corazon, false);
                }
            }
        } catch (SQLException e) {
            Componentes.mostrarError("Favoritos", "No se pudo guardar el favorito. Intenta de nuevo.");
        }
    }
}
