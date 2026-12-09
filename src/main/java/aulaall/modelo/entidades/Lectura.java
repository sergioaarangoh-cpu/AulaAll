package aulaall.modelo.entidades;

import java.time.LocalDateTime;

/**
 * Progreso de lectura de un estudiante sobre un material.
 *
 * @author Sergio Arango y Juan Echeverri
 * @version 1.7
 */
public class Lectura {

    private int idUsuario;
    private Material material;
    private int posicion;
    private LocalDateTime fechaUltimaLectura;

    public Lectura() {
    }

    public Lectura(int idUsuario, Material material, int posicion, LocalDateTime fechaUltimaLectura) {
        this.idUsuario = idUsuario;
        this.material = material;
        this.posicion = posicion;
        this.fechaUltimaLectura = fechaUltimaLectura;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    /**
     * @return id del material leído, o 0 si no tiene material asociado
     */
    public int getIdMaterial() {
        return material == null ? 0 : material.getIdMaterial();
    }

    public int getPosicion() {
        return posicion;
    }

    public void setPosicion(int posicion) {
        this.posicion = posicion;
    }

    public LocalDateTime getFechaUltimaLectura() {
        return fechaUltimaLectura;
    }

    public void setFechaUltimaLectura(LocalDateTime fechaUltimaLectura) {
        this.fechaUltimaLectura = fechaUltimaLectura;
    }
}
