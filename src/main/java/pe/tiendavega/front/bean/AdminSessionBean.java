package pe.tiendavega.front.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

import java.io.Serializable;

/**
 * Guarda el JWT y el rol del admin logueado.
 * Los servlets del front lo inyectan via CDI.current() para anexar el
 * Authorization header al llamar al backend.
 */
@Named
@SessionScoped
public class AdminSessionBean implements Serializable {

    /**
     * Minutos de inactividad antes del auto-logout del panel admin.
     * Configurable con -Dadmin.inactivity.minutes=N (o env ADMIN_INACTIVITY_MINUTES).
     * Por defecto 15 minutos. IMPORTANTE: si lo cambias, ajusta tambien el
     * temporizador JS en admin.xhtml (IDLE_LIMIT_MS) para que coincidan.
     */
    public static final int INACTIVITY_MINUTES = resolveMinutes();
    public static final long INACTIVITY_TIMEOUT_MS = INACTIVITY_MINUTES * 60_000L;

    private static int resolveMinutes() {
        String v = System.getProperty("admin.inactivity.minutes");
        if (v == null || v.isBlank()) v = System.getenv("ADMIN_INACTIVITY_MINUTES");
        try {
            if (v != null && !v.isBlank()) return Math.max(1, Integer.parseInt(v.trim()));
        } catch (NumberFormatException ignore) {}
        return 15;
    }

    private String token;
    private String correo;
    private String nombres;
    private String rol;

    /** Marca de tiempo (epoch ms) de la ultima actividad del admin. */
    private long lastActivityAt;

    public boolean isAuthenticated() {
        return token != null && !token.isBlank();
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(rol);
    }

    /** Registra actividad: reinicia el contador de inactividad. */
    public void touch() {
        this.lastActivityAt = System.currentTimeMillis();
    }

    /** true si la sesion esta autenticada pero supero el tiempo de inactividad. */
    public boolean isExpiredByInactivity() {
        return isAuthenticated()
                && (System.currentTimeMillis() - lastActivityAt) > INACTIVITY_TIMEOUT_MS;
    }

    public void clear() {
        token = null;
        correo = null;
        nombres = null;
        rol = null;
        lastActivityAt = 0L;
    }

    public long getLastActivityAt()        { return lastActivityAt; }
    public void setLastActivityAt(long t)  { this.lastActivityAt = t; }

    public String getToken()    { return token; }
    public void setToken(String t)    { this.token = t; }
    public String getCorreo()   { return correo; }
    public void setCorreo(String c)   { this.correo = c; }
    public String getNombres()  { return nombres; }
    public void setNombres(String n)  { this.nombres = n; }
    public String getRol()      { return rol; }
    public void setRol(String r)      { this.rol = r; }
}
