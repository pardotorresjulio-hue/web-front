package pe.tiendavega.front.bean;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pe.tiendavega.front.model.Categoria;
import pe.tiendavega.front.model.DepartamentoMenu;
import pe.tiendavega.front.service.CatalogoService;

import java.io.Serializable;
import java.util.List;

@Named
@ApplicationScoped
public class LayoutBean implements Serializable {

    @Inject
    private CatalogoService catalogo;

    public List<String>           getPromosTop()     { return catalogo.listarPromosTop(); }
    public List<Categoria>        getCategorias()    { return catalogo.listarCategorias(); }
    public List<DepartamentoMenu> getMenu()          { return catalogo.listarMenu(); }
}
