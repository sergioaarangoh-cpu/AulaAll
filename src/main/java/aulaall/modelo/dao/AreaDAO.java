package aulaall.modelo.dao;

import aulaall.modelo.entidades.Area;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas de las áreas o categorías de material (RF-02, RF-12).
 *
 * @author Sergio Arango y Juan Echeverri
 * @version 1.0
 */
public class AreaDAO {

    /**
     * Lista todas las áreas ordenadas alfabéticamente.
     *
     * @return lista de áreas (vacía si no hay ninguna)
     * @throws SQLException si falla la consulta
     */
    public List<Area> listarTodas() throws SQLException {
        String sql = "SELECT id_area, nombre FROM area ORDER BY nombre";
        List<Area> areas = new ArrayList<>();
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                areas.add(new Area(rs.getInt("id_area"), rs.getString("nombre")));
            }
        }
        return areas;
    }

    /**
     * Busca un área por su id.
     *
     * @param idArea id del área
     * @return el área o null si no existe
     * @throws SQLException si falla la consulta
     */
    public Area buscarPorId(int idArea) throws SQLException {
        String sql = "SELECT id_area, nombre FROM area WHERE id_area = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idArea);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Area(rs.getInt("id_area"), rs.getString("nombre")) : null;
            }
        }
    }
}
