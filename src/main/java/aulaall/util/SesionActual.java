package aulaall.util;

import aulaall.modelo.entidades.Usuario;

/**
 * Guarda el usuario que inició sesión mientras la aplicación está abierta (RF-01, RF-15).
 *
 * @author Sergio Arango y Juan Echeverri
 * @version 1.0
 */
public final class SesionActual {

    private static Usuario usuario;
    private static volatile boolean cargaEnCurso;

    private SesionActual() {
    }

    /**
     * Inicia la sesión del usuario autenticado.
     *
     * @param usuarioAutenticado usuario que ingresó correctamente
     */
    public static void iniciar(Usuario usuarioAutenticado) {
        usuario = usuarioAutenticado;
        cargaEnCurso = false;
    }

    /** Cierra la sesión actual. */
    public static void cerrar() {
        usuario = null;
        cargaEnCurso = false;
    }

    /**
     * @return usuario con sesión iniciada, o null si no hay sesión
     */
    public static Usuario getUsuario() {
        return usuario;
    }

    /**
     * @return true si hay un usuario con sesión iniciada
     */
    public static boolean haySesion() {
        return usuario != null;
    }

    /**
     * @return true si se está subiendo un archivo en este momento
     */
    public static boolean isCargaEnCurso() {
        return cargaEnCurso;
    }

    /**
     * Marca si hay una carga de archivo en curso.
     *
     * @param enCurso true al empezar la carga, false al terminar
     */
    public static void setCargaEnCurso(boolean enCurso) {
        cargaEnCurso = enCurso;
    }
}
