package pe.tiendavega.front.model;

import java.io.Serializable;

public class GrupoMenu implements Serializable {

    private Long id;
    private String nombre;
    private Long departamentoId;

    public GrupoMenu() {}

    public GrupoMenu(Long id, String nombre, Long departamentoId) {
        this.id = id;
        this.nombre = nombre;
        this.departamentoId = departamentoId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Long getDepartamentoId() { return departamentoId; }
    public void setDepartamentoId(Long departamentoId) { this.departamentoId = departamentoId; }
}
