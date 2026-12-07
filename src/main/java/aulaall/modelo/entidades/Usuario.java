package aulaall.modelo.entidades;

import java.time.LocalDateTime;

/**
 * Usuario del sistema (estudiante o docente). Corresponde a la tabla {@code usuario}.
 * <p>
 * Guarda también las preferencias de lectura del estudiante: tamaño de letra (RF-06)
 * y tema de color (RF-07), para que se mantengan en todos los materiales.
 */
public class Usuario {

    /** Tamaño de letra por defecto en el modo lectura (RNF-03 pide mínimo 16). */
    public static final int TAMANIO_LETRA_POR_DEFECTO = 18;
    /** Tamaño mínimo permitido de letra (RNF-03). */
    public static final int TAMANIO_LETRA_MINIMO = 16;
    /** Tamaño máximo permitido de letra (restricción CHECK de la base de datos). */
    public static final int TAMANIO_LETRA_MAXIMO = 32;
    /** Tema de color por defecto. */
    public static final String TEMA_POR_DEFECTO = "azul";

    private int idUsuario;
    private String nombre;
    private String email;
    private String contraseniaHash;
    private Rol rol;
    private LocalDateTime fechaRegistro;
    private int tamanioLetra = TAMANIO_LETRA_POR_DEFECTO;
    private String temaColor = TEMA_POR_DEFECTO;

    public Usuario() {
    }

    public Usuario(int idUsuario, String nombre, String email, Rol rol) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
    }

    /** @return {@code true} si el usuario es docente. */
    public boolean esDocente() {
        return rol != null && rol.esDocente();
    }

    /** @return {@code true} si el usuario es estudiante. */
    public boolean esEstudiante() {
        return rol != null && rol.esEstudiante();
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContraseniaHash() {
        return contraseniaHash;
    }

    public void setContraseniaHash(String contraseniaHash) {
        this.contraseniaHash = contraseniaHash;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public int getTamanioLetra() {
        return tamanioLetra;
    }

    public void setTamanioLetra(int tamanioLetra) {
        this.tamanioLetra = tamanioLetra;
    }

    public String getTemaColor() {
        return temaColor;
    }

    public void setTemaColor(String temaColor) {
        this.temaColor = temaColor;
    }

    @Override
    public String toString() {
        return nombre + " <" + email + ">";
    }
}
