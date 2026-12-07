package aulaall.vista;

import aulaall.AulaAllApp;
import aulaall.controlador.DocenteControlador;
import aulaall.modelo.entidades.Material;
import aulaall.util.SesionActual;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

/**
 * Pantalla principal del docente ("Mis materiales"): lista su material con las acciones
 * de editar (RF-13) y eliminar (RF-14), y el botón para subir material nuevo (RF-11).
 * <p>
 * Con la casilla "Ver material de otros docentes" se muestra todo el catálogo; si intenta
 * editar o eliminar un material ajeno, el sistema no lo permite.
 */
public class VentanaDocente {

    private final DocenteControlador controlador = new DocenteControlador();

    private TableView<Material> tabla;
    private TableColumn<Material, String> columnaAutor;
    private Label contador;
    private CheckBox verTodos;

    /**
     * Construye la pantalla.
     *
     * @return raíz de la pantalla
     */
    public Parent construir() {
        Button subir = Componentes.boton("Subir material", Componentes.ICONO_SUBIR, "boton-primario");
        subir.setOnAction(e -> AulaAllApp.mostrarFormularioMaterial(null));

        HBox encabezado = new HBox(Componentes.logo(), Componentes.espaciador(), subir, Componentes.botonCerrarSesion());
        encabezado.getStyleClass().add("encabezado");

        Label titulo = new Label("Mis materiales");
        titulo.getStyleClass().add("titulo-pagina");
        contador = new Label();
        contador.getStyleClass().add("texto-meta");
        HBox filaTitulo = new HBox(titulo, Componentes.espaciador(), contador);
        filaTitulo.setAlignment(Pos.CENTER_LEFT);

        String nombre = SesionActual.haySesion() ? SesionActual.getUsuario().getNombre() : "";
        Label subtitulo = new Label("Hola, " + nombre + ". Gestiona el material breve que compartes con tus estudiantes.");
        subtitulo.getStyleClass().add("subtitulo");

        verTodos = new CheckBox("Ver material de otros docentes");
        verTodos.setOnAction(e -> refrescar());

        tabla = construirTabla();
        VBox.setVgrow(tabla, Priority.ALWAYS);

        VBox contenido = new VBox(8, filaTitulo, subtitulo, verTodos, tabla);
        VBox.setMargin(verTodos, new Insets(6, 0, 6, 0));
        contenido.setPadding(new Insets(28, 32, 12, 32));

        BorderPane raiz = new BorderPane(contenido);
        raiz.setTop(encabezado);
        raiz.setBottom(Componentes.pie("Espacio docente"));
        raiz.getStyleClass().add("raiz");

        refrescar();
        return raiz;
    }

    private TableView<Material> construirTabla() {
        TableView<Material> t = new TableView<>();
        t.getStyleClass().add("tabla");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.setPlaceholder(Componentes.mensajeVacio("Aún no has subido material. Usa \"Subir material\" para empezar."));

        TableColumn<Material, String> colTitulo = new TableColumn<>("Título del material");
        colTitulo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTitulo()));
        colTitulo.setPrefWidth(330);
        colTitulo.setStyle("-fx-font-weight: bold;");

        TableColumn<Material, String> colArea = new TableColumn<>("Área");
        colArea.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombreArea()));
        colArea.setPrefWidth(180);

        TableColumn<Material, String> colTiempo = new TableColumn<>("Lectura");
        colTiempo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTiempoLecturaMin() + " min"));
        colTiempo.setPrefWidth(90);

        columnaAutor = new TableColumn<>("Autor");
        columnaAutor.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombreDocente()));
        columnaAutor.setPrefWidth(170);

        TableColumn<Material, Material> colAcciones = new TableColumn<>("Acciones");
        colAcciones.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colAcciones.setPrefWidth(250);
        colAcciones.setSortable(false);
        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button editar = Componentes.boton("Editar", Componentes.ICONO_EDITAR, "boton-secundario");
            private final Button eliminar = Componentes.boton("Eliminar", Componentes.ICONO_BORRAR, "boton-secundario");
            private final HBox caja = new HBox(10, editar, eliminar);

            {
                caja.setAlignment(Pos.CENTER_LEFT);
                editar.setOnAction(e -> editarMaterial(getItem()));
                eliminar.setOnAction(e -> eliminarMaterial(getItem()));
            }

            @Override
            protected void updateItem(Material material, boolean vacio) {
                super.updateItem(material, vacio);
                setGraphic(vacio || material == null ? null : caja);
            }
        });

        t.getColumns().addAll(List.of(colTitulo, colArea, colTiempo, columnaAutor, colAcciones));
        return t;
    }

    private void refrescar() {
        boolean todos = verTodos.isSelected();
        columnaAutor.setVisible(todos);
        try {
            List<Material> propios = controlador.listarMisMateriales();
            contador.setText(propios.size() + (propios.size() == 1 ? " material subido" : " materiales subidos"));
            tabla.setItems(FXCollections.observableArrayList(todos ? controlador.listarTodos() : propios));
        } catch (SQLException e) {
            tabla.setItems(FXCollections.observableArrayList());
            Componentes.mostrarError("Error", "No se pudo cargar el material. Revisa la conexión con la base de datos.");
        }
    }

    /** RF-13: sólo se puede editar el material propio. */
    private void editarMaterial(Material material) {
        if (material == null) {
            return;
        }
        if (!controlador.puedeModificar(material)) {
            Componentes.mostrarAviso("Acción no permitida", DocenteControlador.MSG_SOLO_PROPIOS);
            return;
        }
        AulaAllApp.mostrarFormularioMaterial(material);
    }

    /** RF-14: confirma antes de eliminar; con "No" el material queda igual. */
    private void eliminarMaterial(Material material) {
        if (material == null) {
            return;
        }
        if (!controlador.puedeModificar(material)) {
            Componentes.mostrarAviso("Acción no permitida", DocenteControlador.MSG_SOLO_PROPIOS);
            return;
        }
        Label nombre = new Label(material.getTitulo());
        nombre.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Label area = new Label(material.getNombreArea());
        area.getStyleClass().add("texto-meta");
        VBox caja = new VBox(4, nombre, area);
        caja.getStyleClass().add("caja-material-dialogo");
        Label advertencia = new Label("Desaparecerá del catálogo para todos los estudiantes. Esta acción no se puede deshacer.");
        advertencia.setWrapText(true);
        VBox contenido = new VBox(14, caja, advertencia);
        contenido.setPrefWidth(420);

        boolean confirmado = Componentes.confirmar("¿Seguro que quieres eliminar este material?", contenido,
                "Sí, eliminar", "No, cancelar");
        if (!confirmado) {
            return;
        }
        try {
            if (controlador.eliminar(material)) {
                refrescar();
            } else {
                Componentes.mostrarAviso("No se eliminó", "El material ya no existe o no es de tu autoría.");
                refrescar();
            }
        } catch (SQLException e) {
            Componentes.mostrarError("Error", "No se pudo eliminar el material. Intenta de nuevo.");
        }
    }
}
