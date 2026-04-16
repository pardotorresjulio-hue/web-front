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

    @Inject
    private CatalogoService catalogo;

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
        banners        = catalogo.listarBanners();
        accesosRapidos = catalogo.listarCategorias();
        ofertas        = catalogo.listarOfertas();
        abarrotes      = catalogo.listarPorCategoria("abarrotes", 6);
        desayuno       = catalogo.listarPorCategoria("desayuno",  6);
        bebidas        = catalogo.listarPorCategoria("bebidas",   6);
        limpieza       = catalogo.listarPorCategoria("limpieza",  6);
        mascotas       = catalogo.listarPorCategoria("mascotas",  6);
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
