package aulaall.modelo.entidades;

import java.time.LocalDateTime;

/**
 * Material guardado por un estudiante en su sección de favoritos (RF-08).
 * Corresponde a la tabla {@code favorito}, cuya llave compuesta
 * (id_usuario, id_material) impide guardar dos veces el mismo material.
 */
public class Favorito {

    private int idUsuario;
    private Material material;
    private LocalDateTime fechaGuardado;

    public Favorito() {
    }

    public Favorito(int idUsuario, Material material, LocalDateTime fechaGuardado) {
        this.idUsuario = idUsuario;
        this.material = material;
        this.fechaGuardado = fechaGuardado;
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

    /** @return id del material guardado, o 0 si no tiene material asociado. */
    public int getIdMaterial() {
        return material == null ? 0 : material.getIdMaterial();
    }

    public LocalDateTime getFechaGuardado() {
        return fechaGuardado;
    }

    public void setFechaGuardado(LocalDateTime fechaGuardado) {
        this.fechaGuardado = fechaGuardado;
    }
}
