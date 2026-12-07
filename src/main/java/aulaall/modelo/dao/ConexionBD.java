package aulaall.modelo.dao;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Punto único de acceso a la base de datos MySQL de AulaAll.
 * <p>
 * Los datos de conexión se leen, en este orden (el último gana):
 * <ol>
 *     <li>{@code db.properties} dentro de los recursos del proyecto (valores por defecto).</li>
 *     <li>{@code aulaall-db.properties} en la carpeta desde donde se ejecuta la aplicación,
 *     útil para que cada integrante ponga su propia contraseña sin subirla al repositorio.</li>
 *     <li>Propiedades del sistema: {@code -Ddb.url=...}, {@code -Ddb.usuario=...}, {@code -Ddb.contrasenia=...}.</li>
 * </ol>
 * Cada llamada a {@link #getConexion()} entrega una conexión nueva que se debe cerrar
 * con try-with-resources.
 */
public final class ConexionBD {

    private static final String RECURSO = "/db.properties";
    private static final String ARCHIVO_LOCAL = "aulaall-db.properties";

    private static Properties configuracion;

    private ConexionBD() {
    }

    /**
     * Abre una conexión nueva con la base de datos.
     *
     * @return conexión lista para usar
     * @throws SQLException si la base de datos no está disponible o las credenciales son incorrectas
     */
    public static Connection getConexion() throws SQLException {
        Properties p = getConfiguracion();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.usuario"),
                p.getProperty("db.contrasenia"));
    }

    /**
     * Verifica que se pueda conectar con la base de datos.
     *
     * @return {@code true} si la conexión fue exitosa
     */
    public static boolean probarConexion() {
        try (Connection c = getConexion()) {
            return c.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }

    /** @return URL de conexión configurada (sin contraseña), para mensajes de error. */
    public static String getUrl() {
        return getConfiguracion().getProperty("db.url");
    }

    private static synchronized Properties getConfiguracion() {
        if (configuracion == null) {
            Properties p = new Properties();
            p.setProperty("db.url", "jdbc:mysql://localhost:3306/aulaall?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota&characterEncoding=UTF-8");
            p.setProperty("db.usuario", "root");
            p.setProperty("db.contrasenia", "");

            try (InputStream in = ConexionBD.class.getResourceAsStream(RECURSO)) {
                if (in != null) {
                    try (Reader r = new java.io.InputStreamReader(in, StandardCharsets.UTF_8)) {
                        p.load(r);
                    }
                }
            } catch (IOException e) {
                System.err.println("No se pudo leer " + RECURSO + ": " + e.getMessage());
            }

            Path local = Path.of(ARCHIVO_LOCAL);
            if (Files.isRegularFile(local)) {
                try (Reader r = Files.newBufferedReader(local, StandardCharsets.UTF_8)) {
                    p.load(r);
                } catch (IOException e) {
                    System.err.println("No se pudo leer " + ARCHIVO_LOCAL + ": " + e.getMessage());
                }
            }

            for (String clave : new String[]{"db.url", "db.usuario", "db.contrasenia"}) {
                String valor = System.getProperty(clave);
                if (valor != null) {
                    p.setProperty(clave, valor);
                }
            }
            configuracion = p;
        }
        return configuracion;
    }
}
