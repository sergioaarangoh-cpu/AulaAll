package aulaall.modelo.entidades;

/**
 * Área o categoría a la que pertenece un material (por ejemplo "Negocios").
 *
 * @author Sergio Arango y Juan Echeverri
 * @version 1.5
 */
public class Area{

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

    @Override
    public String toString() {
        return nombre;
    }
}
