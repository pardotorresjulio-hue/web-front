package pe.tiendavega.front.servlet;

import jakarta.enterprise.inject.spi.CDI;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.tiendavega.front.bean.DeliveryBean;

import java.io.IOException;

/**
 * Selecciona la tienda de recojo sin pasar por JSF.
 * Recibe POST con tiendaId, lo guarda en DeliveryBean (session-scoped) y
 * redirige a la pagina de origen (Referer) o al home.
 *
 * Asi evitamos el ViewExpiredException / ciclo RestoreView que ocurria
 * cuando el form vivia en el template y colisionaba con paginas @ViewScoped.
 */
@WebServlet("/tienda/seleccionar")
public class SeleccionarTiendaServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("tiendaId");
        if (idStr != null && !idStr.isBlank()) {
            try {
                Long id = Long.parseLong(idStr.trim());
                DeliveryBean bean = CDI.current().select(DeliveryBean.class).get();
                bean.setTiendaId(id);
            } catch (NumberFormatException | IllegalStateException ignore) {
                // ignoramos valores invalidos y redirigimos igual
            }
        }

        String referer = req.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            referer = req.getContextPath() + "/index.xhtml";
        }
        resp.sendRedirect(referer);
    }
}
