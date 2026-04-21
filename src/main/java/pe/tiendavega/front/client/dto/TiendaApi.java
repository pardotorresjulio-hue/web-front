package pe.tiendavega.front.client.dto;

import java.math.BigDecimal;

public class TiendaApi {

    private Integer id;
    private String nombre;
    private String direccion;
    private String codUbigeo;
    private String ubigeoNombre;
    private String horario;
    private String telefono;
    private String imagenUrl;
    private BigDecimal lat;
    private BigDecimal lng;

    public TiendaApi() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getCodUbigeo() { return codUbigeo; }
    public void setCodUbigeo(String codUbigeo) { this.codUbigeo = codUbigeo; }
    public String getUbigeoNombre() { return ubigeoNombre; }
    public void setUbigeoNombre(String ubigeoNombre) { this.ubigeoNombre = ubigeoNombre; }
    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    public BigDecimal getLat() { return lat; }
    public void setLat(BigDecimal lat) { this.lat = lat; }
    public BigDecimal getLng() { return lng; }
    public void setLng(BigDecimal lng) { this.lng = lng; }
}
