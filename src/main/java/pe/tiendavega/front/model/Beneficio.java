package pe.tiendavega.front.model;

import java.io.Serializable;

public class Beneficio implements Serializable {

    private String titulo;
    private String descripcion;
    private String icono;

    public Beneficio() {}

    public Beneficio(String titulo, String descripcion, String icono) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.icono = icono;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }
}