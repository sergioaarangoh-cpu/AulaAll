package aulaall.vista;

import aulaall.AulaAllApp;
import aulaall.controlador.FavoritosControlador;
import aulaall.modelo.entidades.Favorito;
import aulaall.modelo.entidades.Lectura;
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
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Pantalla "Tus materiales" del estudiante con dos pestañas:
 * <ul>
 *     <li>Favoritos (RF-08): materiales guardados, con opción de quitarlos.</li>
 *     <li>Historial (RF-10): materiales leídos, del más reciente al más antiguo; desde aquí
 *     se retoma la lectura donde quedó (RF-09).</li>
 * </ul>
 */
public class VentanaFavoritosHistorial {

    private final FavoritosControlador controlador = new FavoritosControlador();
    private boolean mostrandoHistorial;

    private FlowPane tarjetas;
    private Label mensajeVacio;

    /**
     * @param historial {@code true} para abrir en la pestaña de historial
     */
    public VentanaFavoritosHistorial(boolean historial) {
        this.mostrandoHistorial = historial;
    }

    /**
     * Construye la pantalla.
     *
     * @return raíz de la pantalla
     */
    public Parent construir() {
        Label titulo = new Label("Tus materiales");
        titulo.getStyleClass().add("titulo-pagina");
        Label subtitulo = new Label("Guarda lo que te interesa y vuelve a tus lecturas a tu ritmo.");
        subtitulo.getStyleClass().add("subtitulo");

        ToggleGroup grupo = new ToggleGroup();
        ToggleButton pestaniaFavoritos = crearPestania("Favoritos", Componentes.ICONO_CORAZON_LLENO, grupo, false);
        ToggleButton pestaniaHistorial = crearPestania("Historial", Componentes.ICONO_HISTORIAL, grupo, true);
        (mostrandoHistorial ? pestaniaHistorial : pestaniaFavoritos).setSelected(true);
        grupo.selectedToggleProperty().addListener((obs, anterior, nueva) -> {
            if (nueva == null) {
                anterior.setSelected(true);
            }
        });

        Button volver = Componentes.boton("Volver al catálogo", null, "boton-secundario");
        volver.setOnAction(e -> AulaAllApp.mostrarCatalogo(""));

        HBox barraPestanias = new HBox(0, pestaniaFavoritos, pestaniaHistorial, Componentes.espaciador(), volver);
        barraPestanias.setAlignment(Pos.CENTER_LEFT);

        mensajeVacio = Componentes.mensajeVacio("");
        mensajeVacio.setVisible(false);
        mensajeVacio.setManaged(false);

        tarjetas = new FlowPane(20, 20);

        VBox contenido = new VBox(8, titulo, subtitulo, barraPestanias, mensajeVacio, tarjetas);
        VBox.setMargin(barraPestanias, new Insets(18, 0, 14, 0));
        contenido.setPadding(new Insets(28, 32, 20, 32));

        ScrollPane scroll = new ScrollPane(contenido);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-transparente");
        tarjetas.prefWrapLengthProperty().bind(scroll.widthProperty().subtract(80));

        BorderPane raiz = new BorderPane(scroll);
        raiz.setTop(Componentes.encabezadoEstudiante("", texto -> {
            if (texto != null && !texto.isBlank()) {
                AulaAllApp.mostrarCatalogo(texto);
            }
        }));
        raiz.setBottom(Componentes.pie("Espacio del estudiante"));
        raiz.getStyleClass().add("raiz");

        refrescar();
        return raiz;
    }

    private ToggleButton crearPestania(String texto, String icono, ToggleGroup grupo, boolean esHistorial) {
        ToggleButton b = new ToggleButton(texto, Componentes.icono(icono, 18));
        b.setGraphicTextGap(8);
        b.getStyleClass().add("pestania");
        b.setToggleGroup(grupo);
        b.selectedProperty().addListener((obs, antes, ahora) -> {
            if (ahora) {
                mostrandoHistorial = esHistorial;
                refrescar();
            }
        });
        return b;
    }

    private void refrescar() {
        if (tarjetas == null) {
            return;
        }
        tarjetas.getChildren().clear();
        try {
            if (mostrandoHistorial) {
                mostrarHistorial();
            } else {
                mostrarFavoritos();
            }
        } catch (SQLException e) {
            mostrarVacio("No se pudieron cargar tus materiales. Revisa la conexión con la base de datos.");
        }
    }

    private void mostrarFavoritos() throws SQLException {
        List<Favorito> lista = controlador.listarFavoritos();
        if (lista.isEmpty()) {
            mostrarVacio(FavoritosControlador.MSG_SIN_FAVORITOS);
            return;
        }
        ocultarVacio();
        for (int i = 0; i < lista.size(); i++) {
            Material m = lista.get(i).getMaterial();
            Button quitar = Componentes.boton("Quitar de favoritos", null, "boton-secundario");
            quitar.setStyle("-fx-font-size: 13px; -fx-padding: 5 10 5 10;");
            quitar.setOnAction(e -> {
                try {
                    controlador.quitar(m.getIdMaterial());
                    refrescar();
                } catch (SQLException ex) {
                    Componentes.mostrarError("Favoritos", "No se pudo quitar el material de favoritos.");
                }
            });
            tarjetas.getChildren().add(Componentes.tarjetaMaterial(m, quitar, null, i == 0,
                    () -> AulaAllApp.mostrarLectura(m.getIdMaterial(), () -> AulaAllApp.mostrarFavoritosHistorial(false))));
        }
    }

    private void mostrarHistorial() throws SQLException {
        List<Lectura> lista = controlador.listarHistorial();
        if (lista.isEmpty()) {
            mostrarVacio(FavoritosControlador.MSG_SIN_HISTORIAL);
            return;
        }
        ocultarVacio();
        Set<Integer> idsFavoritos = new HashSet<>();
        for (Favorito f : controlador.listarFavoritos()) {
            idsFavoritos.add(f.getIdMaterial());
        }
        LocalDate hoy = LocalDate.now();
        for (int i = 0; i < lista.size(); i++) {
            Lectura lectura = lista.get(i);
            Material m = lectura.getMaterial();
            Button corazon = Componentes.botonCorazon(idsFavoritos.contains(m.getIdMaterial()));
            corazon.setOnAction(e -> alternarFavorito(m, corazon));
            String fecha = FavoritosControlador.describirFechaLectura(lectura.getFechaUltimaLectura(), hoy);
            tarjetas.getChildren().add(Componentes.tarjetaMaterial(m, corazon, fecha, i == 0,
                    () -> AulaAllApp.mostrarLectura(m.getIdMaterial(), () -> AulaAllApp.mostrarFavoritosHistorial(true))));
        }
    }

    private void alternarFavorito(Material material, Button corazon) {
        try {
            if (controlador.guardar(material.getIdMaterial())) {
                Componentes.actualizarCorazon(corazon, true);
            } else {
                boolean quitar = Componentes.confirmar("Ya está en favoritos",
                        "\"" + material.getTitulo() + "\"\n\n" + FavoritosControlador.MSG_YA_EN_FAVORITOS
                                + "\n¿Quieres quitarlo de tus favoritos?",
                        "Quitar de favoritos", "Mantener");
                if (quitar && controlador.quitar(material.getIdMaterial())) {
                    Componentes.actualizarCorazon(corazon, false);
                }
            }
        } catch (SQLException e) {
            Componentes.mostrarError("Favoritos", "No se pudo guardar el favorito. Intenta de nuevo.");
        }
    }

    private void mostrarVacio(String texto) {
        mensajeVacio.setText(texto);
        mensajeVacio.setVisible(true);
        mensajeVacio.setManaged(true);
    }

    private void ocultarVacio() {
        mensajeVacio.setVisible(false);
        mensajeVacio.setManaged(false);
    }
}
