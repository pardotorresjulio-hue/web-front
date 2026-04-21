package pe.tiendavega.front.client.dto;

import java.util.ArrayList;
import java.util.List;

public class CrearPedidoInput {

    private Integer tiendaId;
    private String guestNombre;
    private String guestTelefono;
    private String guestDni;
    private String observaciones;
    private List<ItemInput> items = new ArrayList<>();

    public CrearPedidoInput() {}

    public Integer getTiendaId() { return tiendaId; }
    public void setTiendaId(Integer tiendaId) { this.tiendaId = tiendaId; }
    public String getGuestNombre() { return guestNombre; }
    public void setGuestNombre(String guestNombre) { this.guestNombre = guestNombre; }
    public String getGuestTelefono() { return guestTelefono; }
    public void setGuestTelefono(String guestTelefono) { this.guestTelefono = guestTelefono; }
    public String getGuestDni() { return guestDni; }
    public void setGuestDni(String guestDni) { this.guestDni = guestDni; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public List<ItemInput> getItems() { return items; }
    public void setItems(List<ItemInput> items) { this.items = items; }

    public static class ItemInput {
        private Integer productoId;
        private Integer cantidad;

        public ItemInput() {}
        public ItemInput(Integer productoId, Integer cantidad) {
            this.productoId = productoId;
            this.cantidad = cantidad;
        }

        public Integer getProductoId() { return productoId; }
        public void setProductoId(Integer productoId) { this.productoId = productoId; }
        public Integer getCantidad() { return cantidad; }
        public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    }
}
