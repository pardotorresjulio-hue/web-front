package pe.tiendavega.front.service;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import pe.tiendavega.front.client.BackendClient;
import pe.tiendavega.front.client.BackendConfig;
import pe.tiendavega.front.client.dto.CategoriaApi;
import pe.tiendavega.front.client.dto.DepartamentoApi;
import pe.tiendavega.front.client.dto.GrupoApi;
import pe.tiendavega.front.client.dto.MarcaApi;
import pe.tiendavega.front.client.dto.ProductoApi;
import pe.tiendavega.front.client.dto.TiendaApi;
import pe.tiendavega.front.model.Banner;
import pe.tiendavega.front.model.Beneficio;
import pe.tiendavega.front.model.Categoria;
import pe.tiendavega.front.model.DepartamentoMenu;
import pe.tiendavega.front.model.GrupoMenu;
import pe.tiendavega.front.model.Marca;
import pe.tiendavega.front.model.Producto;
import pe.tiendavega.front.model.Tienda;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CatalogoService implements Serializable {

    @Inject
    private BackendClient backend;

    private final List<String>    promosTop   = new ArrayList<>();
    private final List<Banner>    banners     = new ArrayList<>();
    private final List<Beneficio> beneficios  = new ArrayList<>();

    private List<Tienda>        tiendas       = new ArrayList<>();
    private List<Categoria>     departamentos = new ArrayList<>();
    private List<DepartamentoMenu> menu       = new ArrayList<>();
    private List<Marca>         marcas        = new ArrayList<>();

    @PostConstruct
    public void init() {
        cargarPromos();
        cargarBanners();
        cargarBeneficios();
        cargarTiendasDesdeApi();
        cargarDepartamentosDesdeApi();
        cargarMenuDesdeApi();
        cargarMarcasDesdeApi();
    }

    private void cargarPromos() {
        promosTop.add("Recojo GRATIS en cualquiera de nuestras tiendas");
        promosTop.add("Hasta 40% OFF en ofertas seleccionadas");
        promosTop.add("Atencion al cliente de 7am a 11pm");
    }

    private void cargarBanners() {
        banners.add(new Banner(
            "Ahorra hasta 40% en Abarrotes",
            "Ofertas al por mayor en tus marcas favoritas. Recojo gratis en nuestras tiendas.",
            "Semana OFF",
            "Ver ofertas",
            "catalogo.xhtml?ofertas=1",
            "linear-gradient(135deg, #0D3B50 0%, #1DA1A1 100%)",
            "#FFFFFF"
        ));
    }

    private void cargarBeneficios() {
        beneficios.add(new Beneficio("Recojo gratis",    "En cualquiera de nuestras tiendas.",    "truck"));
        beneficios.add(new Beneficio("Ofertas diarias",  "Precios al por mayor, todos los dias.", "tag"));
        beneficios.add(new Beneficio("Atencion 24/7",    "Te respondemos en minutos.",            "support"));
        beneficios.add(new Beneficio("Pagos protegidos", "Tarjeta, Yape, Plin y mas.",            "shield"));
    }

    private void cargarTiendasDesdeApi() {
        List<Tienda> result = new ArrayList<>();
        for (TiendaApi t : backend.listarTiendas()) {
            Tienda tt = new Tienda(
                    t.getId() == null ? null : t.getId().longValue(),
                    t.getNombre(),
                    t.getDireccion(),
                    t.getUbigeoNombre(),
                    t.getHorario()
            );
            tt.setImagenUrl(t.getImagenUrl());
            result.add(tt);
        }
        tiendas = result;
    }

    private void cargarDepartamentosDesdeApi() {
        List<DepartamentoApi> api = backend.listarDepartamentos();
        List<Categoria> result = new ArrayList<>();
        for (DepartamentoApi d : api) {
            Categoria c = new Categoria();
            c.setId(d.getId() == null ? null : d.getId().longValue());
            c.setNombre(d.getNombre());
            c.setSlug(d.getId() == null ? null : String.valueOf(d.getId()));
            result.add(c);
        }
        departamentos = result;
    }

    private void cargarMenuDesdeApi() {
        List<DepartamentoMenu> result = new ArrayList<>();
        for (DepartamentoApi d : backend.listarDepartamentos()) {
            if (d.getId() == null) continue;
            DepartamentoMenu dm = new DepartamentoMenu(d.getId().longValue(), d.getNombre());
            List<GrupoMenu> grupos = new ArrayList<>();
            for (GrupoApi g : backend.listarGruposPorDepartamento(d.getId())) {
                if (g.getId() == null) continue;
                grupos.add(new GrupoMenu(g.getId().longValue(), g.getNombre(), d.getId().longValue()));
            }
            dm.setGrupos(grupos);
            result.add(dm);
        }
        menu = result;
    }

    private void cargarMarcasDesdeApi() {
        List<Marca> result = new ArrayList<>();
        for (MarcaApi m : backend.listarMarcas()) {
            if (m.getId() == null) continue;
            result.add(new Marca(m.getId().longValue(), m.getNombre()));
        }
        marcas = result;
    }

    public List<String>             listarPromosTop()         { return promosTop; }
    public List<Banner>             listarBanners()           { return banners; }
    public List<Beneficio>          listarBeneficios()        { return beneficios; }

    // Las siguientes listas se cargan en @PostConstruct, pero si el backend
    // aun no respondia en ese momento (p.ej. el front arranco antes que la API)
    // quedarian vacias para siempre. Por eso se recargan perezosamente al
    // primer acceso si estan vacias: el catalogo se auto-repara.
    public List<Categoria> listarCategorias() {
        if (departamentos.isEmpty()) cargarDepartamentosDesdeApi();
        return departamentos;
    }

    public List<DepartamentoMenu> listarMenu() {
        if (menu.isEmpty()) cargarMenuDesdeApi();
        return menu;
    }

    public List<Tienda> listarTiendas() {
        if (tiendas.isEmpty()) cargarTiendasDesdeApi();
        return tiendas;
    }

    public List<Marca> listarMarcas() {
        if (marcas.isEmpty()) cargarMarcasDesdeApi();
        return marcas;
    }

    public Tienda buscarTienda(Long id) {
        if (id == null) return null;
        for (Tienda t : tiendas) if (id.equals(t.getId())) return t;
        return null;
    }

    public List<GrupoMenu> listarGruposPorDepartamento(Integer departamentoId) {
        if (departamentoId == null) return List.of();
        long target = departamentoId.longValue();
        for (DepartamentoMenu dm : menu) {
            if (dm.getId() != null && dm.getId() == target) {
                return dm.getGrupos();
            }
        }
        return List.of();
    }

    public List<Categoria> listarCategoriasPorGrupo(Integer grupoId) {
        if (grupoId == null) return List.of();
        List<Categoria> result = new ArrayList<>();
        for (CategoriaApi c : backend.listarCategoriasPorGrupo(grupoId)) {
            Categoria cat = new Categoria();
            cat.setId(c.getId() == null ? null : c.getId().longValue());
            cat.setNombre(c.getNombre());
            cat.setSlug(c.getId() == null ? null : String.valueOf(c.getId()));
            result.add(cat);
        }
        return result;
    }

    public List<Producto> listarPorDepartamento(Integer departamentoId, Integer tiendaId, int limite) {
        if (departamentoId == null) return List.of();
        return toProductos(backend.listarProductosPorDepartamento(departamentoId, tiendaId), limite);
    }

    public List<Producto> listarPorCategoria(Integer categoriaId, Integer tiendaId, int limite) {
        if (categoriaId == null) return List.of();
        return toProductos(backend.listarProductosPorCategoria(categoriaId, tiendaId), limite);
    }

    public List<Producto> listarPorGrupo(Integer grupoId, Integer tiendaId, int limite) {
        if (grupoId == null) return List.of();
        return toProductos(backend.listarProductosPorGrupo(grupoId, tiendaId), limite);
    }

    public List<Producto> listarOfertas(Integer tiendaId) {
        return toProductos(backend.listarProductosOfertas(tiendaId), Integer.MAX_VALUE);
    }

    public List<Producto> listarTodos(Integer tiendaId) {
        return toProductos(backend.listarProductosTodos(tiendaId), Integer.MAX_VALUE);
    }

    public List<Producto> listarOfertas() {
        return listarOfertas(null);
    }

    public List<Producto> buscar(String termino, Integer tiendaId) {
        if (termino == null || termino.isBlank()) return List.of();
        String q = termino.toLowerCase();
        List<Producto> all = new ArrayList<>();
        for (Categoria d : departamentos) {
            if (d.getId() == null) continue;
            List<ProductoApi> api = backend.listarProductosPorDepartamento(d.getId().intValue(), tiendaId);
            for (ProductoApi p : api) {
                boolean match =
                        (p.getDescripcion() != null && p.getDescripcion().toLowerCase().contains(q)) ||
                        (p.getMarcaNombre() != null && p.getMarcaNombre().toLowerCase().contains(q));
                if (match) {
                    all.add(toProducto(p));
                }
            }
        }
        return all;
    }

    public Optional<Producto> buscarPorId(Long id, Integer tiendaId) {
        if (id == null) return Optional.empty();
        for (Categoria d : departamentos) {
            if (d.getId() == null) continue;
            for (ProductoApi p : backend.listarProductosPorDepartamento(d.getId().intValue(), tiendaId)) {
                if (p.getId() != null && p.getId().longValue() == id) {
                    return Optional.of(toProducto(p));
                }
            }
        }
        return Optional.empty();
    }

    private List<Producto> toProductos(List<ProductoApi> api, int limite) {
        List<Producto> out = new ArrayList<>();
        int i = 0;
        for (ProductoApi p : api) {
            if (i++ >= limite) break;
            out.add(toProducto(p));
        }
        return out;
    }

    private String buildImagenUrl(String filename) {
        if (filename == null || filename.isBlank()) return null;
        StringBuilder encoded = new StringBuilder(filename.length() + 8);
        for (int i = 0; i < filename.length(); i++) {
            char c = filename.charAt(i);
            if (c == ' ') {
                encoded.append("%20");
            } else {
                encoded.append(c);
            }
        }
        return BackendConfig.IMAGE_URL_BASE + encoded.toString();
    }

    private Producto toProducto(ProductoApi api) {
        Producto p = new Producto();
        p.setId(api.getId() == null ? null : api.getId().longValue());
        p.setNombre(api.getDescripcion());
        p.setMarca(api.getMarcaNombre() == null ? "" : api.getMarcaNombre());
        p.setImagen(buildImagenUrl(api.getImagenUrl()));
        p.setColorPlaceholder(
                api.getColorPlaceholder() != null && !api.getColorPlaceholder().isBlank()
                        ? api.getColorPlaceholder()
                        : "#F4F6F8");
        p.setPrecio(api.getPrecioOnline() == null ? BigDecimal.ZERO : api.getPrecioOnline());
        p.setPrecioAntes(api.getPrecioLista());
        p.setUnidad(api.getUnidad() == null ? "" : api.getUnidad());
        p.setCategoria(api.getCategoriaID() == null ? null : String.valueOf(api.getCategoriaID()));
        p.setOferta(Boolean.TRUE.equals(api.getOferta()));
        p.setDestacado(Boolean.TRUE.equals(api.getDestacado()));
        p.setStock(api.getStock() == null ? 0 : api.getStock());
        return p;
    }
}
