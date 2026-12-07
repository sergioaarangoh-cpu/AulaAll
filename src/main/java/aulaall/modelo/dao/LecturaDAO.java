package aulaall.modelo.dao;

import aulaall.modelo.entidades.Area;
import aulaall.modelo.entidades.Lectura;
import aulaall.modelo.entidades.Material;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Guardado del progreso de lectura (RF-09) y consulta del historial (RF-10).
 * El progreso se escribe directamente en la base de datos cada vez que cambia,
 * así no se pierde si la aplicación se cierra de forma inesperada (RNF-05).
 */
public class LecturaDAO {

    /**
     * Registra que el estudiante abrió el material: crea la fila si no existe
     * y actualiza la fecha de última lectura (para el historial), sin tocar la posición.
     *
     * @param idUsuario  estudiante
     * @param idMaterial material
     * @throws SQLException si falla la escritura
     */
    public void registrarApertura(int idUsuario, int idMaterial) throws SQLException {
        String sql = "INSERT INTO lectura (id_usuario, id_material, posicion, fecha_ultima_lectura) "
                + "VALUES (?, ?, 0, NOW()) "
                + "ON DUPLICATE KEY UPDATE fecha_ultima_lectura = NOW()";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idMaterial);
            ps.executeUpdate();
        }
    }

    /**
     * Guarda el punto donde quedó la lectura.
     *
     * @param idUsuario  estudiante
     * @param idMaterial material
     * @param posicion   carácter del texto donde quedó (mayor o igual a 0)
     * @throws SQLException si falla la escritura (por ejemplo, disco lleno)
     */
    public void guardarProgreso(int idUsuario, int idMaterial, int posicion) throws SQLException {
        String sql = "INSERT INTO lectura (id_usuario, id_material, posicion, fecha_ultima_lectura) "
                + "VALUES (?, ?, ?, NOW()) "
                + "ON DUPLICATE KEY UPDATE posicion = VALUES(posicion), fecha_ultima_lectura = NOW()";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idMaterial);
            ps.setInt(3, Math.max(0, posicion));
            ps.executeUpdate();
        }
    }

    /**
     * Devuelve el progreso guardado de un material.
     *
     * @param idUsuario  estudiante
     * @param idMaterial material
     * @return la lectura (sin datos del material) o {@code null} si nunca lo ha abierto
     * @throws SQLException si falla la consulta
     */
    public Lectura obtener(int idUsuario, int idMaterial) throws SQLException {
        String sql = "SELECT posicion, fecha_ultima_lectura FROM lectura WHERE id_usuario = ? AND id_material = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idMaterial);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Material m = new Material();
                m.setIdMaterial(idMaterial);
                Timestamp fecha = rs.getTimestamp("fecha_ultima_lectura");
                return new Lectura(idUsuario, m, rs.getInt("posicion"),
                        fecha == null ? null : fecha.toLocalDateTime());
            }
        }
    }

    /**
     * Historial de materiales leídos, del más reciente al más antiguo (RF-10).
     *
     * @param idUsuario estudiante
     * @return lecturas con los datos del material (sin contenido)
     * @throws SQLException si falla la consulta
     */
    public List<Lectura> historial(int idUsuario) throws SQLException {
        String sql = "SELECT l.posicion, l.fecha_ultima_lectura, m.id_material, m.titulo, m.tiempo_lectura_min, "
                + "m.id_docente, a.id_area, a.nombre AS nombre_area "
                + "FROM lectura l JOIN material m ON m.id_material = l.id_material "
                + "JOIN area a ON a.id_area = m.id_area "
                + "WHERE l.id_usuario = ? ORDER BY l.fecha_ultima_lectura DESC";
        List<Lectura> lista = new ArrayList<>();
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Material m = new Material();
                    m.setIdMaterial(rs.getInt("id_material"));
                    m.setTitulo(rs.getString("titulo"));
                    m.setTiempoLecturaMin(rs.getInt("tiempo_lectura_min"));
                    m.setIdDocente(rs.getInt("id_docente"));
                    m.setArea(new Area(rs.getInt("id_area"), rs.getString("nombre_area")));
                    Timestamp fecha = rs.getTimestamp("fecha_ultima_lectura");
                    Lectura l = new Lectura(idUsuario, m, rs.getInt("posicion"),
                            fecha == null ? null : fecha.toLocalDateTime());
                    lista.add(l);
                }
            }
        }
        return lista;
    }
}
