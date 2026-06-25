package pe.tiendavega.front.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class PedidoBean implements Serializable {

    private String cliente;
    private String producto;
    private Integer cantidad;
    private String mensaje;

    public String registrar() {
        mensaje = "Pedido registrado: " + producto + " para " + cliente;
        return "/confirmacion.xhtml";
    }

    public String volver() {
        return "/registro.xhtml";
    }

    public String nuevoPedido() {
        cliente = "";
        producto = "";
        cantidad = null;
        mensaje = "";
        return "/registro.xhtml";
    }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getProducto() { return producto; }
    public void setProducto(String producto) { this.producto = producto; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public String getMensaje() { return mensaje; }
}
