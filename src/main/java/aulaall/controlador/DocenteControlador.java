package aulaall.controlador;

import aulaall.modelo.dao.AreaDAO;
import aulaall.modelo.dao.MaterialDAO;
import aulaall.modelo.entidades.Area;
import aulaall.modelo.entidades.Material;
import aulaall.util.SesionActual;
import aulaall.util.Validador;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.List;

/**
 * Lógica de la gestión de material del docente: subir material con su área (RF-11, RF-12),
 * editarlo (RF-13) y eliminarlo (RF-14), siempre que sea de su autoría.
 */
public class DocenteControlador {

    /** Caso de fallo de RF-13. */
    public static final String MSG_SOLO_PROPIOS = "Sólo puedes modificar tus propios materiales";
    /** Caso de fallo de RF-12. */
    public static final String MSG_SELECCIONA_AREA = "Selecciona un área";
    /** Máximo de bytes que caben en una columna TEXT de MySQL. */
    public static final int MAXIMO_BYTES_TEXT = 65_535;

    private final MaterialDAO materialDAO;
    private final AreaDAO areaDAO;

    public DocenteControlador() {
        this(new MaterialDAO(), new AreaDAO());
    }

    public DocenteControlador(MaterialDAO materialDAO, AreaDAO areaDAO) {
        this.materialDAO = materialDAO;
        this.areaDAO = areaDAO;
    }

    /**
     * Errores del formulario de material, uno por campo ({@code null} si el campo está bien).
     *
     * @param titulo  error del título
     * @param area    error del área
     * @param archivo error del archivo
     */
    public record ErroresFormulario(String titulo, String area, String archivo) {
        /** @return {@code true} si algún campo tiene error. */
        public boolean hayErrores() {
            return titulo != null || area != null || archivo != null;
        }
    }

    /**
     * Archivo leído y listo para publicar.
     *
     * @param contenido      texto del archivo
     * @param tiempoEstimado minutos estimados de lectura
     */
    public record ArchivoLeido(String contenido, int tiempoEstimado) {
    }

    /**
     * @return materiales subidos por el docente con sesión iniciada
     * @throws SQLException si falla la consulta
     */
    public List<Material> listarMisMateriales() throws SQLException {
        return materialDAO.listarPorDocente(idDocente());
    }

    /**
     * @return todo el material del catálogo (de todos los docentes)
     * @throws SQLException si falla la consulta
     */
    public List<Material> listarTodos() throws SQLException {
        return materialDAO.listarTodos();
    }

    /**
     * @return áreas para el combo del formulario
     * @throws SQLException si falla la consulta
     */
    public List<Area> listarAreas() throws SQLException {
        return areaDAO.listarTodas();
    }

    /**
     * @param material material a revisar
     * @return {@code true} si el docente con sesión iniciada es su autor
     */
    public boolean puedeModificar(Material material) {
        return material != null && SesionActual.haySesion() && material.perteneceA(idDocente());
    }

    /**
     * Valida los campos del formulario (RF-11, RF-12).
     *
     * @param titulo     título escrito
     * @param area       área elegida
     * @param archivo    archivo elegido (puede ser {@code null} al editar)
     * @param esEdicion  {@code true} si se está editando: entonces el archivo es opcional
     * @return errores por campo
     */
    public ErroresFormulario validar(String titulo, Area area, File archivo, boolean esEdicion) {
        String errorTitulo = Validador.validarTitulo(titulo);
        String errorArea = area == null ? MSG_SELECCIONA_AREA : null;
        String errorArchivo = (esEdicion && archivo == null) ? null : Validador.validarArchivoMaterial(archivo);
        return new ErroresFormulario(errorTitulo, errorArea, errorArchivo);
    }

    /**
     * Lee el archivo de texto del material. Intenta UTF-8 y, si el archivo fue guardado
     * con la codificación clásica de Windows, usa windows-1252.
     *
     * @param archivo archivo ya validado
     * @return contenido y tiempo estimado de lectura
     * @throws IOException si no se puede leer, está vacío o no cabe en la base de datos
     */
    public ArchivoLeido leerArchivo(File archivo) throws IOException {
        String error = Validador.validarArchivoMaterial(archivo);
        if (error != null) {
            throw new IOException(error);
        }
        byte[] bytes = Files.readAllBytes(archivo.toPath());
        String contenido = decodificar(bytes);
        if (!contenido.isEmpty() && contenido.charAt(0) == '﻿') {
            contenido = contenido.substring(1);
        }
        contenido = contenido.replace("\r\n", "\n").strip();
        if (contenido.isEmpty()) {
            throw new IOException("El archivo está vacío.");
        }
        if (contenido.getBytes(StandardCharsets.UTF_8).length > MAXIMO_BYTES_TEXT) {
            throw new IOException("El archivo es demasiado grande. El tamaño máximo permitido es "
                    + (Validador.TAMANIO_MAXIMO_ARCHIVO_BYTES / 1024) + " KB.");
        }
        return new ArchivoLeido(contenido, Validador.estimarTiempoLectura(contenido));
    }

    /**
     * Publica un material nuevo en el catálogo (RF-11, RF-12).
     *
     * @param titulo    título
     * @param area      área obligatoria
     * @param contenido texto del material
     * @param tiempoMin minutos estimados de lectura (mayor a 0)
     * @return material publicado con su id
     * @throws SQLException si falla el guardado
     */
    public Material publicar(String titulo, Area area, String contenido, int tiempoMin) throws SQLException {
        if (area == null) {
            throw new IllegalArgumentException(MSG_SELECCIONA_AREA);
        }
        Material m = new Material(0, titulo.trim(), contenido, Math.max(1, tiempoMin), area, idDocente());
        materialDAO.insertar(m);
        return m;
    }

    /**
     * Actualiza un material propio (RF-13).
     *
     * @param original       material a editar
     * @param titulo         nuevo título
     * @param area           nueva área
     * @param contenidoNuevo nuevo contenido, o {@code null} para conservar el actual
     * @param tiempoMin      minutos estimados de lectura
     * @return {@code true} si se actualizó; {@code false} si no es del docente o ya no existe
     * @throws SQLException si falla la actualización
     */
    public boolean actualizar(Material original, String titulo, Area area, String contenidoNuevo, int tiempoMin)
            throws SQLException {
        if (!puedeModificar(original)) {
            return false;
        }
        Material cambios = new Material(original.getIdMaterial(), titulo.trim(), contenidoNuevo,
                Math.max(1, tiempoMin), area, original.getIdDocente());
        return materialDAO.actualizar(cambios, idDocente());
    }

    /**
     * Elimina un material propio del catálogo para todos (RF-14).
     *
     * @param material material a eliminar
     * @return {@code true} si se eliminó; {@code false} si no es del docente o ya no existe
     * @throws SQLException si falla el borrado
     */
    public boolean eliminar(Material material) throws SQLException {
        if (!puedeModificar(material)) {
            return false;
        }
        return materialDAO.eliminar(material.getIdMaterial(), idDocente());
    }

    /**
     * Elimina un material recién publicado cuando la carga se canceló (por ejemplo, al cerrar sesión).
     *
     * No depende de la sesión, porque puede ejecutarse justo después de cerrarla.
     *
     * @param publicado material devuelto por {@link #publicar}
     * @throws SQLException si falla el borrado
     */
    public void deshacerPublicacion(Material publicado) throws SQLException {
        materialDAO.eliminar(publicado.getIdMaterial(), publicado.getIdDocente());
    }

    private static String decodificar(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, Charset.forName("windows-1252"));
        }
    }

    private int idDocente() {
        if (!SesionActual.haySesion()) {
            throw new IllegalStateException("No hay una sesión iniciada.");
        }
        return SesionActual.getUsuario().getIdUsuario();
    }
}
