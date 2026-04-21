package pe.tiendavega.front.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pe.tiendavega.front.model.Categoria;
import pe.tiendavega.front.model.DepartamentoMenu;
import pe.tiendavega.front.model.GrupoMenu;
import pe.tiendavega.front.model.Marca;
import pe.tiendavega.front.model.Producto;
import pe.tiendavega.front.service.CatalogoService;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Named
@ViewScoped
public class CatalogoBean implements Serializable {

    @Inject
    private CatalogoService catalogo;

    @Inject
    private DeliveryBean delivery;

    private Integer departamentoSeleccionado;
    private Integer grupoSeleccionado;
    private Integer categoriaSeleccionada;
    private Integer marcaSeleccionada;
    private BigDecimal precioMin;
    private BigDecimal precioMax;
    private String textoBusqueda;
    private boolean soloOfertas;

    private List<Producto> productos = new ArrayList<>();
    private List<Producto> productosBase = new ArrayList<>();

    @PostConstruct
    public void init() {
        Map<String, String> params = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestParameterMap();

        departamentoSeleccionado = parseInt(params.get("dep"));
        grupoSeleccionado        = parseInt(params.get("grupo"));
        categoriaSeleccionada    = parseInt(params.get("cat"));
        marcaSeleccionada        = parseInt(params.get("marca"));
        precioMin                = parseBigDecimal(params.get("pmin"));
        precioMax                = parseBigDecimal(params.get("pmax"));
        textoBusqueda            = params.get("q");
        soloOfertas              = "1".equals(params.get("ofertas")) || "true".equalsIgnoreCase(params.get("ofertas"));

        Integer tid = delivery.getTiendaIdInt();

        if (soloOfertas) {
            productosBase = catalogo.listarOfertas(tid);
        } else if (textoBusqueda != null && !textoBusqueda.trim().isEmpty()) {
            productosBase = catalogo.buscar(textoBusqueda.trim(), tid);
        } else if (categoriaSeleccionada != null) {
            productosBase = catalogo.listarPorCategoria(categoriaSeleccionada, tid, Integer.MAX_VALUE);
        } else if (grupoSeleccionado != null) {
            productosBase = catalogo.listarPorGrupo(grupoSeleccionado, tid, Integer.MAX_VALUE);
        } else if (departamentoSeleccionado != null) {
            productosBase = catalogo.listarPorDepartamento(departamentoSeleccionado, tid, Integer.MAX_VALUE);
        } else {
            productosBase = catalogo.listarTodos(tid);
        }

        productos = aplicarFiltros(productosBase);
    }

    private List<Producto> aplicarFiltros(List<Producto> in) {
        List<Producto> out = new ArrayList<>();
        String marcaNombre = nombreMarcaSeleccionada();
        for (Producto p : in) {
            if (marcaNombre != null && !marcaNombre.equalsIgnoreCase(p.getMarca())) continue;
            if (precioMin != null && p.getPrecio() != null && p.getPrecio().compareTo(precioMin) < 0) continue;
            if (precioMax != null && p.getPrecio() != null && p.getPrecio().compareTo(precioMax) > 0) continue;
            out.add(p);
        }
        return out;
    }

    private String nombreMarcaSeleccionada() {
        if (marcaSeleccionada == null) return null;
        for (Marca m : catalogo.listarMarcas()) {
            if (m.getId() != null && m.getId().intValue() == marcaSeleccionada) return m.getNombre();
        }
        return null;
    }

    public List<GrupoMenu> getGruposDelDepartamento() {
        return catalogo.listarGruposPorDepartamento(departamentoSeleccionado);
    }

    public List<Categoria> getCategoriasDelGrupo() {
        return catalogo.listarCategoriasPorGrupo(grupoSeleccionado);
    }

    public List<Marca> getMarcasDisponibles() {
        Map<Long, Marca> uniq = new LinkedHashMap<>();
        for (Marca m : catalogo.listarMarcas()) {
            if (m.getId() != null) uniq.putIfAbsent(m.getId(), m);
        }
        List<Marca> visibles = new ArrayList<>();
        for (Producto p : productosBase) {
            if (p.getMarca() == null || p.getMarca().isBlank()) continue;
            for (Marca m : uniq.values()) {
                if (p.getMarca().equalsIgnoreCase(m.getNombre()) && !visibles.contains(m)) {
                    visibles.add(m);
                    break;
                }
            }
        }
        return visibles;
    }

    public String getNombreDepartamento() {
        if (departamentoSeleccionado == null) return null;
        for (DepartamentoMenu dm : catalogo.listarMenu()) {
            if (dm.getId() != null && dm.getId().intValue() == departamentoSeleccionado) return dm.getNombre();
        }
        return null;
    }

    public String getNombreGrupo() {
        if (grupoSeleccionado == null || departamentoSeleccionado == null) return null;
        for (GrupoMenu g : catalogo.listarGruposPorDepartamento(departamentoSeleccionado)) {
            if (g.getId() != null && g.getId().intValue() == grupoSeleccionado) return g.getNombre();
        }
        return null;
    }

    private Integer parseInt(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    private BigDecimal parseBigDecimal(String s) {
        if (s == null || s.isBlank()) return null;
        try { return new BigDecimal(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    public List<Producto>    getProductos()                { return productos; }
    public List<Categoria>   getCategorias()               { return catalogo.listarCategorias(); }
    public Integer getDepartamentoSeleccionado()           { return departamentoSeleccionado; }
    public Integer getGrupoSeleccionado()                  { return grupoSeleccionado; }
    public Integer getCategoriaSeleccionada()              { return categoriaSeleccionada; }
    public Integer getMarcaSeleccionada()                  { return marcaSeleccionada; }
    public BigDecimal getPrecioMin()                       { return precioMin; }
    public BigDecimal getPrecioMax()                       { return precioMax; }
    public String  getTextoBusqueda()                      { return textoBusqueda; }
    public boolean isSoloOfertas()                         { return soloOfertas; }
}
