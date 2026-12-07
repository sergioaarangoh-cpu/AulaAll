package aulaall.modelo.dao;

import aulaall.modelo.entidades.Area;
import aulaall.modelo.entidades.Favorito;
import aulaall.modelo.entidades.Material;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Guardado y consulta de favoritos del estudiante (RF-08).
 * Cada cambio se escribe de inmediato en la base de datos para no perderlo
 * si la aplicación se cierra de forma inesperada (RNF-05).
 */
public class FavoritoDAO {

    /**
     * Guarda un material en favoritos.
     *
     * @param idUsuario  estudiante
     * @param idMaterial material
     * @return {@code true} si se guardó; {@code false} si ya estaba en favoritos (no se duplica)
     * @throws SQLException si falla la inserción
     */
    public boolean agregar(int idUsuario, int idMaterial) throws SQLException {
        if (existe(idUsuario, idMaterial)) {
            return false;
        }
        String sql = "INSERT INTO favorito (id_usuario, id_material) VALUES (?, ?)";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idMaterial);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException duplicado) {
            // La llave compuesta impide el duplicado aunque se intente dos veces a la vez.
            return false;
        }
    }

    /**
     * Quita un material de favoritos.
     *
     * @param idUsuario  estudiante
     * @param idMaterial material
     * @return {@code true} si se quitó
     * @throws SQLException si falla el borrado
     */
    public boolean eliminar(int idUsuario, int idMaterial) throws SQLException {
        String sql = "DELETE FROM favorito WHERE id_usuario = ? AND id_material = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idMaterial);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Indica si un material ya está en los favoritos del estudiante.
     *
     * @param idUsuario  estudiante
     * @param idMaterial material
     * @return {@code true} si ya está guardado
     * @throws SQLException si falla la consulta
     */
    public boolean existe(int idUsuario, int idMaterial) throws SQLException {
        String sql = "SELECT 1 FROM favorito WHERE id_usuario = ? AND id_material = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idMaterial);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Ids de los materiales favoritos del estudiante (para pintar los corazones del catálogo).
     *
     * @param idUsuario estudiante
     * @return conjunto de ids de material
     * @throws SQLException si falla la consulta
     */
    public Set<Integer> idsFavoritos(int idUsuario) throws SQLException {
        String sql = "SELECT id_material FROM favorito WHERE id_usuario = ?";
        Set<Integer> ids = new HashSet<>();
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return ids;
    }

    /**
     * Lista los favoritos del estudiante, del más reciente al más antiguo.
     *
     * @param idUsuario estudiante
     * @return favoritos con su material (sin contenido)
     * @throws SQLException si falla la consulta
     */
    public List<Favorito> listarPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT f.fecha_guardado, m.id_material, m.titulo, m.tiempo_lectura_min, m.fecha_publicacion, "
                + "m.id_docente, a.id_area, a.nombre AS nombre_area "
                + "FROM favorito f JOIN material m ON m.id_material = f.id_material "
                + "JOIN area a ON a.id_area = m.id_area "
                + "WHERE f.id_usuario = ? ORDER BY f.fecha_guardado DESC";
        List<Favorito> lista = new ArrayList<>();
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Material m = new Material();
                    m.setIdMaterial(rs.getInt("id_material"));
                    m.setTitulo(rs.getString("titulo"));
                    m.setTiempoLecturaMin(rs.getInt("tiempo_lectura_min"));
                    Timestamp pub = rs.getTimestamp("fecha_publicacion");
                    if (pub != null) {
                        m.setFechaPublicacion(pub.toLocalDateTime());
                    }
                    m.setIdDocente(rs.getInt("id_docente"));
                    m.setArea(new Area(rs.getInt("id_area"), rs.getString("nombre_area")));
                    Timestamp guardado = rs.getTimestamp("fecha_guardado");
                    lista.add(new Favorito(idUsuario, m, guardado == null ? null : guardado.toLocalDateTime()));
                }
            }
        }
        return lista;
    }
}
