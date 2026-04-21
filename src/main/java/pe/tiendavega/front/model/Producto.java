package pe.tiendavega.front.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Producto implements Serializable {

    private Long id;
    private String nombre;
    private String marca;
    private String imagen;
    private String colorPlaceholder;
    private BigDecimal precio;
    private BigDecimal precioAntes;
    private String unidad;
    private String categoria;
    private boolean oferta;
    private boolean destacado;
    private int stock;

    public Producto() {}

    public Producto(Long id, String nombre, String marca, String colorPlaceholder,
                    BigDecimal precio, BigDecimal precioAntes, String unidad,
                    String categoria, boolean oferta, boolean destacado) {
        this.id = id;
        this.nombre = nombre;
        this.marca = marca;
        this.colorPlaceholder = colorPlaceholder;
        this.precio = precio;
        this.precioAntes = precioAntes;
        this.unidad = unidad;
        this.categoria = categoria;
        this.oferta = oferta;
        this.destacado = destacado;
    }

    public boolean isAgotado() { return stock <= 0; }
    public boolean isStockBajo() { return stock > 0 && stock <= 5; }

    public int getDescuento() {
        if (precioAntes == null || precio == null || precioAntes.signum() == 0) return 0;
        BigDecimal diff = precioAntes.subtract(precio);
        if (diff.signum() <= 0) return 0;
        return diff.multiply(BigDecimal.valueOf(100))
                   .divide(precioAntes, 0, RoundingMode.HALF_UP)
                   .intValue();
    }

    public boolean isConDescuento() {
        return getDescuento() > 0;
    }

    public String getInicialMarca() {
        if (marca == null || marca.isEmpty()) return "V";
        return marca.substring(0, 1).toUpperCase();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public String getColorPlaceholder() { return colorPlaceholder; }
    public void setColorPlaceholder(String colorPlaceholder) { this.colorPlaceholder = colorPlaceholder; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public BigDecimal getPrecioAntes() { return precioAntes; }
    public void setPrecioAntes(BigDecimal precioAntes) { this.precioAntes = precioAntes; }
    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public boolean isOferta() { return oferta; }
    public void setOferta(boolean oferta) { this.oferta = oferta; }
    public boolean isDestacado() { return destacado; }
    public void setDestacado(boolean destacado) { this.destacado = destacado; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}