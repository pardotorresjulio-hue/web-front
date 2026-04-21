package pe.tiendavega.front.servlet;

import jakarta.enterprise.inject.spi.CDI;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.tiendavega.front.bean.AdminSessionBean;
import pe.tiendavega.front.client.BackendConfig;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Acciones admin en lote (multi-seleccion):
 *   POST /admin/producto/stock-bulk    → acepta sel[], stock_<id>, tiendaId
 *   POST /admin/producto/oferta-bulk   → acepta sel[], tiendaId, accion=activar|quitar
 *
 * Itera los IDs seleccionados y hace una llamada PUT al backend por cada uno.
 */
@WebServlet(urlPatterns = {
        "/admin/producto/stock-bulk",
        "/admin/producto/oferta-bulk"
})
public class AdminBulkServlet extends HttpServlet {

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        AdminSessionBean session = CDI.current().select(AdminSessionBean.class).get();
        String ctx = req.getContextPath();
        if (!session.isAdmin()) {
            resp.sendRedirect(ctx + "/login.xhtml?error=noauth");
            return;
        }

        String path = req.getServletPath();
        String[] seleccionados = req.getParameterValues("sel");
        String tiendaId = req.getParameter("tiendaId");
        String dep      = req.getParameter("dep");

        if (seleccionados == null || seleccionados.length == 0 || tiendaId == null || tiendaId.isBlank()) {
            String tab = path.endsWith("/stock-bulk") ? "stock" : "oferta";
            resp.sendRedirect(ctx + "/admin.xhtml?tab=" + tab + "&tienda=" + nz(tiendaId) + "&dep=" + nz(dep) + "&err=seleccion");
            return;
        }

        int ok = 0, fail = 0;
        boolean esStock = path.endsWith("/stock-bulk");
        String url = esStock ? BackendConfig.ADMIN_UPD_STOCK : BackendConfig.ADMIN_UPD_OFERTA;

        String accion = req.getParameter("accion");
        boolean activar = "activar".equalsIgnoreCase(accion);

        for (String id : seleccionados) {
            String body;
            if (esStock) {
                String nuevoStock = req.getParameter("stock_" + id);
                if (nuevoStock == null || nuevoStock.isBlank()) { fail++; continue; }
                body = "{\"productoId\":" + id + ",\"tiendaId\":" + tiendaId + ",\"stock\":" + nuevoStock.trim() + "}";
            } else {
                body = "{\"productoId\":" + id + ",\"tiendaId\":" + tiendaId + ",\"oferta\":" + activar + "}";
            }
            try {
                HttpRequest hreq = HttpRequest.newBuilder(URI.create(url))
                        .timeout(Duration.ofSeconds(10))
                        .header("Authorization", "Bearer " + session.getToken())
                        .header("Content-Type", "application/json")
                        .PUT(HttpRequest.BodyPublishers.ofString(body))
                        .build();
                HttpResponse<String> r = http.send(hreq, HttpResponse.BodyHandlers.ofString());
                if (r.statusCode() < 400) ok++; else fail++;
            } catch (Exception e) {
                fail++;
            }
        }

        String tab = esStock ? "stock" : "oferta";
        String base = ctx + "/admin.xhtml?tab=" + tab + "&tienda=" + tiendaId + (dep == null ? "" : "&dep=" + dep);
        resp.sendRedirect(base + "&ok=" + ok + "&err=" + fail);
    }

    private String nz(String s) { return s == null ? "" : s; }
}
