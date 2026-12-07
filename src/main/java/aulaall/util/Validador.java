package aulaall.util;

import aulaall.modelo.entidades.Usuario;

import java.io.File;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validaciones de datos de entrada. Cada método devuelve el mensaje de error que
 * se le muestra al usuario, o {@code null} si el dato es válido.
 */
public final class Validador {

    /** Mínimo de caracteres de una contraseña (RNF-02). */
    public static final int LONGITUD_MINIMA_CONTRASENIA = 8;
    /** Máximo de caracteres de un título (columna VARCHAR(150)). */
    public static final int LONGITUD_MAXIMA_TITULO = 150;
    /** Extensiones de archivo permitidas al subir material (RF-11). */
    public static final String[] EXTENSIONES_PERMITIDAS = {".txt", ".md"};
    /** Tamaño máximo de archivo: 60 KB, cabe en la columna TEXT de MySQL (RF-11). */
    public static final long TAMANIO_MAXIMO_ARCHIVO_BYTES = 60L * 1024;
    /** Palabras por minuto usadas para estimar el tiempo de lectura. */
    public static final int PALABRAS_POR_MINUTO = 200;

    private static final Pattern CORREO_INSTITUCIONAL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\\.)*autonoma\\.edu\\.co$");

    private Validador() {
    }

    /**
     * Valida que el correo sea institucional de la UAM (termina en autonoma.edu.co).
     *
     * @param correo correo escrito
     * @return mensaje de error o {@code null} si es válido
     */
    public static String validarCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            return "Ingresa tu correo institucional.";
        }
        if (!esCorreoInstitucional(correo)) {
            return "Ingresa un correo institucional válido (@autonoma.edu.co).";
        }
        return null;
    }

    /**
     * @param correo correo a revisar
     * @return {@code true} si es un correo @autonoma.edu.co
     */
    public static boolean esCorreoInstitucional(String correo) {
        return correo != null && CORREO_INSTITUCIONAL.matcher(correo.trim().toLowerCase(Locale.ROOT)).matches();
    }

    /**
     * Valida la longitud mínima de la contraseña (RNF-02).
     *
     * @param contrasenia contraseña escrita
     * @return mensaje de error o {@code null} si es válida
     */
    public static String validarContrasenia(String contrasenia) {
        if (contrasenia == null || contrasenia.isEmpty()) {
            return "Ingresa tu contraseña.";
        }
        if (contrasenia.length() < LONGITUD_MINIMA_CONTRASENIA) {
            return "La contraseña debe tener mínimo " + LONGITUD_MINIMA_CONTRASENIA + " caracteres.";
        }
        return null;
    }

    /**
     * Valida el título de un material.
     *
     * @param titulo título escrito por el docente
     * @return mensaje de error o {@code null} si es válido
     */
    public static String validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            return "Escribe un título.";
        }
        if (titulo.trim().length() > LONGITUD_MAXIMA_TITULO) {
            return "El título no puede tener más de " + LONGITUD_MAXIMA_TITULO + " caracteres.";
        }
        return null;
    }

    /**
     * Valida el formato y el tamaño del archivo de material (RF-11).
     * Si falla por tamaño, el mensaje incluye el tamaño límite permitido.
     *
     * @param archivo archivo elegido
     * @return mensaje de error o {@code null} si es válido
     */
    public static String validarArchivoMaterial(File archivo) {
        if (archivo == null) {
            return "Elige un archivo.";
        }
        if (!archivo.isFile() || !archivo.canRead()) {
            return "No se pudo leer el archivo seleccionado.";
        }
        if (!tieneExtensionPermitida(archivo.getName())) {
            return "Formato no permitido. Sólo se aceptan archivos de texto ("
                    + String.join(", ", EXTENSIONES_PERMITIDAS) + ").";
        }
        if (archivo.length() == 0) {
            return "El archivo está vacío.";
        }
        if (archivo.length() > TAMANIO_MAXIMO_ARCHIVO_BYTES) {
            return "El archivo es demasiado grande. El tamaño máximo permitido es "
                    + (TAMANIO_MAXIMO_ARCHIVO_BYTES / 1024) + " KB.";
        }
        return null;
    }

    /**
     * @param nombreArchivo nombre del archivo
     * @return {@code true} si su extensión está en {@link #EXTENSIONES_PERMITIDAS}
     */
    public static boolean tieneExtensionPermitida(String nombreArchivo) {
        if (nombreArchivo == null) {
            return false;
        }
        String nombre = nombreArchivo.toLowerCase(Locale.ROOT);
        for (String ext : EXTENSIONES_PERMITIDAS) {
            if (nombre.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Indica si un tamaño de letra está dentro de los límites permitidos (RF-06, RNF-03).
     *
     * @param tamanio tamaño en píxeles
     * @return {@code true} si está entre el mínimo y el máximo
     */
    public static boolean esTamanioLetraValido(int tamanio) {
        return tamanio >= Usuario.TAMANIO_LETRA_MINIMO && tamanio <= Usuario.TAMANIO_LETRA_MAXIMO;
    }

    /**
     * Indica si el sistema operativo es compatible: Windows 10 u 11 (RNF-04).
     * Algunas versiones de Java reportan Windows 11 como "Windows 10", por eso se aceptan ambos nombres.
     *
     * @param nombreSistema valor de {@code System.getProperty("os.name")}
     * @return {@code true} si es Windows 10 u 11
     */
    public static boolean esSistemaOperativoCompatible(String nombreSistema) {
        if (nombreSistema == null) {
            return false;
        }
        String nombre = nombreSistema.trim().toLowerCase(Locale.ROOT);
        return nombre.equals("windows 10") || nombre.equals("windows 11");
    }

    /**
     * Estima el tiempo de lectura de un texto a {@value #PALABRAS_POR_MINUTO} palabras por minuto.
     *
     * @param texto contenido
     * @return minutos estimados, mínimo 1 (la base de datos no permite 0)
     */
    public static int estimarTiempoLectura(String texto) {
        if (texto == null || texto.isBlank()) {
            return 1;
        }
        int palabras = texto.trim().split("\\s+").length;
        return Math.max(1, (int) Math.ceil(palabras / (double) PALABRAS_POR_MINUTO));
    }
}
