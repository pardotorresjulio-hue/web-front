package pe.tiendavega.front.client;

public final class BackendConfig {

    private BackendConfig() {}

    public static final String BASE_URL   = "http://40.70.21.87:8080/web-back/api/v1";
    public static final String DB_TEST    = BASE_URL + "/db/test";
    public static final String PRODUCTOS  = BASE_URL + "/productos";
    public static final String CATEGORIAS = BASE_URL + "/categorias";
    public static final String OFERTAS    = BASE_URL + "/ofertas";
}