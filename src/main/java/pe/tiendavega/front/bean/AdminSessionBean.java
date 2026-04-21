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

    private String token;
    private String correo;
    private String nombres;
    private String rol;

    public boolean isAuthenticated() {
        return token != null && !token.isBlank();
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(rol);
    }

    public void clear() {
        token = null;
        correo = null;
        nombres = null;
        rol = null;
    }

    public String getToken()    { return token; }
    public void setToken(String t)    { this.token = t; }
    public String getCorreo()   { return correo; }
    public void setCorreo(String c)   { this.correo = c; }
    public String getNombres()  { return nombres; }
    public void setNombres(String n)  { this.nombres = n; }
    public String getRol()      { return rol; }
    public void setRol(String r)      { this.rol = r; }
}
