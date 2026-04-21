package pe.tiendavega.front.client.dto;

public class CategoriaApi {

    private Integer id;
    private String nombre;
    private Integer grupoId;

    public CategoriaApi() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getGrupoId() { return grupoId; }
    public void setGrupoId(Integer grupoId) { this.grupoId = grupoId; }
}
