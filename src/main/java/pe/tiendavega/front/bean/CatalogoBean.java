package pe.tiendavega.front.bean;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pe.tiendavega.front.model.Categoria;
import pe.tiendavega.front.model.Producto;
import pe.tiendavega.front.service.CatalogoService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class CatalogoBean implements Serializable {

    @Inject
    private CatalogoService catalogo;

    public List<Producto>  getProductos()   { return catalogo.listarTodos(); }
    public List<Categoria> getCategorias()  { return catalogo.listarCategorias(); }
    public List<Producto>  getOfertas()     { return catalogo.listarOfertas(); }
}
