package pe.tiendavega.front.client.dto;

public class GrupoApi {

    private Integer id;
    private String nombre;
    private Integer departamentoId;

    public GrupoApi() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getDepartamentoId() { return departamentoId; }
    public void setDepartamentoId(Integer departamentoId) { this.departamentoId = departamentoId; }
}
