package aulaall.modelo.entidades;

import java.time.LocalDateTime;

/**
 * Material de estudio corto subido por un docente. Corresponde a la tabla {@code material}.
 * <p>
 * En las consultas del catálogo el {@code contenido} no se carga (para que la lista abra
 * rápido, RNF-01); sólo se trae completo al abrir el material en modo lectura.
 */
public class Material {

    private int idMaterial;
    private String titulo;
    private String contenido;
    private int tiempoLecturaMin;
    private LocalDateTime fechaPublicacion;
    private Area area;
    private int idDocente;
    private String nombreDocente;

    public Material() {
    }

    public Material(int idMaterial, String titulo, String contenido, int tiempoLecturaMin, Area area, int idDocente) {
        this.idMaterial = idMaterial;
        this.titulo = titulo;
        this.contenido = contenido;
        this.tiempoLecturaMin = tiempoLecturaMin;
        this.area = area;
        this.idDocente = idDocente;
    }

    /**
     * Indica si el material fue subido por el usuario dado (RF-13, RF-14).
     *
     * @param idUsuario id del usuario que intenta editar o eliminar
     * @return {@code true} si es su autor
     */
    public boolean perteneceA(int idUsuario) {
        return idDocente == idUsuario;
    }

    /** @return nombre del área o cadena vacía si no tiene. */
    public String getNombreArea() {
        return area == null ? "" : area.getNombre();
    }

    public int getIdMaterial() {
        return idMaterial;
    }

    public void setIdMaterial(int idMaterial) {
        this.idMaterial = idMaterial;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public int getTiempoLecturaMin() {
        return tiempoLecturaMin;
    }

    public void setTiempoLecturaMin(int tiempoLecturaMin) {
        this.tiempoLecturaMin = tiempoLecturaMin;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDateTime fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    public int getIdDocente() {
        return idDocente;
    }

    public void setIdDocente(int idDocente) {
        this.idDocente = idDocente;
    }

    public String getNombreDocente() {
        return nombreDocente;
    }

    public void setNombreDocente(String nombreDocente) {
        this.nombreDocente = nombreDocente;
    }

    @Override
    public String toString() {
        return titulo;
    }
}
