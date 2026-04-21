package pe.tiendavega.front.bean;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import pe.tiendavega.front.model.Tienda;
import pe.tiendavega.front.service.CatalogoService;

import java.io.Serializable;
import java.util.List;

@Named
@SessionScoped
public class DeliveryBean implements Serializable {

    @Inject
    private CatalogoService catalogo;

    private Long tiendaId;

    @PostConstruct
    public void init() {
        List<Tienda> tiendas = catalogo.listarTiendas();
        if (!tiendas.isEmpty()) tiendaId = tiendas.get(0).getId();
    }

    public String getResumenUbicacion() {
        return catalogo.listarTiendas().stream()
                .filter(t -> t.getId().equals(tiendaId))
                .findFirst()
                .map(Tienda::getNombre)
                .orElse("Elige tu tienda");
    }

    public Tienda getTiendaActual() {
        return catalogo.buscarTienda(tiendaId);
    }

    public Integer getTiendaIdInt() {
        return tiendaId == null ? null : tiendaId.intValue();
    }

    public List<Tienda> getTiendas() { return catalogo.listarTiendas(); }

    public Long getTiendaId()         { return tiendaId; }
    public void setTiendaId(Long id)  { this.tiendaId = id; }

    public String confirmar() {
        return "/index.xhtml?faces-redirect=true";
    }
}
