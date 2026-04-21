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
 * Proxy de acciones admin al backend. Toma los form params, arma el JSON
 * correspondiente y lo envia con el JWT del AdminSessionBean. Al volver
 * redirige a /admin.xhtml con flash param ?ok=... o ?err=...
 *
 * Rutas:
 *   POST /admin/producto/crear
 *   POST /admin/producto/stock
 *   POST /admin/producto/oferta
 *   POST /admin/producto/imagen-url       (set imagen_url por texto)
 */
@WebServlet(urlPatterns = {
        "/admin/producto/crear",
        "/admin/producto/stock",
        "/admin/producto/oferta",
        "/admin/producto/imagen-url",
        "/admin/cliente/crear-admin",
        "/admin/tienda/crear",
        "/admin/tienda/actualizar"
})
public class AdminAccionServlet extends HttpServlet {

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        AdminSessionBean session = CDI.current().select(AdminSessionBean.class).get();
        String ctx = req.getContextPath();
        if (!session.isAdmin()) {
            resp.sendRedirect(ctx + "/login.xhtml?error=noauth");
            return;
        }

        String path = req.getServletPath();
        String url;
        String method;
        String body;
        String okMsg;

        if (path.endsWith("/crear")) {
            url = BackendConfig.ADMIN_CREAR_PROD;
            method = "POST";
            body = buildCrearBody(req);
            okMsg = "creado";
        } else if (path.endsWith("/stock")) {
            url = BackendConfig.ADMIN_UPD_STOCK;
            method = "PUT";
            body = json("\"productoId\":%s,\"tiendaId\":%s,\"stock\":%s",
                    req.getParameter("productoId"),
                    req.getParameter("tiendaId"),
                    req.getParameter("stock"));
            okMsg = "stock";
        } else if (path.endsWith("/oferta")) {
            url = BackendConfig.ADMIN_UPD_OFERTA;
            method = "PUT";
            boolean ofertaOn = "on".equals(req.getParameter("oferta")) || "true".equals(req.getParameter("oferta"));
            body = json("\"productoId\":%s,\"tiendaId\":%s,\"oferta\":%s",
                    req.getParameter("productoId"),
                    req.getParameter("tiendaId"),
                    Boolean.toString(ofertaOn));
            okMsg = "oferta";
        } else if (path.endsWith("/imagen-url")) {
            url = BackendConfig.ADMIN_UPD_IMAGEN;
            method = "PUT";
            body = "{\"productoId\":" + req.getParameter("productoId")
                    + ",\"imagenUrl\":\"" + escape(req.getParameter("imagenUrl")) + "\"}";
            okMsg = "imagen";
        } else if (path.endsWith("/crear-admin")) {
            url = BackendConfig.ADMIN_CREAR_ADMIN;
            method = "POST";
            StringBuilder sb = new StringBuilder("{");
            appendField(sb, "correo",    req.getParameter("correo"),    true);
            appendField(sb, "clave",     req.getParameter("clave"),     true);
            appendField(sb, "nombres",   req.getParameter("nombres"),   true);
            appendField(sb, "apellidos", req.getParameter("apellidos"), true);
            if (sb.charAt(sb.length() - 1) == ',') sb.deleteCharAt(sb.length() - 1);
            sb.append("}");
            body = sb.toString();
            okMsg = "admin-creado";
        } else if (path.endsWith("/tienda/crear")) {
            url = BackendConfig.ADMIN_CREAR_TIENDA;
            method = "POST";
            StringBuilder sb = new StringBuilder("{");
            appendField(sb, "nombre",    req.getParameter("nombre"),    true);
            appendField(sb, "direccion", req.getParameter("direccion"), true);
            appendField(sb, "codUbigeo", req.getParameter("codUbigeo"), true);
            appendField(sb, "horario",   req.getParameter("horario"),   true);
            appendField(sb, "telefono",  req.getParameter("telefono"),  true);
            appendField(sb, "imagenUrl", req.getParameter("imagenUrl"), true);
            if (sb.charAt(sb.length() - 1) == ',') sb.deleteCharAt(sb.length() - 1);
            sb.append("}");
            body = sb.toString();
            okMsg = "tienda-creada";
        } else {
            url = BackendConfig.ADMIN_UPD_TIENDA;
            method = "PUT";
            StringBuilder sb = new StringBuilder("{");
            appendField(sb, "id",        req.getParameter("id"),        false);
            appendField(sb, "nombre",    req.getParameter("nombre"),    true);
            appendField(sb, "direccion", req.getParameter("direccion"), true);
            appendField(sb, "codUbigeo", req.getParameter("codUbigeo"), true);
            appendField(sb, "horario",   req.getParameter("horario"),   true);
            appendField(sb, "telefono",  req.getParameter("telefono"),  true);
            appendField(sb, "imagenUrl", req.getParameter("imagenUrl"), true);
            if (sb.charAt(sb.length() - 1) == ',') sb.deleteCharAt(sb.length() - 1);
            sb.append("}");
            body = sb.toString();
            okMsg = "tienda-actualizada";
        }

        try {
            HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", "Bearer " + session.getToken())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json");
            HttpRequest httpReq = ("POST".equals(method)
                    ? b.POST(HttpRequest.BodyPublishers.ofString(body))
                    : b.PUT(HttpRequest.BodyPublishers.ofString(body))).build();

            HttpResponse<String> r = http.send(httpReq, HttpResponse.BodyHandlers.ofString());
            String tab = deduceTab(path);
            if (r.statusCode() >= 400) {
                resp.sendRedirect(ctx + "/admin.xhtml?tab=" + tab + "&err=" + r.statusCode());
            } else {
                resp.sendRedirect(ctx + "/admin.xhtml?tab=" + tab + "&ok=" + okMsg);
            }
        } catch (Exception e) {
            resp.sendRedirect(ctx + "/admin.xhtml?err=net");
        }
    }

    private String deduceTab(String path) {
        if (path.contains("/cliente/")) return "admin";
        if (path.contains("/tienda/"))  return "tiendas";
        if (path.endsWith("/crear"))    return "crear";
        if (path.endsWith("/stock"))    return "stock";
        if (path.endsWith("/oferta"))   return "oferta";
        return "imagen";
    }

    private String buildCrearBody(HttpServletRequest req) {
        StringBuilder sb = new StringBuilder("{");
        appendField(sb, "descripcion",   req.getParameter("descripcion"),   true);
        appendField(sb, "sku",           req.getParameter("sku"),            true);
        appendField(sb, "unidad",        req.getParameter("unidad"),         true);
        appendField(sb, "imagenUrl",     req.getParameter("imagenUrl"),      true);
        appendField(sb, "categoriaId",   req.getParameter("categoriaId"),    false);
        appendField(sb, "marcaId",       req.getParameter("marcaId"),        false);
        appendField(sb, "precioLista",   req.getParameter("precioLista"),    false);
        appendField(sb, "precioOnline",  req.getParameter("precioOnline"),   false);
        appendField(sb, "stockInicial",  req.getParameter("stockInicial"),   false);
        if (sb.charAt(sb.length() - 1) == ',') sb.deleteCharAt(sb.length() - 1);
        sb.append("}");
        return sb.toString();
    }

    private void appendField(StringBuilder sb, String name, String value, boolean quote) {
        if (value == null || value.isBlank()) return;
        sb.append('"').append(name).append("\":");
        if (quote) sb.append('"').append(escape(value)).append('"');
        else sb.append(value.trim());
        sb.append(',');
    }

    private String json(String tpl, Object... args) {
        return "{" + String.format(tpl, args) + "}";
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
