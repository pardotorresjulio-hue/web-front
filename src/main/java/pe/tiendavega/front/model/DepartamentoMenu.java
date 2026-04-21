package pe.tiendavega.front.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DepartamentoMenu implements Serializable {

    private Long id;
    private String nombre;
    private List<GrupoMenu> grupos = new ArrayList<>();

    public DepartamentoMenu() {}

    public DepartamentoMenu(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public String getInicial() {
        if (nombre == null || nombre.isEmpty()) return "";
        return nombre.substring(0, 1).toUpperCase();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public List<GrupoMenu> getGrupos() { return grupos; }
    public void setGrupos(List<GrupoMenu> grupos) { this.grupos = grupos; }
}
