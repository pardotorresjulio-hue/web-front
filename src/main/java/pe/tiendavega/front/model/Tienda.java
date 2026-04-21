package pe.tiendavega.front.model;

import java.io.Serializable;

public class Tienda implements Serializable {

    private Long id;
    private String nombre;
    private String direccion;
    private String distrito;
    private String horario;
    private String imagenUrl;

    public Tienda() {}

    public Tienda(Long id, String nombre, String direccion, String distrito, String horario) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.distrito = distrito;
        this.horario = horario;
    }

    public Tienda(Long id, String nombre, String direccion, String distrito, String horario, String imagenUrl) {
        this(id, nombre, direccion, distrito, horario);
        this.imagenUrl = imagenUrl;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getDistrito() { return distrito; }
    public void setDistrito(String distrito) { this.distrito = distrito; }
    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
}
