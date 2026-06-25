package pe.tiendavega.front.servlet;

import jakarta.enterprise.inject.spi.CDI;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.tiendavega.front.bean.AdminSessionBean;

import java.io.IOException;

/**
 * Enforcement de inactividad del panel admin (capa de servidor).
 *
 * En cada peticion al area admin:
 *   - si la sesion supero los 5 min de inactividad -> se limpia y se redirige
 *     al login con ?error=expired (funciona aunque el cliente desactive JS).
 *   - si sigue vigente -> se registra la actividad (touch) para reiniciar el
 *     contador.
 *
 * Quedan excluidas las rutas de login/logout/ping (ver shouldSkip): no deben
 * provocar expiracion por si mismas.
 */
@WebFilter(urlPatterns = {"/admin.xhtml", "/admin/*"})
public class AdminInactivityFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req  = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (shouldSkip(path)) {
            chain.doFilter(request, response);
            return;
        }

        AdminSessionBean session = CDI.current().select(AdminSessionBean.class).get();

        if (session.isExpiredByInactivity()) {
            session.clear();
            resp.sendRedirect(req.getContextPath() + "/login.xhtml?error=expired");
            return;
        }

        if (session.isAuthenticated()) {
            session.touch();
        }

        chain.doFilter(request, response);
    }

    /** Rutas que no deben evaluar/forzar la expiracion. */
    private boolean shouldSkip(String path) {
        return path.startsWith("/admin/login")
                || path.startsWith("/admin/logout")
                || path.startsWith("/admin/ping");
    }
}
