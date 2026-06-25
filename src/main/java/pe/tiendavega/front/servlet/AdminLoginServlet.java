package pe.tiendavega.front.servlet;

import jakarta.enterprise.inject.spi.CDI;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.tiendavega.front.bean.AdminSessionBean;
import pe.tiendavega.front.client.BackendConfig;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

/**
 * Flujo login admin:
 *   POST /admin/login  (form: correo, clave)
 * → llama al backend /autorizacion/login/cliente
 * → si rol != ADMIN, rechaza con ?error=norol
 * → si OK, guarda token en AdminSessionBean y redirige a /admin.xhtml
 */
@WebServlet("/admin/login")
public class AdminLoginServlet extends HttpServlet {

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String correo = req.getParameter("correo");
        String clave  = req.getParameter("clave");
        String ctx    = req.getContextPath();

        if (correo == null || correo.isBlank() || clave == null || clave.isBlank()) {
            resp.sendRedirect(ctx + "/login.xhtml?error=empty");
            return;
        }

        String form = "usuario=" + URLEncoder.encode(correo, StandardCharsets.UTF_8)
                + "&clave="     + URLEncoder.encode(clave,  StandardCharsets.UTF_8)
                + "&grant_type=acceso_web";

        try {
            HttpRequest httpReq = HttpRequest.newBuilder(URI.create(BackendConfig.LOGIN))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(form))
                    .build();
            HttpResponse<String> r = http.send(httpReq, HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() == 401 || r.statusCode() == 403) {
                resp.sendRedirect(ctx + "/login.xhtml?error=creds");
                return;
            }
            if (r.statusCode() >= 400) {
                resp.sendRedirect(ctx + "/login.xhtml?error=server");
                return;
            }

            JsonObject body;
            try (var reader = Json.createReader(new StringReader(r.body()))) {
                body = reader.readObject();
            }
            String token = body.getString("accessToken", null);
            if (token == null) {
                resp.sendRedirect(ctx + "/login.xhtml?error=notoken");
                return;
            }

            // Decodificar payload del JWT (base64url) para extraer rol
            String rol = "", nombres = "", userEmail = "";
            String[] parts = token.split("\\.");
            if (parts.length >= 2) {
                byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
                try (var reader = Json.createReader(new StringReader(new String(payloadBytes, StandardCharsets.UTF_8)))) {
                    JsonObject payload = reader.readObject();
                    rol       = payload.getString("rol", "USER");
                    nombres   = payload.getString("nombres", "");
                    userEmail = payload.getString("useremail", correo);
                }
            }

            if (!"ADMIN".equalsIgnoreCase(rol)) {
                resp.sendRedirect(ctx + "/login.xhtml?error=norol");
                return;
            }

            AdminSessionBean session = CDI.current().select(AdminSessionBean.class).get();
            session.setToken(token);
            session.setCorreo(userEmail);
            session.setNombres(nombres);
            session.setRol(rol);
            session.touch(); // inicia el contador de inactividad

            resp.sendRedirect(ctx + "/admin.xhtml");
        } catch (Exception e) {
            resp.sendRedirect(ctx + "/login.xhtml?error=net");
        }
    }
}
