package pe.tiendavega.front.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pe.tiendavega.front.client.BackendClient;
import pe.tiendavega.front.client.dto.CategoriaApi;
import pe.tiendavega.front.client.dto.DepartamentoApi;
import pe.tiendavega.front.client.dto.GrupoApi;
import pe.tiendavega.front.client.dto.MarcaApi;
import pe.tiendavega.front.client.dto.ProductoApi;
import pe.tiendavega.front.model.Tienda;
import pe.tiendavega.front.service.CatalogoService;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Alimenta los selects y listas del admin panel (admin.xhtml).
 */
@Named
@ViewScoped
public class AdminBean implements Serializable {

    @Inject
    private BackendClient backend;

    @Inject
    private CatalogoService catalogo;

    @Inject
    private AdminSessionBean session;

    private Integer tiendaSeleccionada;
    private Integer depFiltro;
    private String tabActivo = "crear";
    private String flashOk;
    private String flashErr;

    private List<DepartamentoApi> departamentos;
    private List<MarcaApi> marcas;
    private List<Tienda> tiendas;

    @PostConstruct
    public void init() {
        Map<String,String> p = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        if (p.get("tab")    != null) tabActivo = p.get("tab");
        if (p.get("ok")     != null) flashOk   = p.get("ok");
        if (p.get("err")    != null) flashErr  = p.get("err");
        if (p.get("tienda") != null) {
            try { tiendaSeleccionada = Integer.parseInt(p.get("tienda")); } catch (NumberFormatException ignore) {}
        }
        if (p.get("dep") != null) {
            try { depFiltro = Integer.parseInt(p.get("dep")); } catch (NumberFormatException ignore) {}
        }

        departamentos = backend.listarDepartamentos();
        marcas        = backend.listarMarcas();
        tiendas       = catalogo.listarTiendas();
    }

    public List<GrupoApi> getGruposDelDep() {
        if (depFiltro == null) return List.of();
        return backend.listarGruposPorDepartamento(depFiltro);
    }

    public List<CategoriaApi> getCategoriasDelDep() {
        if (depFiltro == null) return List.of();
        List<CategoriaApi> out = new ArrayList<>();
        for (GrupoApi g : backend.listarGruposPorDepartamento(depFiltro)) {
            if (g.getId() == null) continue;
            out.addAll(backend.listarCategoriasPorGrupo(g.getId()));
        }
        return out;
    }

    public List<ProductoApi> getProductosListado() {
        if (depFiltro == null) return List.of();
        return backend.listarProductosPorDepartamento(depFiltro, tiendaSeleccionada);
    }

    public boolean isAuthed()       { return session.isAdmin(); }
    public String getCorreoAdmin()  { return session.getCorreo(); }

    public Integer getTiendaSeleccionada() { return tiendaSeleccionada; }
    public void setTiendaSeleccionada(Integer t) { this.tiendaSeleccionada = t; }
    public Integer getDepFiltro()   { return depFiltro; }
    public void setDepFiltro(Integer d) { this.depFiltro = d; }
    public String getTabActivo()    { return tabActivo; }
    public String getFlashOk()      { return flashOk; }
    public String getFlashErr()     { return flashErr; }

    public List<DepartamentoApi> getDepartamentos() { return departamentos; }
    public List<MarcaApi> getMarcas()               { return marcas; }
    public List<Tienda> getTiendas()                { return tiendas; }
}
