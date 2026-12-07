package aulaall.vista;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;

/**
 * Pantalla de inicio de sesión (RF-01). La interfaz está en {@code templates/login-view.fxml}
 * y su lógica en {@link aulaall.controlador.LoginControlador}.
 */
public class VentanaLogin {

    private static final String FXML = "/templates/login-view.fxml";

    /**
     * Carga la pantalla desde el FXML.
     *
     * @return raíz de la pantalla
     */
    public Parent construir() {
        URL recurso = VentanaLogin.class.getResource(FXML);
        try {
            if (recurso == null) {
                throw new IOException("No se encontró " + FXML);
            }
            return FXMLLoader.load(recurso);
        } catch (IOException e) {
            e.printStackTrace();
            Label error = new Label("No se pudo cargar la pantalla de inicio de sesión: " + e.getMessage());
            error.getStyleClass().add("mensaje-error");
            StackPane raiz = new StackPane(error);
            raiz.getStyleClass().add("raiz");
            return raiz;
        }
    }
}
