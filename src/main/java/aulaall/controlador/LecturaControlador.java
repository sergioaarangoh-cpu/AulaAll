package aulaall.controlador;

import aulaall.modelo.dao.LecturaDAO;
import aulaall.modelo.dao.MaterialDAO;
import aulaall.modelo.dao.UsuarioDAO;
import aulaall.modelo.entidades.Lectura;
import aulaall.modelo.entidades.Material;
import aulaall.modelo.entidades.Usuario;
import aulaall.util.SesionActual;
import aulaall.util.Validador;

import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Lógica del modo lectura sin distracciones (RF-05): abrir el material, retomar
 * la lectura donde quedó (RF-09), ajustar el tamaño de letra (RF-06), cambiar el
 * tema de color (RF-07) y guardar el progreso sin perderlo (RNF-05).
 */
public class LecturaControlador {

    /** Caso de fallo de RF-05: el material no existe o está dañado. */
    public static final String MSG_NO_SE_PUDO_ABRIR = "No se pudo abrir este material";
    /** Caso de fallo de RF-09: el punto guardado ya no existe. */
    public static final String MSG_MATERIAL_CAMBIO =
            "El docente modificó este material desde tu última lectura, así que se abrirá desde el inicio.";
    /** Caso de fallo de RF-06: se intenta agrandar más del máximo. */
    public static final String MSG_TAMANIO_MAXIMO =
            "La letra ya está en el tamaño máximo (" + Usuario.TAMANIO_LETRA_MAXIMO + " px). No se puede agrandar más.";
    /** Se intenta achicar por debajo del mínimo legible (RNF-03). */
    public static final String MSG_TAMANIO_MINIMO =
            "La letra ya está en el tamaño mínimo (" + Usuario.TAMANIO_LETRA_MINIMO + " px).";
    /** Caso de fallo de RF-07. */
    public static final String MSG_ERROR_TEMA =
            "No se pudo aplicar el tema de color. Se restauró el tema anterior.";
    /** Caso de fallo de RNF-05. */
    public static final String MSG_ERROR_PROGRESO = "No se pudo guardar el progreso de lectura";
    /** Píxeles que cambia la letra con cada clic en A+ o A−. */
    public static final int PASO_TAMANIO = 2;
    /** Tiempo máximo de apertura de un material (RNF-01). */
    public static final long TIEMPO_MAXIMO_APERTURA_MS = 4000;

    /**
     * Temas de color del modo lectura (RF-07). Todos cumplen un contraste mínimo de 4.5:1
     * entre texto y fondo (WCAG 2.1 AA, RNF-03).
     */
    public enum Tema {
        AZUL("azul", "Azul", "#EAF1FB", "#1F2937", "#1D4E89", "#1D4E89"),
        CLARO("claro", "Claro", "#FFFFFF", "#1F2937", "#1D4E89", "#1D4E89"),
        SEPIA("sepia", "Sepia", "#F6EEDC", "#3B2F1E", "#6B3F10", "#6B3F10"),
        OSCURO("oscuro", "Oscuro", "#1F2937", "#F3F4F6", "#FFC83D", "#FFC83D");

        private final String codigo;
        private final String etiqueta;
        private final String fondo;
        private final String texto;
        private final String titulo;
        private final String acento;

        Tema(String codigo, String etiqueta, String fondo, String texto, String titulo, String acento) {
            this.codigo = codigo;
            this.etiqueta = etiqueta;
            this.fondo = fondo;
            this.texto = texto;
            this.titulo = titulo;
            this.acento = acento;
        }

        /**
         * @param codigo código guardado en la base de datos
         * @return el tema correspondiente, o {@link #AZUL} si no se reconoce
         */
        public static Tema desdeCodigo(String codigo) {
            for (Tema t : values()) {
                if (t.codigo.equalsIgnoreCase(codigo)) {
                    return t;
                }
            }
            return AZUL;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        public String getFondo() {
            return fondo;
        }

        public String getTexto() {
            return texto;
        }

        public String getTitulo() {
            return titulo;
        }

        public String getAcento() {
            return acento;
        }

        @Override
        public String toString() {
            return "Tema: " + etiqueta;
        }
    }

    /**
     * Resultado de abrir un material.
     *
     * @param material        material con su contenido, o {@code null} si no se pudo abrir
     * @param posicionInicial carácter desde donde se debe mostrar
     * @param aviso           mensaje para el estudiante, o {@code null} si no hay nada que avisar
     */
    public record Apertura(Material material, int posicionInicial, String aviso) {
        /** @return {@code true} si el material se puede mostrar. */
        public boolean exitosa() {
            return material != null;
        }
    }

    /**
     * Resultado de cambiar el tamaño de letra.
     *
     * @param tamanio nuevo tamaño (igual al anterior si no se pudo cambiar)
     * @param aviso   mensaje si se llegó a un límite, o {@code null}
     */
    public record AjusteTamanio(int tamanio, String aviso) {
    }

    private final MaterialDAO materialDAO;
    private final LecturaDAO lecturaDAO;
    private final UsuarioDAO usuarioDAO;

    public LecturaControlador() {
        this(new MaterialDAO(), new LecturaDAO(), new UsuarioDAO());
    }

    public LecturaControlador(MaterialDAO materialDAO, LecturaDAO lecturaDAO, UsuarioDAO usuarioDAO) {
        this.materialDAO = materialDAO;
        this.lecturaDAO = lecturaDAO;
        this.usuarioDAO = usuarioDAO;
    }

    /**
     * Abre un material para el estudiante: trae su contenido, calcula dónde retomar la lectura
     * y lo registra en el historial.
     *
     * @param idMaterial material a abrir
     * @return resultado de la apertura (con aviso si hubo algún problema)
     */
    public Apertura abrir(int idMaterial) {
        Material material;
        try {
            material = materialDAO.buscarPorId(idMaterial);
        } catch (SQLException e) {
            return new Apertura(null, 0, MSG_NO_SE_PUDO_ABRIR);
        }
        if (material == null || material.getContenido() == null || material.getContenido().isBlank()) {
            return new Apertura(null, 0, MSG_NO_SE_PUDO_ABRIR);
        }

        int idUsuario = SesionActual.getUsuario().getIdUsuario();
        int posicion = 0;
        String aviso = null;
        try {
            Lectura previa = lecturaDAO.obtener(idUsuario, idMaterial);
            if (previa != null) {
                posicion = calcularPosicionInicial(previa.getPosicion(), material.getContenido().length(),
                        previa.getFechaUltimaLectura(), material.getFechaPublicacion());
                if (posicion < 0) {
                    posicion = 0;
                    aviso = MSG_MATERIAL_CAMBIO;
                }
            }
            lecturaDAO.registrarApertura(idUsuario, idMaterial);
        } catch (SQLException e) {
            aviso = MSG_ERROR_PROGRESO;
        }
        return new Apertura(material, posicion, aviso);
    }

    /**
     * Decide desde qué carácter retomar la lectura (RF-09).
     *
     * @param posicionGuardada   posición guardada la última vez
     * @param longitudContenido  longitud actual del texto
     * @param fechaUltimaLectura última vez que el estudiante lo leyó
     * @param fechaPublicacion   fecha de la última versión del material
     * @return la posición desde donde retomar, o {@code -1} si el punto guardado ya no existe
     * (el material cambió) y se debe abrir desde el inicio avisando al estudiante
     */
    public static int calcularPosicionInicial(int posicionGuardada, int longitudContenido,
                                              LocalDateTime fechaUltimaLectura, LocalDateTime fechaPublicacion) {
        if (posicionGuardada <= 0) {
            return 0;
        }
        if (posicionGuardada > longitudContenido) {
            return -1;
        }
        if (fechaUltimaLectura != null && fechaPublicacion != null && fechaPublicacion.isAfter(fechaUltimaLectura)) {
            return -1;
        }
        return posicionGuardada;
    }

    /**
     * Guarda el punto donde va la lectura (RF-09, RNF-05).
     *
     * @param idMaterial material
     * @param posicion   carácter actual
     * @throws SQLException si no se pudo guardar
     */
    public void guardarProgreso(int idMaterial, int posicion) throws SQLException {
        lecturaDAO.guardarProgreso(SesionActual.getUsuario().getIdUsuario(), idMaterial, posicion);
    }

    /**
     * Convierte la posición del scroll (0 a 1) en el carácter del texto.
     *
     * @param fraccion  posición vertical del scroll entre 0 y 1
     * @param longitud  longitud del texto
     * @return carácter aproximado donde va la lectura
     */
    public static int fraccionAPosicion(double fraccion, int longitud) {
        double f = Math.max(0, Math.min(1, Double.isNaN(fraccion) ? 0 : fraccion));
        return (int) Math.round(f * longitud);
    }

    /**
     * Convierte un carácter del texto en la posición del scroll (0 a 1).
     *
     * @param posicion carácter
     * @param longitud longitud del texto
     * @return fracción entre 0 y 1
     */
    public static double posicionAFraccion(int posicion, int longitud) {
        if (longitud <= 0) {
            return 0;
        }
        return Math.max(0, Math.min(1, posicion / (double) longitud));
    }

    /**
     * Calcula el nuevo tamaño de letra al pulsar A+ o A− (RF-06).
     *
     * @param actual tamaño actual
     * @param cambio píxeles a sumar (positivo) o restar (negativo)
     * @return nuevo tamaño y aviso si se alcanzó un límite
     */
    public static AjusteTamanio ajustarTamanio(int actual, int cambio) {
        int nuevo = actual + cambio;
        if (nuevo > Usuario.TAMANIO_LETRA_MAXIMO) {
            return actual >= Usuario.TAMANIO_LETRA_MAXIMO
                    ? new AjusteTamanio(actual, MSG_TAMANIO_MAXIMO)
                    : new AjusteTamanio(Usuario.TAMANIO_LETRA_MAXIMO, null);
        }
        if (nuevo < Usuario.TAMANIO_LETRA_MINIMO) {
            return actual <= Usuario.TAMANIO_LETRA_MINIMO
                    ? new AjusteTamanio(actual, MSG_TAMANIO_MINIMO)
                    : new AjusteTamanio(Usuario.TAMANIO_LETRA_MINIMO, null);
        }
        return new AjusteTamanio(nuevo, null);
    }

    /**
     * Nombre amigable de un tamaño de letra, para mostrarlo junto a los botones A− y A+.
     *
     * @param tamanio tamaño en píxeles
     * @return "Normal", "Grande", "Muy grande" o "Máximo"
     */
    public static String describirTamanio(int tamanio) {
        if (tamanio >= Usuario.TAMANIO_LETRA_MAXIMO) {
            return "Máximo";
        }
        if (tamanio >= 28) {
            return "Muy grande";
        }
        if (tamanio >= 22) {
            return "Grande";
        }
        return "Normal";
    }

    /**
     * Guarda el tamaño de letra y el tema para que se mantengan en todos los materiales (RF-06, RF-07).
     *
     * @param tamanio tamaño de letra
     * @param tema    tema de color
     * @throws SQLException si no se pudo guardar
     */
    public void guardarPreferencias(int tamanio, Tema tema) throws SQLException {
        if (!Validador.esTamanioLetraValido(tamanio)) {
            throw new IllegalArgumentException("Tamaño de letra fuera de rango: " + tamanio);
        }
        Usuario u = SesionActual.getUsuario();
        usuarioDAO.actualizarPreferencias(u.getIdUsuario(), tamanio, tema.getCodigo());
        u.setTamanioLetra(tamanio);
        u.setTemaColor(tema.getCodigo());
    }

    /** @return tamaño de letra guardado del estudiante (mínimo 16 por RNF-03). */
    public int tamanioActual() {
        int t = SesionActual.getUsuario().getTamanioLetra();
        return Validador.esTamanioLetraValido(t) ? t : Usuario.TAMANIO_LETRA_POR_DEFECTO;
    }

    /** @return tema de color guardado del estudiante. */
    public Tema temaActual() {
        return Tema.desdeCodigo(SesionActual.getUsuario().getTemaColor());
    }
}
