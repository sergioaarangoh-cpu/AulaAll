package aulaall.modelo.entidades;

import java.util.Objects;

/**
 * Rol de un usuario dentro de AulaAll. Sólo existen dos: estudiante y docente.
 * Corresponde a la tabla {@code rol}.
 */
public class Rol {

    /** Nombre del rol de estudiante, tal como está en la base de datos. */
    public static final String ESTUDIANTE = "estudiante";
    /** Nombre del rol de docente, tal como está en la base de datos. */
    public static final String DOCENTE = "docente";

    private int idRol;
    private String nombre;

    public Rol() {
    }

    public Rol(int idRol, String nombre) {
        this.idRol = idRol;
        this.nombre = nombre;
    }

    /** @return {@code true} si el rol es docente. */
    public boolean esDocente() {
        return DOCENTE.equalsIgnoreCase(nombre);
    }

    /** @return {@code true} si el rol es estudiante. */
    public boolean esEstudiante() {
        return ESTUDIANTE.equalsIgnoreCase(nombre);
    }

    public int getIdRol() {
        return idRol;
    }

    public void setIdRol(int idRol) {
        this.idRol = idRol;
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
        if (!(o instanceof Rol)) return false;
        Rol rol = (Rol) o;
        return idRol == rol.idRol && Objects.equals(nombre, rol.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRol, nombre);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
