package pe.tiendavega.front.client;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import pe.tiendavega.front.client.dto.CategoriaApi;
import pe.tiendavega.front.client.dto.CrearPedidoInput;
import pe.tiendavega.front.client.dto.DepartamentoApi;
import pe.tiendavega.front.client.dto.GrupoApi;
import pe.tiendavega.front.client.dto.MarcaApi;
import pe.tiendavega.front.client.dto.PedidoApi;
import pe.tiendavega.front.client.dto.ProductoApi;
import pe.tiendavega.front.client.dto.TiendaApi;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class BackendClient {

    private static final Logger LOG = Logger.getLogger(BackendClient.class.getName());

    private HttpClient http;
    private Jsonb jsonb;

    @PostConstruct
    public void init() {
        http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        jsonb = JsonbBuilder.create();
    }

    @PreDestroy
    public void close() {
        try { if (jsonb != null) jsonb.close(); } catch (Exception ignore) {}
    }

    public List<DepartamentoApi> listarDepartamentos() {
        return getArray(BackendConfig.DEPARTAMENTOS, DepartamentoApi[].class);
    }

    public List<GrupoApi> listarGruposPorDepartamento(Integer departamentoId) {
        return getArray(BackendConfig.GRUPOS_POR_DEPTO + departamentoId, GrupoApi[].class);
    }

    public List<CategoriaApi> listarCategoriasPorGrupo(Integer grupoId) {
        return getArray(BackendConfig.CATEGORIAS_POR_GRUPO + grupoId, CategoriaApi[].class);
    }

    public List<MarcaApi> listarMarcas() {
        return getArray(BackendConfig.MARCAS, MarcaApi[].class);
    }

    public List<ProductoApi> listarProductosPorDepartamento(Integer departamentoId, Integer tiendaId) {
        return getArray(BackendConfig.PRODUCTOS_POR_DEPTO + departamentoId + tiendaQuery(tiendaId), ProductoApi[].class);
    }

    public List<ProductoApi> listarProductosPorCategoria(Integer categoriaId, Integer tiendaId) {
        return getArray(BackendConfig.PRODUCTOS_POR_CATEGORIA + categoriaId + tiendaQuery(tiendaId), ProductoApi[].class);
    }

    public List<ProductoApi> listarProductosPorGrupo(Integer grupoId, Integer tiendaId) {
        return getArray(BackendConfig.PRODUCTOS_POR_GRUPO + grupoId + tiendaQuery(tiendaId), ProductoApi[].class);
    }

    public List<ProductoApi> listarProductosPorCategoriaYMarca(Integer categoriaId, Integer marcaId, Integer tiendaId) {
        String url = BackendConfig.PRODUCTOS_POR_CAT_MARCA + "?categoriaID=" + categoriaId + "&marcaID=" + marcaId
                + (tiendaId == null ? "" : "&tienda=" + tiendaId);
        return getArray(url, ProductoApi[].class);
    }

    public List<ProductoApi> listarProductosOfertas(Integer tiendaId) {
        return getArray(BackendConfig.PRODUCTOS_OFERTAS + tiendaQuery(tiendaId), ProductoApi[].class);
    }

    public List<ProductoApi> listarProductosTodos(Integer tiendaId) {
        return getArray(BackendConfig.PRODUCTOS_LISTADO + tiendaQuery(tiendaId), ProductoApi[].class);
    }

    public List<TiendaApi> listarTiendas() {
        return getArray(BackendConfig.TIENDAS, TiendaApi[].class);
    }

    public PedidoApi crearPedido(CrearPedidoInput body) {
        try {
            String json = jsonb.toJson(body);
            HttpRequest req = HttpRequest.newBuilder(URI.create(BackendConfig.PEDIDO_CREAR))
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) {
                LOG.warning("POST /pedido/crear -> HTTP " + resp.statusCode() + "  body=" + resp.body());
                return null;
            }
            return jsonb.fromJson(resp.body(), PedidoApi.class);
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Fallo creando pedido", e);
            return null;
        }
    }

    private String tiendaQuery(Integer tiendaId) {
        return tiendaId == null ? "" : "?tienda=" + tiendaId;
    }

    private <T> List<T> getArray(String url, Class<T[]> arrayType) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) {
                LOG.warning("API " + url + " -> HTTP " + resp.statusCode());
                return Collections.emptyList();
            }
            String body = resp.body();
            if (body == null || body.isBlank()) return Collections.emptyList();

            T[] arr = jsonb.fromJson(body, arrayType);
            return arr == null ? Collections.emptyList() : Arrays.asList(arr);
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Fallo llamando al backend: " + url, e);
            return Collections.emptyList();
        }
    }
}
