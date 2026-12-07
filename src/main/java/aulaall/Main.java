package aulaall;

import javafx.application.Application;

/**
 * Punto de entrada de AulaAll.
 * <p>
 * Se usa una clase que no extiende {@link Application} para poder ejecutar el proyecto
 * desde IntelliJ (botón Run) sin configurar el module-path de JavaFX.
 */
public class Main {

    public static void main(String[] args) {
        Application.launch(AulaAllApp.class, args);
    }
}
