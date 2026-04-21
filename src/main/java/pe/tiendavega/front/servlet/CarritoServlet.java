package pe.tiendavega.front.servlet;

import jakarta.enterprise.inject.spi.CDI;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.tiendavega.front.bean.CarritoBean;

import java.io.IOException;

/**
 * Acciones del carrito (agregar / quitar / limpiar) sin pasar por JSF.
 * Evita el ViewExpiredException que ocurria con los h:commandButton en
 * product-card.xhtml y carrito.xhtml cuando la vista JSF era @ViewScoped.
 *
 * Rutas:
 *   POST /carrito/agregar?productoId=NN
 *   POST /carrito/quitar?productoId=NN
 *   POST /carrito/limpiar
 *
 * Todos redirigen al Referer con 302.
 */
@WebServlet(urlPatterns = {"/carrito/agregar", "/carrito/quitar", "/carrito/limpiar"})
public class CarritoServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        CarritoBean carrito = CDI.current().select(CarritoBean.class).get();

        if (path.endsWith("/agregar")) {
            Long id = parseLong(req.getParameter("productoId"));
            if (id != null) carrito.agregar(id);
        } else if (path.endsWith("/quitar")) {
            Long id = parseLong(req.getParameter("productoId"));
            if (id != null) carrito.quitar(id);
        } else if (path.endsWith("/limpiar")) {
            carrito.limpiar();
        }

        String referer = req.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            referer = req.getContextPath() + "/index.xhtml";
        }
        resp.sendRedirect(referer);
    }

    private static Long parseLong(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException e) { return null; }
    }
}
