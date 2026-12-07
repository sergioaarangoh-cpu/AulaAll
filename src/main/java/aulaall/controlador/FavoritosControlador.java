package aulaall.controlador;

import aulaall.modelo.dao.FavoritoDAO;
import aulaall.modelo.dao.LecturaDAO;
import aulaall.modelo.entidades.Favorito;
import aulaall.modelo.entidades.Lectura;
import aulaall.util.SesionActual;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Lógica de favoritos (RF-08) y del historial de lectura (RF-10) del estudiante.
 */
public class FavoritosControlador {

    /** Caso de fallo de RF-08: el material ya estaba guardado. */
    public static final String MSG_YA_EN_FAVORITOS = "Este material ya estaba guardado en tus favoritos. No se duplicó.";
    /** Lista de favoritos vacía. */
    public static final String MSG_SIN_FAVORITOS = "Aún no tienes materiales en favoritos";
    /** Caso de fallo de RF-10: el estudiante no ha leído nada. */
    public static final String MSG_SIN_HISTORIAL = "Aún no has leído nada";

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d 'de' MMMM", new Locale("es", "CO"));
    private static final DateTimeFormatter FECHA_CON_ANIO = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "CO"));

    private final FavoritoDAO favoritoDAO;
    private final LecturaDAO lecturaDAO;

    public FavoritosControlador() {
        this(new FavoritoDAO(), new LecturaDAO());
    }

    public FavoritosControlador(FavoritoDAO favoritoDAO, LecturaDAO lecturaDAO) {
        this.favoritoDAO = favoritoDAO;
        this.lecturaDAO = lecturaDAO;
    }

    /**
     * Guarda un material en favoritos.
     *
     * @param idMaterial material a guardar
     * @return {@code true} si se guardó; {@code false} si ya estaba (no se duplica)
     * @throws SQLException si falla el guardado
     */
    public boolean guardar(int idMaterial) throws SQLException {
        return favoritoDAO.agregar(idUsuario(), idMaterial);
    }

    /**
     * Quita un material de favoritos.
     *
     * @param idMaterial material a quitar
     * @return {@code true} si se quitó
     * @throws SQLException si falla el borrado
     */
    public boolean quitar(int idMaterial) throws SQLException {
        return favoritoDAO.eliminar(idUsuario(), idMaterial);
    }

    /**
     * @param idMaterial material
     * @return {@code true} si está en favoritos del estudiante
     * @throws SQLException si falla la consulta
     */
    public boolean esFavorito(int idMaterial) throws SQLException {
        return favoritoDAO.existe(idUsuario(), idMaterial);
    }

    /**
     * @return favoritos del estudiante, del más reciente al más antiguo
     * @throws SQLException si falla la consulta
     */
    public List<Favorito> listarFavoritos() throws SQLException {
        return favoritoDAO.listarPorUsuario(idUsuario());
    }

    /**
     * @return historial de lectura, del más reciente al más antiguo (RF-10)
     * @throws SQLException si falla la consulta
     */
    public List<Lectura> listarHistorial() throws SQLException {
        return lecturaDAO.historial(idUsuario());
    }

    /**
     * Texto amigable de la última lectura: "Leído hoy · 10:30", "Leído ayer · 16:15"
     * o "Leído el 23 de octubre · 09:00".
     *
     * @param fecha fecha de la última lectura
     * @param hoy   fecha actual
     * @return descripción para la tarjeta del historial
     */
    public static String describirFechaLectura(LocalDateTime fecha, LocalDate hoy) {
        if (fecha == null) {
            return "";
        }
        LocalDate dia = fecha.toLocalDate();
        String hora = fecha.format(HORA);
        if (dia.equals(hoy)) {
            return "Leído hoy · " + hora;
        }
        if (dia.equals(hoy.minusDays(1))) {
            return "Leído ayer · " + hora;
        }
        DateTimeFormatter formato = dia.getYear() == hoy.getYear() ? FECHA : FECHA_CON_ANIO;
        return "Leído el " + fecha.format(formato) + " · " + hora;
    }

    private int idUsuario() {
        if (!SesionActual.haySesion()) {
            throw new IllegalStateException("No hay una sesión iniciada.");
        }
        return SesionActual.getUsuario().getIdUsuario();
    }
}
