package pe.tiendavega.front.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pe.tiendavega.front.client.BackendClient;
import pe.tiendavega.front.client.dto.CrearPedidoInput;
import pe.tiendavega.front.client.dto.PedidoApi;
import pe.tiendavega.front.model.ItemCarrito;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named
@ViewScoped
public class CheckoutBean implements Serializable {

    @Inject
    private CarritoBean carrito;

    @Inject
    private DeliveryBean delivery;

    @Inject
    private BackendClient backend;

    private String nombreCompleto;
    private String telefono;
    private String dni;

    private String turno;
    private PedidoApi resultado;
    private String error;

    public String confirmar() {
        resultado = null;
        error = null;

        if (carrito.isVacio()) {
            error = "Tu carrito esta vacio.";
            return null;
        }
        if (isBlank(nombreCompleto) || nombreCompleto.trim().length() < 3) {
            error = "Ingresa tu nombre completo (minimo 3 caracteres).";
            return null;
        }
        if (isBlank(telefono) || !telefono.trim().matches("\\d{9}")) {
            error = "El telefono debe tener 9 digitos.";
            return null;
        }
        if (isBlank(dni) || !dni.trim().matches("\\d{8}")) {
            error = "El DNI debe tener 8 digitos.";
            return null;
        }
        if (isBlank(turno)) {
            error = "Selecciona un turno de recojo.";
            return null;
        }
        if (delivery.getTiendaIdInt() == null) {
            error = "Selecciona una tienda de recojo.";
            return null;
        }

        CrearPedidoInput body = new CrearPedidoInput();
        body.setTiendaId(delivery.getTiendaIdInt());
        body.setGuestNombre(nombreCompleto.trim());
        body.setGuestTelefono(telefono.trim());
        body.setGuestDni(dni.trim());

        List<CrearPedidoInput.ItemInput> items = new ArrayList<>();
        for (ItemCarrito it : carrito.getItems()) {
            items.add(new CrearPedidoInput.ItemInput(
                    it.getProducto().getId().intValue(),
                    it.getCantidad()));
        }
        body.setItems(items);

        PedidoApi resp = backend.crearPedido(body);
        if (resp == null || resp.getCodigo() == null) {
            error = "No se pudo registrar el pedido. Intenta nuevamente.";
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, error, null));
            return null;
        }

        resultado = resp;
        carrito.limpiar();
        return null;
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    public boolean isConfirmado() { return resultado != null; }
    public PedidoApi getResultado() { return resultado; }
    public String getError() { return error; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getTurno() { return turno; }
    public void setTurno(String turno) { this.turno = turno; }
}
