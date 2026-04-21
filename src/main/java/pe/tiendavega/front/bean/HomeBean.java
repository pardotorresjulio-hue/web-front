package pe.tiendavega.front.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pe.tiendavega.front.model.Banner;
import pe.tiendavega.front.model.Beneficio;
import pe.tiendavega.front.model.Categoria;
import pe.tiendavega.front.model.Producto;
import pe.tiendavega.front.service.CatalogoService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class HomeBean implements Serializable {

    private static final int DEP_ABARROTES = 1;
    private static final int DEP_BEBIDAS   = 2;
    private static final int DEP_DESAYUNO  = 3;
    private static final int DEP_LIMPIEZA  = 4;
    private static final int DEP_MASCOTAS  = 6;

    @Inject
    private CatalogoService catalogo;

    @Inject
    private DeliveryBean delivery;

    private List<Banner>    banners;
    private List<Categoria> accesosRapidos;
    private List<Producto>  ofertas;
    private List<Producto>  abarrotes;
    private List<Producto>  desayuno;
    private List<Producto>  bebidas;
    private List<Producto>  limpieza;
    private List<Producto>  mascotas;
    private List<Beneficio> beneficios;

    @PostConstruct
    public void init() {
        Integer tid    = delivery.getTiendaIdInt();
        banners        = catalogo.listarBanners();
        accesosRapidos = catalogo.listarCategorias();
        ofertas        = catalogo.listarOfertas();
        abarrotes      = catalogo.listarPorDepartamento(DEP_ABARROTES, tid, 6);
        desayuno       = catalogo.listarPorDepartamento(DEP_DESAYUNO,  tid, 6);
        bebidas        = catalogo.listarPorDepartamento(DEP_BEBIDAS,   tid, 6);
        limpieza       = catalogo.listarPorDepartamento(DEP_LIMPIEZA,  tid, 6);
        mascotas       = catalogo.listarPorDepartamento(DEP_MASCOTAS,  tid, 6);
        beneficios     = catalogo.listarBeneficios();
    }

    public List<Banner>    getBanners()        { return banners; }
    public List<Categoria> getAccesosRapidos() { return accesosRapidos; }
    public List<Producto>  getOfertas()        { return ofertas; }
    public List<Producto>  getAbarrotes()      { return abarrotes; }
    public List<Producto>  getDesayuno()       { return desayuno; }
    public List<Producto>  getBebidas()        { return bebidas; }
    public List<Producto>  getLimpieza()       { return limpieza; }
    public List<Producto>  getMascotas()       { return mascotas; }
    public List<Beneficio> getBeneficios()     { return beneficios; }
}
