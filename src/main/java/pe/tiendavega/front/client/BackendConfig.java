package pe.tiendavega.front.client;

public final class BackendConfig {

    private BackendConfig() {}

    public static final String BASE_URL = "http://localhost:8080/web-back/api/v1";

    /** URL que el navegador usa en <img src>; apunta al endpoint JAX-RS que strema la imagen. */
    public static final String IMAGE_URL_BASE = "/web-back/api/v1/producto/imagen/";

    public static final String DEPARTAMENTOS        = BASE_URL + "/departamento/listado";
    public static final String GRUPOS_POR_DEPTO     = BASE_URL + "/grupo/listadopordepar/";
    public static final String CATEGORIAS_POR_GRUPO = BASE_URL + "/categoria/listadoporgrupo/";
    public static final String MARCAS               = BASE_URL + "/marca/listado";

    public static final String PRODUCTOS_POR_DEPTO     = BASE_URL + "/producto/listadopordepar/";
    public static final String PRODUCTOS_POR_GRUPO     = BASE_URL + "/producto/listadoporgrupo/";
    public static final String PRODUCTOS_POR_CATEGORIA = BASE_URL + "/producto/listadoporcategoria/";
    public static final String PRODUCTOS_POR_CAT_MARCA = BASE_URL + "/producto/listadoporcategoriaymarca";
    public static final String PRODUCTOS_OFERTAS      = BASE_URL + "/producto/ofertas";
    public static final String PRODUCTOS_LISTADO      = BASE_URL + "/producto/listado";

    public static final String TIENDAS       = BASE_URL + "/tienda/listado";
    public static final String PEDIDO_CREAR  = BASE_URL + "/pedido/crear";
    public static final String PEDIDO_POR_ID = BASE_URL + "/pedido/";

    public static final String LOGIN                = BASE_URL + "/autorizacion/login/cliente";
    public static final String ADMIN_CREAR_PROD     = BASE_URL + "/admin/producto/crear";
    public static final String ADMIN_UPD_IMAGEN     = BASE_URL + "/admin/producto/imagen";
    public static final String ADMIN_UPD_STOCK      = BASE_URL + "/admin/inventario/stock";
    public static final String ADMIN_UPD_OFERTA     = BASE_URL + "/admin/inventario/oferta";
    public static final String ADMIN_UPLOAD_IMAGEN  = "http://localhost:8080/web-back/upload/producto-imagen";
    public static final String ADMIN_UPLOAD_TIENDA  = "http://localhost:8080/web-back/upload/tienda-imagen";
    public static final String ADMIN_CREAR_ADMIN    = BASE_URL + "/admin/cliente/admin";
    public static final String ADMIN_CREAR_TIENDA   = BASE_URL + "/admin/tienda/crear";
    public static final String ADMIN_UPD_TIENDA     = BASE_URL + "/admin/tienda/actualizar";
}
