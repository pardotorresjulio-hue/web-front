package pe.tiendavega.front.client.dto;

import java.math.BigDecimal;
import java.util.List;

public class PedidoApi {

    private Integer id;
    private Integer clienteId;
    private String guestNombre;
    private String guestTelefono;
    private String guestDni;
    private Integer tiendaId;
    private String codigo;
    private String estado;
    private BigDecimal total;
    private String observaciones;
    private String createdAt;
    private List<PedidoItemApi> items;

    public PedidoApi() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }
    public String getGuestNombre() { return guestNombre; }
    public void setGuestNombre(String guestNombre) { this.guestNombre = guestNombre; }
    public String getGuestTelefono() { return guestTelefono; }
    public void setGuestTelefono(String guestTelefono) { this.guestTelefono = guestTelefono; }
    public String getGuestDni() { return guestDni; }
    public void setGuestDni(String guestDni) { this.guestDni = guestDni; }
    public Integer getTiendaId() { return tiendaId; }
    public void setTiendaId(Integer tiendaId) { this.tiendaId = tiendaId; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public List<PedidoItemApi> getItems() { return items; }
    public void setItems(List<PedidoItemApi> items) { this.items = items; }
}
