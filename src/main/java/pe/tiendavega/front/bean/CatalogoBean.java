package pe.tiendavega.front.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pe.tiendavega.front.model.Categoria;
import pe.tiendavega.front.model.Producto;
import pe.tiendavega.front.service.CatalogoService;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Named
@ViewScoped
public class CatalogoBean implements Serializable {

    @Inject
    private CatalogoService catalogo;

    private String categoriaSeleccionada;
    private String textoBusqueda;
    private List<Producto> productos;

    @PostConstruct
    public void init() {
        // Capturar parámetros de la URL
        Map<String, String> params = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestParameterMap();
        categoriaSeleccionada = params.get("cat");
        textoBusqueda = params.get("q");

        // Filtrar productos
        if (textoBusqueda != null && !textoBusqueda.trim().isEmpty()) {
            // Si hay búsqueda, usar búsqueda global
            productos = catalogo.buscar(textoBusqueda.trim());
        } else if (categoriaSeleccionada != null && !categoriaSeleccionada.isEmpty()) {
            // Si hay categoría, filtrar por categoría
            productos = catalogo.listarPorCategoria(categoriaSeleccionada, Integer.MAX_VALUE);
        } else {
            // Si no hay filtro, mostrar todos
            productos = catalogo.listarTodos();
        }
    }

    public List<Producto>  getProductos()                { return productos; }
    public List<Categoria> getCategorias()               { return catalogo.listarCategorias(); }
    public String getCategoriaSeleccionada()             { return categoriaSeleccionada; }
    public String getTextoBusqueda()                     { return textoBusqueda; }
}




