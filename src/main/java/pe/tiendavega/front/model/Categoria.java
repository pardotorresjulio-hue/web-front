package pe.tiendavega.front.model;

import java.io.Serializable;

public class Categoria implements Serializable {

    private Long id;
    private String nombre;
    private String slug;
    private String icono;
    private String color;

    public Categoria() {}

    public Categoria(Long id, String nombre, String slug, String icono, String color) {
        this.id = id;
        this.nombre = nombre;
        this.slug = slug;
        this.icono = icono;
        this.color = color;
    }

    public String getInicial() {
        if (nombre == null || nombre.isEmpty()) return "";
        return nombre.substring(0, 1).toUpperCase();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}