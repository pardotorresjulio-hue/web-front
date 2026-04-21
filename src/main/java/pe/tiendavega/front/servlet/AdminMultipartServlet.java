package pe.tiendavega.front.servlet;

import jakarta.enterprise.inject.spi.CDI;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import pe.tiendavega.front.bean.AdminSessionBean;
import pe.tiendavega.front.client.BackendConfig;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Maneja acciones admin que necesitan multipart/form-data:
 *   POST /admin/producto/imagen-upload   (productoId + file)  -> sube al backend, set imagen_url
 *   POST /admin/producto/crear-con-imagen (fields + file opcional) -> upload + crear producto
 *
 * Construye el body multipart manualmente y lo re-envia al backend con
 * el JWT del AdminSessionBean en el header Authorization.
 */
@WebServlet(urlPatterns = {
        "/admin/producto/imagen-upload",
        "/admin/producto/crear-con-imagen",
        "/admin/producto/imagen-bulk",
        "/admin/tienda/imagen-upload"
})
@MultipartConfig(fileSizeThreshold = 1024 * 256, maxFileSize = 5 * 1024 * 1024, maxRequestSize = 60 * 1024 * 1024)
public class AdminMultipartServlet extends HttpServlet {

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
        try {
            if (path.endsWith("/tienda/imagen-upload")) {
                handleTiendaImagen(req, resp, session);
            } else if (path.endsWith("/producto/imagen-upload")) {
                handleImagenUpload(req, resp, session);
            } else if (path.endsWith("/imagen-bulk")) {
                handleImagenBulk(req, resp, session);
            } else {
                handleCrearConImagen(req, resp, session);
            }
        } catch (Exception e) {
            resp.sendRedirect(ctx + "/admin.xhtml?err=net");
        }
    }

    private void handleTiendaImagen(HttpServletRequest req, HttpServletResponse resp, AdminSessionBean session) throws Exception {
        String tiendaId = req.getParameter("tiendaId");
        Part filePart = req.getPart("file");
        String ctx = req.getContextPath();
        if (filePart == null || filePart.getSize() <= 0) {
            resp.sendRedirect(ctx + "/admin.xhtml?tab=tiendas&err=sinfile");
            return;
        }
        HttpResponse<String> r = forwardMultipart(
                BackendConfig.ADMIN_UPLOAD_TIENDA, session.getToken(), tiendaId, filePart);
        if (r.statusCode() >= 400) {
            resp.sendRedirect(ctx + "/admin.xhtml?tab=tiendas&err=" + r.statusCode());
        } else {
            resp.sendRedirect(ctx + "/admin.xhtml?tab=tiendas&ok=imagen-tienda");
        }
    }

    // -------------------------------------------------------------------
    // Imagenes tab (bulk): itera todas las parts con name="file_<id>" y
    // sube solo las que trajeron archivo. Un unico submit desde la tabla.
    // -------------------------------------------------------------------
    private void handleImagenBulk(HttpServletRequest req, HttpServletResponse resp, AdminSessionBean session) throws Exception {
        int ok = 0, fail = 0;
        for (Part part : req.getParts()) {
            String name = part.getName();
            if (name == null || !name.startsWith("file_")) continue;
            if (part.getSize() <= 0) continue;
            String productoId = name.substring("file_".length());
            if (productoId.isBlank()) continue;
            try {
                HttpResponse<String> r = forwardMultipart(
                        BackendConfig.ADMIN_UPLOAD_IMAGEN, session.getToken(), productoId, part);
                if (r.statusCode() < 400) ok++; else fail++;
            } catch (Exception e) {
                fail++;
            }
        }
        String dep = req.getParameter("dep");
        String ctx = req.getContextPath();
        String base = ctx + "/admin.xhtml?tab=imagen" + (dep == null || dep.isBlank() ? "" : "&dep=" + dep);
        resp.sendRedirect(base + "&ok=" + ok + "&err=" + fail);
    }

    // -------------------------------------------------------------------
    // Imagenes tab: productoId + file -> backend sube y actualiza imagen_url
    // -------------------------------------------------------------------
    private void handleImagenUpload(HttpServletRequest req, HttpServletResponse resp, AdminSessionBean session) throws Exception {
        String productoId = req.getParameter("productoId");
        Part filePart = req.getPart("file");
        String ctx = req.getContextPath();

        if (filePart == null || filePart.getSize() <= 0) {
            resp.sendRedirect(ctx + "/admin.xhtml?tab=imagen&err=sinfile");
            return;
        }

        HttpResponse<String> r = forwardMultipart(
                BackendConfig.ADMIN_UPLOAD_IMAGEN, session.getToken(), productoId, filePart);

        if (r.statusCode() >= 400) {
            resp.sendRedirect(ctx + "/admin.xhtml?tab=imagen&err=" + r.statusCode());
        } else {
            resp.sendRedirect(ctx + "/admin.xhtml?tab=imagen&ok=imagen");
        }
    }

    // -------------------------------------------------------------------
    // Crear tab: fields + file opcional -> upload primero, luego crear
    // -------------------------------------------------------------------
    private void handleCrearConImagen(HttpServletRequest req, HttpServletResponse resp, AdminSessionBean session) throws Exception {
        String ctx = req.getContextPath();
        Part filePart = req.getPart("file");
        String imagenFilename = null;

        // 1) si hay file, subirlo primero (SIN productoId: solo guarda el archivo)
        if (filePart != null && filePart.getSize() > 0) {
            HttpResponse<String> upl = forwardMultipart(
                    BackendConfig.ADMIN_UPLOAD_IMAGEN, session.getToken(), null, filePart);
            if (upl.statusCode() < 400) {
                try (var reader = Json.createReader(new StringReader(upl.body()))) {
                    JsonObject body = reader.readObject();
                    imagenFilename = body.getString("filename", null);
                }
            }
        }

        // 2) armar JSON del producto con el filename obtenido
        StringBuilder json = new StringBuilder("{");
        appendStr(json, "descripcion",  req.getParameter("descripcion"));
        appendStr(json, "sku",          req.getParameter("sku"));
        appendStr(json, "unidad",       req.getParameter("unidad"));
        appendStr(json, "imagenUrl",    imagenFilename);
        appendNum(json, "categoriaId",  req.getParameter("categoriaId"));
        appendNum(json, "marcaId",      req.getParameter("marcaId"));
        appendNum(json, "precioLista",  req.getParameter("precioLista"));
        appendNum(json, "precioOnline", req.getParameter("precioOnline"));
        appendNum(json, "stockInicial", req.getParameter("stockInicial"));
        if (json.charAt(json.length() - 1) == ',') json.deleteCharAt(json.length() - 1);
        json.append("}");

        HttpRequest hreq = HttpRequest.newBuilder(URI.create(BackendConfig.ADMIN_CREAR_PROD))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + session.getToken())
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                .build();
        HttpResponse<String> r = http.send(hreq, HttpResponse.BodyHandlers.ofString());
        if (r.statusCode() >= 400) {
            resp.sendRedirect(ctx + "/admin.xhtml?tab=crear&err=" + r.statusCode());
        } else {
            resp.sendRedirect(ctx + "/admin.xhtml?tab=crear&ok=creado");
        }
    }

    // -------------------------------------------------------------------
    // Helper: construye multipart manualmente y envia con JWT
    // -------------------------------------------------------------------
    private HttpResponse<String> forwardMultipart(String url, String token, String idValue, Part filePart) throws Exception {
        String boundary = "----jmboundary" + System.currentTimeMillis();
        ByteArrayOutputStream body = new ByteArrayOutputStream();

        // El backend de tienda espera "tiendaId"; el de producto espera "productoId".
        String fieldName = url.contains("tienda-imagen") ? "tiendaId" : "productoId";
        if (idValue != null && !idValue.isBlank()) {
            body.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
            body.write(("Content-Disposition: form-data; name=\"" + fieldName + "\"\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            body.write(idValue.getBytes(StandardCharsets.UTF_8));
            body.write("\r\n".getBytes(StandardCharsets.UTF_8));
        }

        String fname = filePart.getSubmittedFileName();
        if (fname == null || fname.isBlank()) fname = "upload.bin";
        String ctype = filePart.getContentType();
        if (ctype == null || ctype.isBlank()) ctype = "application/octet-stream";

        body.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
        body.write(("Content-Disposition: form-data; name=\"file\"; filename=\"" + fname + "\"\r\n")
                .getBytes(StandardCharsets.UTF_8));
        body.write(("Content-Type: " + ctype + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        try (InputStream in = filePart.getInputStream()) {
            in.transferTo(body);
        }
        body.write("\r\n".getBytes(StandardCharsets.UTF_8));
        body.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

        HttpRequest hreq = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
                .build();
        return http.send(hreq, HttpResponse.BodyHandlers.ofString());
    }

    private void appendStr(StringBuilder sb, String name, String value) {
        if (value == null || value.isBlank()) return;
        sb.append('"').append(name).append("\":\"")
          .append(value.replace("\\", "\\\\").replace("\"", "\\\""))
          .append("\",");
    }
    private void appendNum(StringBuilder sb, String name, String value) {
        if (value == null || value.isBlank()) return;
        sb.append('"').append(name).append("\":").append(value.trim()).append(',');
    }
}
