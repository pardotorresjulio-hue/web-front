package pe.tiendavega.front.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pe.tiendavega.front.client.BackendClient;
import pe.tiendavega.front.client.dto.TiendaApi;

import java.io.Serializable;
import java.util.List;

/**
 * Expone la lista de tiendas para la pagina publica /tiendas.xhtml y
 * tambien el tab Tiendas del panel admin. Trae data del endpoint
 * /api/v1/tienda/listado incluyendo imagen_url.
 */
@Named
@ViewScoped
public class TiendasBean implements Serializable {

    @Inject
    private BackendClient backend;

    private List<TiendaApi> tiendas;

    @PostConstruct
    public void init() {
        tiendas = backend.listarTiendas();
    }

    public List<TiendaApi> getTiendas() {
        return tiendas;
    }
}
