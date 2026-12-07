package aulaall.modelo.entidades;

/**
 * Área o categoría a la que pertenece un material (por ejemplo "Negocios").
 * Se usa para filtrar el catálogo (RF-02) y es obligatoria al subir material (RF-12).
 * Corresponde a la tabla {@code area}.
 */
public class Area {

    private int idArea;
    private String nombre;

    public Area() {
    }

    public Area(int idArea, String nombre) {
        this.idArea = idArea;
        this.nombre = nombre;
    }

    public int getIdArea() {
        return idArea;
    }

    public void setIdArea(int idArea) {
        this.idArea = idArea;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** Dos áreas son iguales si tienen el mismo identificador. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Area)) return false;
        return idArea == ((Area) o).idArea;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idArea);
    }

    /** Se muestra el nombre en listas y combos de la interfaz. */
    @Override
    public String toString() {
        return nombre;
    }
}
