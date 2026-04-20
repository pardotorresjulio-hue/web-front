package pe.tiendavega.front.service;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import pe.tiendavega.front.model.Banner;
import pe.tiendavega.front.model.Beneficio;
import pe.tiendavega.front.model.Categoria;
import pe.tiendavega.front.model.Producto;
import pe.tiendavega.front.model.Tienda;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CatalogoService implements Serializable {

    private final List<String>    promosTop      = new ArrayList<>();
    private final List<Banner>    banners        = new ArrayList<>();
    private final List<Categoria> categorias     = new ArrayList<>();
    private final List<Beneficio> beneficios     = new ArrayList<>();
    private final List<Tienda>    tiendas        = new ArrayList<>();
    private final List<Producto>  productos      = new ArrayList<>();

    @PostConstruct
    public void init() {
        cargarPromos();
        cargarBanners();
        cargarCategorias();
        cargarBeneficios();
        cargarTiendas();
        cargarProductos();
    }

    private void cargarPromos() {
        promosTop.add("Recojo GRATIS en cualquiera de nuestras tiendas");
        promosTop.add("Hasta 40% OFF en ofertas seleccionadas");
        promosTop.add("Atencion al cliente de 7am a 11pm");
    }

    private void cargarBanners() {
        banners.add(new Banner(
            "Ahorra hasta 40% en Abarrotes",
            "Ofertas al por mayor en tus marcas favoritas. Recojo gratis en nuestras tiendas.",
            "Semana OFF",
            "Ver ofertas",
            "catalogo.xhtml?ofertas=1",
            "linear-gradient(135deg, #0D3B50 0%, #1DA1A1 100%)",
            "#FFFFFF"
        ));
    }

    private void cargarCategorias() {
        categorias.add(new Categoria(1L, "Abarrotes",         "abarrotes", "icon-abarrotes", "#FFE5E8"));
        categorias.add(new Categoria(2L, "Desayuno",          "desayuno",  "icon-desayuno",  "#FFF3D6"));
        categorias.add(new Categoria(3L, "Bebidas",           "bebidas",   "icon-bebidas",   "#D6F5FF"));
        categorias.add(new Categoria(4L, "Limpieza",          "limpieza",  "icon-limpieza",  "#E7F0FF"));
        categorias.add(new Categoria(5L, "Mascotas",          "mascotas",  "icon-mascotas",  "#F1E7FF"));
        categorias.add(new Categoria(6L, "Cuidado Personal",  "cuidado",   "icon-cuidado",   "#FFE7F0"));
        categorias.add(new Categoria(7L, "Bebes",             "bebes",     "icon-bebes",     "#E6FFEE"));
        categorias.add(new Categoria(8L, "Electro & Hogar",   "electro",   "icon-electro",   "#FFF2E0"));
    }

    private void cargarBeneficios() {
        beneficios.add(new Beneficio("Recojo gratis",    "En cualquiera de nuestras tiendas.",    "truck"));
        beneficios.add(new Beneficio("Ofertas diarias",  "Precios al por mayor, todos los dias.", "tag"));
        beneficios.add(new Beneficio("Atencion 24/7",    "Te respondemos en minutos.",            "support"));
        beneficios.add(new Beneficio("Pagos protegidos", "Tarjeta, Yape, Plin y mas.",            "shield"));
    }

    private void cargarTiendas() {
        tiendas.add(new Tienda(1L, "JakartaMarket Ate",        "Av. La Estrella 286",           "Ate",                    "Lun-Dom 7:00 - 22:00"));
        tiendas.add(new Tienda(2L, "JakartaMarket Chorrillos", "Jr. Genaro Numa Llona 200",     "Chorrillos",             "Lun-Dom 7:00 - 22:00"));
        tiendas.add(new Tienda(3L, "JakartaMarket San Juan",   "Av. Los Heroes 890",            "San Juan de Miraflores", "Lun-Dom 7:00 - 22:00"));
        tiendas.add(new Tienda(4L, "JakartaMarket Centro",     "Av. Abancay 545",               "Cercado de Lima",        "Lun-Dom 7:00 - 22:00"));
    }

    private void cargarProductos() {
        long id = 1;

        // Abarrotes
        productos.add(p(id++, "Arroz Extra Superior Costeño 5kg",   "Costeño",     "#FFE5E8", "24.90", "29.90", "Bolsa 5 kg",     "abarrotes", true,  "Arroz Extra Superior Costeño 5kg.webp"));
        productos.add(p(id++, "Aceite Vegetal Primor 1L",           "Primor",      "#FFF3D6", "8.90",  "10.50", "Botella 1 L",    "abarrotes", true,  "Aceite Vegetal Primor 1L.webp"));
        productos.add(p(id++, "Azucar Rubia Cartavio 1kg",          "Cartavio",    "#FFFAF0", "4.70",  null,    "Bolsa 1 kg",     "abarrotes", false, "Azucar Rubia Cartavio 1kg.webp"));
        productos.add(p(id++, "Fideos Tallarin Don Vittorio 500g",  "Don Vittorio","#FFE5E8", "3.90",  "4.50",  "Paquete 500 g",  "abarrotes", true,  "Fideos Tallarin Don Vittorio 500g.webp"));
        productos.add(p(id++, "Atun Real Filete 170g",              "Real",        "#D6F5FF", "5.90",  "7.20",  "Lata 170 g",     "abarrotes", true,  "Atun Real Filete 170g.webp"));
        productos.add(p(id++, "Menestra Lentejas 500g",             "La Preferida","#F1E7FF", "6.50",  null,    "Bolsa 500 g",    "abarrotes", false, "Menestra Lentejas 500g.webp"));

        // Desayuno
        productos.add(p(id++, "Leche Evaporada Gloria 400g",        "Gloria",      "#FFF3D6", "4.30",  "4.90",  "Lata 400 g",     "desayuno",  true,  "Leche Evaporada Gloria 400g.webp"));
        productos.add(p(id++, "Avena Instantanea Quaker 170g",      "Quaker",      "#E6FFEE", "3.50",  null,    "Bolsa 170 g",    "desayuno",  false, "Avena Instantanea Quaker 170g.webp"));
        productos.add(p(id++, "Pan de Molde Bimbo Integral",        "Bimbo",       "#FFE7F0", "7.90",  "8.90",  "Bolsa 520 g",    "desayuno",  true,  "Pan de Molde Bimbo Integral.webp"));
        productos.add(p(id++, "Mantequilla Laive 200g",             "Laive",       "#FFFAF0", "9.50",  null,    "Pote 200 g",     "desayuno",  false, "Mantequilla Laive 200g.webp"));
        productos.add(p(id++, "Mermelada de Fresa Gloria 320g",     "Gloria",      "#FFE5E8", "8.90",  "9.90",  "Frasco 320 g",   "desayuno",  true,  "Mermelada de Fresa Gloria 320g.webp"));
        productos.add(p(id++, "Cafe Altomayo Clasico 190g",         "Altomayo",    "#FFF2E0", "17.50", null,    "Frasco 190 g",   "desayuno",  false, "Cafe Altomayo Clasico 190g.webp"));

        // Bebidas
        productos.add(p(id++, "Inca Kola 3L Descartable",           "Inca Kola",   "#FFF3D6", "10.90", "12.50", "Botella 3 L",    "bebidas",   true,  "Inca Kola 3L Descartable.webp"));
        productos.add(p(id++, "Coca Cola Sin Azucar 2.25L",         "Coca Cola",   "#FFE5E8", "9.90",  null,    "Botella 2.25 L", "bebidas",   false, "Coca Cola Sin Azucar 2.25L.webp"));
        productos.add(p(id++, "Agua Cielo Sin Gas 2.5L",            "Cielo",       "#D6F5FF", "4.50",  null,    "Botella 2.5 L",  "bebidas",   false, "Agua Cielo Sin Gas 2.5L.webp"));
        productos.add(p(id++, "Cerveza Pilsen Callao 355ml x6",     "Pilsen",      "#FFF2E0", "27.90", "32.50", "Pack x6",        "bebidas",   true,  "Cerveza Pilsen Callao 355ml x6.webp"));
        productos.add(p(id++, "Jugo Frugos Durazno 1L",             "Frugos",      "#FFE7F0", "5.90",  "6.50",  "Caja 1 L",       "bebidas",   true,  "Jugo Frugos Durazno 1L.webp"));
        productos.add(p(id++, "Gaseosa Kola Real 3L",               "Kola Real",   "#FFF3D6", "6.90",  null,    "Botella 3 L",    "bebidas",   false, "Gaseosa Kola Real 3L.webp"));

        // Limpieza
        productos.add(p(id++, "Detergente Ariel Doble Poder 4kg",   "Ariel",       "#E7F0FF", "39.90", "46.90", "Bolsa 4 kg",     "limpieza",  true,  "Detergente Ariel Doble Poder 4kg.webp"));
        productos.add(p(id++, "Suavizante Suavitel 3L",             "Suavitel",    "#F1E7FF", "17.90", "21.50", "Bidon 3 L",      "limpieza",  true,  "Suavizante Suavitel 3L.webp"));
        productos.add(p(id++, "Lavavajillas Sapolio Limon 1.3kg",   "Sapolio",     "#E6FFEE", "9.90",  null,    "Pote 1.3 kg",    "limpieza",  false, "Lavavajillas Sapolio Limon 1.3kg.webp"));
        productos.add(p(id++, "Papel Higienico Elite Mega x24",     "Elite",       "#FFE5E8", "32.90", "38.90", "Paquete x24",    "limpieza",  true,  "Papel Higienico Elite Mega x24.webp"));
        productos.add(p(id++, "Desinfectante Pinesol 1.8L",         "Pinesol",     "#E7F0FF", "19.90", null,    "Botella 1.8 L",  "limpieza",  false, "Desinfectante Pinesol 1.8L.webp"));
        productos.add(p(id++, "Lejia Clorox Original 2L",           "Clorox",      "#D6F5FF", "9.50",  null,    "Botella 2 L",    "limpieza",  false, "Lejia Clorox Original 2L.webp"));

        // Mascotas
        productos.add(p(id++, "Ricocan Adulto 15kg",                "Ricocan",     "#FFF2E0", "99.90", "119.90","Saco 15 kg",     "mascotas",  true,  "Ricocan Adulto 15kg.webp"));
        productos.add(p(id++, "Whiskas Carne 1.5kg",                "Whiskas",     "#FFE5E8", "27.50", "31.90", "Bolsa 1.5 kg",   "mascotas",  true,  "Whiskas Carne 1.5kg.webp"));
        productos.add(p(id++, "Arena Sanitaria Sanicat 8kg",        "Sanicat",     "#FFFAF0", "34.90", null,    "Saco 8 kg",      "mascotas",  false, "Arena Sanitaria Sanicat 8kg.webp"));
        productos.add(p(id++, "Snack Pedigree Jumbone Mediano",     "Pedigree",    "#FFF3D6", "5.90",  null,    "Unidad",         "mascotas",  false, "Snack Pedigree Jumbone Mediano.webp"));
        productos.add(p(id++, "Dog Chow Adulto 20kg",               "Dog Chow",    "#E6FFEE", "159.90","189.90","Saco 20 kg",     "mascotas",  true,  "Dog Chow Adulto 20kg.webp"));
        productos.add(p(id++, "Collar Antipulgas Seresto Perro",    "Seresto",     "#E7F0FF", "199.00",null,    "Unidad",         "mascotas",  false, "Collar Antipulgas Seresto Perro.webp"));
    }

    private Producto p(long id, String nombre, String marca, String color,
                       String precio, String precioAntes, String unidad,
                       String categoria, boolean oferta, String imagen) {
        Producto prod = new Producto(id, nombre, marca, color,
            new BigDecimal(precio),
            precioAntes == null ? null : new BigDecimal(precioAntes),
            unidad, categoria, oferta, oferta);
        prod.setImagen(imagen);
        return prod;
    }

    public List<String>    listarPromosTop()    { return promosTop; }
    public List<Banner>    listarBanners()      { return banners; }
    public List<Categoria> listarCategorias()   { return categorias; }
    public List<Beneficio> listarBeneficios()   { return beneficios; }
    public List<Tienda>    listarTiendas()      { return tiendas; }
    public List<Producto>  listarTodos()        { return productos; }

    public List<Producto> listarOfertas() {
        return productos.stream().filter(Producto::isOferta).limit(8).toList();
    }

    public List<Producto> listarPorCategoria(String slug, int limite) {
        return productos.stream()
                .filter(prod -> slug.equals(prod.getCategoria()))
                .limit(limite)
                .toList();
    }

    public List<Producto> buscar(String termino) {
        String termino_lower = termino.toLowerCase();
        return productos.stream()
                .filter(prod ->
                    prod.getNombre().toLowerCase().contains(termino_lower) ||
                    prod.getMarca().toLowerCase().contains(termino_lower) ||
                    prod.getCategoria().toLowerCase().contains(termino_lower)
                )
                .toList();
    }

    public Optional<Producto> buscarPorId(Long id) {
        return productos.stream().filter(prod -> prod.getId().equals(id)).findFirst();
    }
}
