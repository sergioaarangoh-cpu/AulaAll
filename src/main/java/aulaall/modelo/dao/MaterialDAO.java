package aulaall.modelo.dao;

import aulaall.modelo.entidades.Area;
import aulaall.modelo.entidades.Material;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas, inserción, actualización y borrado de material de estudio.
 *
 * @author Sergio Arango y Juan Echeverri
 * @version 1.0
 */
public class MaterialDAO {

    private static final String SELECT_RESUMEN =
            "SELECT m.id_material, m.titulo, m.tiempo_lectura_min, m.fecha_publicacion, "
                    + "m.id_area, a.nombre AS nombre_area, m.id_docente, u.nombre AS nombre_docente "
                    + "FROM material m "
                    + "JOIN area a ON a.id_area = m.id_area "
                    + "JOIN usuario u ON u.id_usuario = m.id_docente ";

    /**
     * Lista todo el material disponible, del más reciente al más antiguo (RF-03).
     *
     * @return lista del catálogo
     * @throws SQLException si falla la consulta
     */
    public List<Material> listarTodos() throws SQLException {
        return buscar(null, null);
    }

    /**
     * Lista el material de un área (RF-02).
     *
     * @param idArea área a filtrar
     * @return materiales de esa área
     * @throws SQLException si falla la consulta
     */
    public List<Material> listarPorArea(int idArea) throws SQLException {
        return buscar(null, idArea);
    }

    /**
     * Busca material por título o palabra clave del contenido, opcionalmente dentro de un área (RF-02, RF-04).
     *
     * @param texto texto a buscar
     * @param idArea área a filtrar
     * @return materiales que cumplen los filtros, primero los que coinciden en el título
     * @throws SQLException si falla la consulta
     */
    public List<Material> buscar(String texto, Integer idArea) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_RESUMEN).append("WHERE 1 = 1 ");
        boolean hayTexto = texto != null && !texto.isBlank();
        if (hayTexto) {
            sql.append("AND (m.titulo LIKE ? OR m.contenido LIKE ?) ");
        }
        if (idArea != null) {
            sql.append("AND m.id_area = ? ");
        }
        if (hayTexto) {
            sql.append("ORDER BY (m.titulo LIKE ?) DESC, m.fecha_publicacion DESC, m.id_material DESC");
        } else {
            sql.append("ORDER BY m.fecha_publicacion DESC, m.id_material DESC");
        }

        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int i = 1;
            String patron = hayTexto ? "%" + escaparLike(texto.trim()) + "%" : null;
            if (hayTexto) {
                ps.setString(i++, patron);
                ps.setString(i++, patron);
            }
            if (idArea != null) {
                ps.setInt(i++, idArea);
            }
            if (hayTexto) {
                ps.setString(i, patron);
            }
            return listar(ps);
        }
    }

    /**
     * Cuenta cuántos materiales hay en total (para saber si el catálogo está vacío).
     *
     * @return número de materiales
     * @throws SQLException si falla la consulta
     */
    public int contarTodos() throws SQLException {
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM material");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Lista el material subido por un docente.
     *
     * @param idDocente id del docente autor
     * @return sus materiales
     * @throws SQLException si falla la consulta
     */
    public List<Material> listarPorDocente(int idDocente) throws SQLException {
        String sql = SELECT_RESUMEN + "WHERE m.id_docente = ? ORDER BY m.fecha_publicacion DESC, m.id_material DESC";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idDocente);
            return listar(ps);
        }
    }

    /**
     * Trae un material completo, incluido su contenido, para el modo lectura (RF-05).
     *
     * @param idMaterial id del material
     * @return el material o null si ya no existe
     * @throws SQLException si falla la consulta
     */
    public Material buscarPorId(int idMaterial) throws SQLException {
        String sql = "SELECT m.id_material, m.titulo, m.contenido, m.tiempo_lectura_min, m.fecha_publicacion, "
                + "m.id_area, a.nombre AS nombre_area, m.id_docente, u.nombre AS nombre_docente "
                + "FROM material m JOIN area a ON a.id_area = m.id_area "
                + "JOIN usuario u ON u.id_usuario = m.id_docente WHERE m.id_material = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMaterial);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Material m = mapearResumen(rs);
                m.setContenido(rs.getString("contenido"));
                return m;
            }
        }
    }

    /**
     * Publica un material nuevo (RF-11, RF-12).
     *
     * @param material material con título, contenido, tiempo, área e id del docente
     * @return id generado
     * @throws SQLException si falla la inserción
     */
    public int insertar(Material material) throws SQLException {
        String sql = "INSERT INTO material (titulo, contenido, tiempo_lectura_min, id_area, id_docente) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, material.getTitulo());
            ps.setString(2, material.getContenido());
            ps.setInt(3, material.getTiempoLecturaMin());
            ps.setInt(4, material.getArea().getIdArea());
            ps.setInt(5, material.getIdDocente());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    material.setIdMaterial(id);
                    return id;
                }
            }
            throw new SQLException("No se obtuvo el id del material.");
        }
    }

    /**
     * Actualiza un material.
     *
     * @param material datos nuevos (id, título, área, tiempo y opcionalmente contenido)
     * @param idDocente docente que intenta editar
     * @return true si se actualizó
     * @throws SQLException si falla la actualización
     */
    public boolean actualizar(Material material, int idDocente) throws SQLException {
        boolean conContenido = material.getContenido() != null;
        String sql = "UPDATE material SET titulo = ?, id_area = ?, tiempo_lectura_min = ?"
                + (conContenido ? ", contenido = ?, fecha_publicacion = NOW()" : "")
                + " WHERE id_material = ? AND id_docente = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, material.getTitulo());
            ps.setInt(i++, material.getArea().getIdArea());
            ps.setInt(i++, material.getTiempoLecturaMin());
            if (conContenido) {
                ps.setString(i++, material.getContenido());
            }
            ps.setInt(i++, material.getIdMaterial());
            ps.setInt(i, idDocente);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Elimina un material.
     *
     * @param idMaterial id del material
     * @param idDocente docente que intenta borrar
     * @return true si se eliminó
     * @throws SQLException si falla el borrado
     */
    public boolean eliminar(int idMaterial, int idDocente) throws SQLException {
        String sql = "DELETE FROM material WHERE id_material = ? AND id_docente = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMaterial);
            ps.setInt(2, idDocente);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Material> listar(PreparedStatement ps) throws SQLException {
        List<Material> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearResumen(rs));
            }
        }
        return lista;
    }

    private Material mapearResumen(ResultSet rs) throws SQLException {
        Material m = new Material();
        m.setIdMaterial(rs.getInt("id_material"));
        m.setTitulo(rs.getString("titulo"));
        m.setTiempoLecturaMin(rs.getInt("tiempo_lectura_min"));
        Timestamp fecha = rs.getTimestamp("fecha_publicacion");
        if (fecha != null) {
            m.setFechaPublicacion(fecha.toLocalDateTime());
        }
        m.setArea(new Area(rs.getInt("id_area"), rs.getString("nombre_area")));
        m.setIdDocente(rs.getInt("id_docente"));
        m.setNombreDocente(rs.getString("nombre_docente"));
        return m;
    }

    /** Escapa los comodines de LIKE para que se busquen literalmente. */
    static String escaparLike(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
