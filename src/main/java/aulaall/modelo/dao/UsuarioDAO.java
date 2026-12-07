package aulaall.modelo.dao;

import aulaall.modelo.entidades.Rol;
import aulaall.modelo.entidades.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

/**
 * Consultas y registro de usuarios (RF-01, RNF-02) y guardado de sus
 * preferencias de lectura (RF-06, RF-07).
 */
public class UsuarioDAO {

    private static final String SELECT_USUARIO =
            "SELECT u.id_usuario, u.nombre, u.email, u.contrasenia_hash, u.fecha_registro, "
                    + "u.tamanio_letra, u.tema_color, r.id_rol, r.nombre AS nombre_rol "
                    + "FROM usuario u JOIN rol r ON r.id_rol = u.id_rol ";

    /**
     * Busca un usuario por su correo institucional.
     *
     * @param email correo del usuario
     * @return el usuario con su hash y rol, o {@code null} si no existe
     * @throws SQLException si falla la consulta
     */
    public Usuario buscarPorEmail(String email) throws SQLException {
        String sql = SELECT_USUARIO + "WHERE u.email = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Devuelve el hash de la contraseña guardado para un correo.
     *
     * @param correo correo del usuario
     * @return hash BCrypt o {@code null} si el correo no está registrado
     * @throws SQLException si falla la consulta
     */
    public String obtenerHashPorCorreo(String correo) throws SQLException {
        Usuario u = buscarPorEmail(correo);
        return u == null ? null : u.getContraseniaHash();
    }

    /**
     * Indica si ya hay un usuario con ese correo.
     *
     * @param email correo a verificar
     * @return {@code true} si ya está registrado
     * @throws SQLException si falla la consulta
     */
    public boolean existeEmail(String email) throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE email = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Registra un usuario nuevo. La contraseña ya debe venir cifrada (hash), nunca en texto plano.
     *
     * @param nombre          nombre completo
     * @param email           correo institucional
     * @param contraseniaHash hash BCrypt de la contraseña
     * @param nombreRol       {@link Rol#ESTUDIANTE} o {@link Rol#DOCENTE}
     * @return id generado para el usuario
     * @throws SQLException si el correo ya existe o falla la inserción
     */
    public int registrar(String nombre, String email, String contraseniaHash, String nombreRol) throws SQLException {
        String sql = "INSERT INTO usuario (nombre, email, contrasenia_hash, id_rol) "
                + "VALUES (?, ?, ?, (SELECT id_rol FROM rol WHERE nombre = ?))";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre.trim());
            ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, contraseniaHash);
            ps.setString(4, nombreRol);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new SQLException("No se obtuvo el id del usuario registrado.");
        }
    }

    /**
     * Guarda el tamaño de letra y el tema de color elegidos por el estudiante,
     * para que se mantengan al reabrir cualquier material (RF-06, RF-07).
     *
     * @param idUsuario    usuario
     * @param tamanioLetra tamaño en píxeles
     * @param temaColor    código del tema (azul, claro, oscuro, sepia)
     * @throws SQLException si falla la actualización
     */
    public void actualizarPreferencias(int idUsuario, int tamanioLetra, String temaColor) throws SQLException {
        String sql = "UPDATE usuario SET tamanio_letra = ?, tema_color = ? WHERE id_usuario = ?";
        try (Connection c = ConexionBD.getConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tamanioLetra);
            ps.setString(2, temaColor);
            ps.setInt(3, idUsuario);
            ps.executeUpdate();
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setNombre(rs.getString("nombre"));
        u.setEmail(rs.getString("email"));
        u.setContraseniaHash(rs.getString("contrasenia_hash"));
        Timestamp registro = rs.getTimestamp("fecha_registro");
        if (registro != null) {
            u.setFechaRegistro(registro.toLocalDateTime());
        }
        u.setTamanioLetra(rs.getInt("tamanio_letra"));
        u.setTemaColor(rs.getString("tema_color"));
        u.setRol(new Rol(rs.getInt("id_rol"), rs.getString("nombre_rol")));
        return u;
    }
}
