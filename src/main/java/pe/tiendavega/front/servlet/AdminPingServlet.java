package pe.tiendavega.front.servlet;

import jakarta.enterprise.inject.spi.CDI;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.tiendavega.front.bean.AdminSessionBean;

import java.io.IOException;

/**
 * Keepalive del panel admin. El temporizador JS lo invoca mientras el usuario
 * esta activo para refrescar el contador de inactividad del servidor.
 *
 *   200 -> sesion refrescada (sigue activa)
 *   401 -> sesion ya expirada o no autenticada (el JS debe redirigir al login)
 */
@WebServlet("/admin/ping")
public class AdminPingServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        AdminSessionBean session = CDI.current().select(AdminSessionBean.class).get();

        if (session.isExpiredByInactivity() || !session.isAuthenticated()) {
            session.clear();
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
            return;
        }

        session.touch();
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT); // 204
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        doPost(req, resp);
    }
}
