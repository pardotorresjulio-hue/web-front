package pe.tiendavega.front.client.dto;

import java.math.BigDecimal;

public class ProductoApi {

    private Integer id;
    private String descripcion;
    private String sku;
    private BigDecimal precioLista;
    private BigDecimal precioOnline;
    private Integer stock;
    private String imagenUrl;
    private String unidad;
    private String colorPlaceholder;
    private Boolean oferta;
    private Boolean destacado;
    private Integer categoriaID;
    private Integer marcaID;
    private String marcaNombre;

    public ProductoApi() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public BigDecimal getPrecioLista() { return precioLista; }
    public void setPrecioLista(BigDecimal precioLista) { this.precioLista = precioLista; }
    public BigDecimal getPrecioOnline() { return precioOnline; }
    public void setPrecioOnline(BigDecimal precioOnline) { this.precioOnline = precioOnline; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
    public String getColorPlaceholder() { return colorPlaceholder; }
    public void setColorPlaceholder(String colorPlaceholder) { this.colorPlaceholder = colorPlaceholder; }
    public Boolean getOferta() { return oferta; }
    public void setOferta(Boolean oferta) { this.oferta = oferta; }
    public Boolean getDestacado() { return destacado; }
    public void setDestacado(Boolean destacado) { this.destacado = destacado; }
    public Integer getCategoriaID() { return categoriaID; }
    public void setCategoriaID(Integer categoriaID) { this.categoriaID = categoriaID; }
    public Integer getMarcaID() { return marcaID; }
    public void setMarcaID(Integer marcaID) { this.marcaID = marcaID; }
    public String getMarcaNombre() { return marcaNombre; }
    public void setMarcaNombre(String marcaNombre) { this.marcaNombre = marcaNombre; }
}
