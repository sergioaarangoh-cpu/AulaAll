package aulaall.controlador;

import aulaall.modelo.dao.AreaDAO;
import aulaall.modelo.dao.FavoritoDAO;
import aulaall.modelo.dao.MaterialDAO;
import aulaall.modelo.entidades.Area;
import aulaall.modelo.entidades.Material;
import aulaall.util.SesionActual;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Lógica del catálogo del estudiante: listar material (RF-03), filtrar por área (RF-02)
 * y buscar por título o palabra clave (RF-04).
 */
public class CatalogoControlador {

    /** Caso de fallo de RF-03: no hay material cargado. */
    public static final String MSG_SIN_MATERIAL = "Aún no hay material disponible";
    /** Caso de fallo de RF-02: el área elegida no tiene material. */
    public static final String MSG_SIN_MATERIAL_AREA = "Aún no hay material disponible de esta área";
    /** Caso de fallo de RF-04: la búsqueda no tiene resultados. */
    public static final String MSG_SIN_RESULTADOS = "No se encontraron resultados";

    private final MaterialDAO materialDAO;
    private final AreaDAO areaDAO;
    private final FavoritoDAO favoritoDAO;

    public CatalogoControlador() {
        this(new MaterialDAO(), new AreaDAO(), new FavoritoDAO());
    }

    public CatalogoControlador(MaterialDAO materialDAO, AreaDAO areaDAO, FavoritoDAO favoritoDAO) {
        this.materialDAO = materialDAO;
        this.areaDAO = areaDAO;
        this.favoritoDAO = favoritoDAO;
    }

    /**
     * Resultado de consultar el catálogo.
     *
     * @param materiales   materiales a mostrar
     * @param mensajeVacio mensaje a mostrar si la lista está vacía, o {@code null} si hay resultados
     */
    public record ResultadoCatalogo(List<Material> materiales, String mensajeVacio) {
        /** @return {@code true} si no hay nada que mostrar. */
        public boolean estaVacio() {
            return materiales.isEmpty();
        }
    }

    /**
     * @return áreas disponibles para el filtro
     * @throws SQLException si falla la consulta
     */
    public List<Area> listarAreas() throws SQLException {
        return areaDAO.listarTodas();
    }

    /**
     * Consulta el catálogo aplicando la búsqueda y el filtro de área.
     *
     * @param texto texto de búsqueda (puede ser vacío o {@code null})
     * @param area  área elegida, o {@code null} para todas
     * @return materiales y, si no hay ninguno, el mensaje correspondiente
     * @throws SQLException si falla la consulta
     */
    public ResultadoCatalogo consultar(String texto, Area area) throws SQLException {
        String busqueda = texto == null ? "" : texto.trim();
        List<Material> materiales = materialDAO.buscar(busqueda, area == null ? null : area.getIdArea());
        if (!materiales.isEmpty()) {
            return new ResultadoCatalogo(materiales, null);
        }
        boolean hayFiltros = !busqueda.isEmpty() || area != null;
        int total = hayFiltros ? materialDAO.contarTodos() : 0;
        return new ResultadoCatalogo(materiales, mensajeSinResultados(!busqueda.isEmpty(), area != null, total));
    }

    /**
     * Decide qué mensaje mostrar cuando la consulta no devuelve material.
     *
     * @param hayTexto         si el estudiante escribió una búsqueda
     * @param hayArea          si el estudiante eligió un área
     * @param totalMateriales  cuántos materiales hay en todo el catálogo
     * @return mensaje para el estudiante
     */
    public static String mensajeSinResultados(boolean hayTexto, boolean hayArea, int totalMateriales) {
        if (totalMateriales == 0) {
            return MSG_SIN_MATERIAL;
        }
        if (hayTexto) {
            return MSG_SIN_RESULTADOS;
        }
        if (hayArea) {
            return MSG_SIN_MATERIAL_AREA;
        }
        return MSG_SIN_MATERIAL;
    }

    /**
     * @return ids de los materiales que el estudiante tiene en favoritos
     * @throws SQLException si falla la consulta
     */
    public Set<Integer> idsFavoritos() throws SQLException {
        if (!SesionActual.haySesion()) {
            return Collections.emptySet();
        }
        return favoritoDAO.idsFavoritos(SesionActual.getUsuario().getIdUsuario());
    }
}
