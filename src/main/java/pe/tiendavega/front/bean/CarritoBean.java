package pe.tiendavega.front.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pe.tiendavega.front.model.ItemCarrito;
import pe.tiendavega.front.model.Producto;
import pe.tiendavega.front.service.CatalogoService;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Named
@SessionScoped
public class CarritoBean implements Serializable {

    @Inject
    private CatalogoService catalogo;

    @Inject
    private DeliveryBean delivery;

    private final List<ItemCarrito> items = new ArrayList<>();

    public void agregar(Long productoId) {
        Optional<Producto> opt = catalogo.buscarPorId(productoId, delivery.getTiendaIdInt());
        if (opt.isEmpty()) return;
        Producto producto = opt.get();
        if (producto.isAgotado()) return;
        for (ItemCarrito it : items) {
            if (it.getProducto().getId().equals(productoId)) {
                if (it.getCantidad() >= producto.getStock()) return;
                it.setCantidad(it.getCantidad() + 1);
                return;
            }
        }
        items.add(new ItemCarrito(producto, 1));
    }

    public void quitar(Long productoId) {
        items.removeIf(it -> it.getProducto().getId().equals(productoId));
    }

    public void limpiar() {
        items.clear();
    }

    public int getTotalItems() {
        return items.stream().mapToInt(ItemCarrito::getCantidad).sum();
    }

    public BigDecimal getTotal() {
        return items.stream()
                .map(ItemCarrito::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isVacio() {
        return items.isEmpty();
    }

    public List<ItemCarrito> getItems() {
        return items;
    }
}
