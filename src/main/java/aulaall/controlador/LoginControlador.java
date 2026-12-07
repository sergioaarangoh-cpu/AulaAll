package aulaall.controlador;

import aulaall.AulaAllApp;
import aulaall.modelo.dao.UsuarioDAO;
import aulaall.modelo.entidades.Rol;
import aulaall.modelo.entidades.Usuario;
import aulaall.util.CifradoContrasenia;
import aulaall.util.SesionActual;
import aulaall.util.Validador;
import aulaall.vista.Componentes;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

/**
 * Controlador de la pantalla de inicio de sesión (login-view.fxml).
 * <ul>
 *     <li>RF-01: entrar con correo institucional y contraseña; si son incorrectos se muestra
 *     "Usuario o contraseña incorrectos" sin cambiar de pantalla.</li>
 *     <li>RNF-02: las contraseñas se verifican contra el hash BCrypt y deben tener mínimo 8 caracteres.</li>
 *     <li>Registro de estudiantes nuevos con la contraseña cifrada.</li>
 * </ul>
 */
public class LoginControlador {

    /** Caso de fallo de RF-01. */
    public static final String MSG_CREDENCIALES_INCORRECTAS = "Usuario o contraseña incorrectos";
    /** Error de conexión con la base de datos. */
    public static final String MSG_SIN_BASE_DATOS =
            "No se pudo conectar con la base de datos. Verifica que MySQL esté encendido.";

    @FXML private TextField txtCorreo;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMensaje;
    @FXML private Button btnIngresar;

    private final UsuarioDAO usuarioDAO;

    public LoginControlador() {
        this(new UsuarioDAO());
    }

    public LoginControlador(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @FXML
    private void initialize() {
        ocultarMensaje();
        // Al escribir de nuevo, el mensaje de error desaparece.
        txtCorreo.textProperty().addListener((obs, a, b) -> ocultarMensaje());
        txtPassword.textProperty().addListener((obs, a, b) -> ocultarMensaje());
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String correo = txtCorreo.getText() == null ? "" : txtCorreo.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText();

        String error = Validador.validarCorreo(correo);
        if (error == null) {
            error = Validador.validarContrasenia(password);
        }
        if (error != null) {
            mostrarAlerta(error);
            return;
        }

        try {
            Usuario usuario = autenticar(correo, password);
            if (usuario == null) {
                // Primero se limpia la contraseña (eso oculta mensajes anteriores) y luego se muestra el error.
                txtPassword.clear();
                txtPassword.requestFocus();
                mostrarAlerta(MSG_CREDENCIALES_INCORRECTAS);
                return;
            }
            SesionActual.iniciar(usuario);
            AulaAllApp.mostrarPantallaPrincipal();
        } catch (SQLException e) {
            mostrarAlerta(MSG_SIN_BASE_DATOS);
        }
    }

    @FXML
    private void handleRegistro(ActionEvent event) {
        mostrarDialogoRegistro();
    }

    /**
     * Verifica el correo y la contraseña contra la base de datos.
     *
     * @param correo   correo institucional
     * @param password contraseña escrita
     * @return el usuario autenticado, o {@code null} si las credenciales son incorrectas
     * @throws SQLException si no hay conexión con la base de datos
     */
    public Usuario autenticar(String correo, String password) throws SQLException {
        Usuario usuario = usuarioDAO.buscarPorEmail(correo);
        if (usuario == null || !CifradoContrasenia.verificar(password, usuario.getContraseniaHash())) {
            return null;
        }
        return usuario;
    }

    /**
     * Registra una cuenta de estudiante con la contraseña cifrada (RNF-02).
     *
     * @param nombre       nombre completo
     * @param correo       correo institucional
     * @param contrasenia  contraseña
     * @param confirmacion confirmación de la contraseña
     * @return mensaje de error, o {@code null} si se registró
     * @throws SQLException si falla la base de datos
     */
    public String registrar(String nombre, String correo, String contrasenia, String confirmacion) throws SQLException {
        if (nombre == null || nombre.isBlank()) {
            return "Escribe tu nombre completo.";
        }
        if (nombre.trim().length() > 100) {
            return "El nombre no puede tener más de 100 caracteres.";
        }
        String error = Validador.validarCorreo(correo);
        if (error != null) {
            return error;
        }
        error = Validador.validarContrasenia(contrasenia);
        if (error != null) {
            return error;
        }
        if (!contrasenia.equals(confirmacion)) {
            return "Las contraseñas no coinciden.";
        }
        if (usuarioDAO.existeEmail(correo)) {
            return "Ya existe una cuenta con ese correo.";
        }
        usuarioDAO.registrar(nombre, correo, CifradoContrasenia.hashear(contrasenia), Rol.ESTUDIANTE);
        return null;
    }

    private void mostrarDialogoRegistro() {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Crear cuenta de estudiante");
        dialogo.setHeaderText("Crea tu cuenta con tu correo institucional");
        Componentes.prepararDialogo(dialogo);

        TextField nombre = new TextField();
        nombre.setPromptText("Nombre completo");
        TextField correo = new TextField(txtCorreo.getText());
        correo.setPromptText("usuario@autonoma.edu.co");
        PasswordField clave = new PasswordField();
        clave.setPromptText("Mínimo " + Validador.LONGITUD_MINIMA_CONTRASENIA + " caracteres");
        PasswordField confirmar = new PasswordField();
        confirmar.setPromptText("Repite la contraseña");
        Label error = new Label();
        error.getStyleClass().add("mensaje-error");
        error.setWrapText(true);
        error.setManaged(false);
        error.setVisible(false);

        VBox campos = new VBox(6,
                Componentes.etiquetaCampo("Nombre completo"), nombre,
                Componentes.etiquetaCampo("Correo institucional"), correo,
                Componentes.etiquetaCampo("Contraseña"), clave,
                Componentes.etiquetaCampo("Confirmar contraseña"), confirmar,
                error);
        campos.setPadding(new Insets(10, 4, 4, 4));
        campos.setPrefWidth(360);
        dialogo.getDialogPane().setContent(campos);

        ButtonType crear = new ButtonType("Crear cuenta", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, crear);
        Button botonCrear = (Button) dialogo.getDialogPane().lookupButton(crear);
        botonCrear.getStyleClass().add("boton-primario");

        // Se valida antes de cerrar el diálogo; si hay error, el diálogo sigue abierto.
        botonCrear.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                String mensaje = registrar(nombre.getText(), correo.getText(), clave.getText(), confirmar.getText());
                if (mensaje != null) {
                    error.setText(mensaje);
                    error.setManaged(true);
                    error.setVisible(true);
                    ev.consume();
                }
            } catch (SQLException e) {
                error.setText(MSG_SIN_BASE_DATOS);
                error.setManaged(true);
                error.setVisible(true);
                ev.consume();
            }
            // El mensaje de error agrega una línea: se ajusta la ventana para que los botones no queden cortados.
            if (ev.isConsumed()) {
                dialogo.getDialogPane().getScene().getWindow().sizeToScene();
            }
        });

        dialogo.showAndWait().ifPresent(respuesta -> {
            if (respuesta == crear) {
                txtCorreo.setText(correo.getText().trim());
                txtPassword.clear();
                Componentes.mostrarInformacion("Cuenta creada", "Tu cuenta fue creada. Ya puedes iniciar sesión.");
                txtPassword.requestFocus();
            }
        });
    }

    private void mostrarAlerta(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setVisible(true);
        lblMensaje.setManaged(true);
    }

    private void ocultarMensaje() {
        lblMensaje.setVisible(false);
        lblMensaje.setManaged(false);
    }
}
