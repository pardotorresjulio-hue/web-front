package pe.tiendavega.front.model;

import java.io.Serializable;

public class Banner implements Serializable {

    private String titulo;
    private String subtitulo;
    private String badge;
    private String cta;
    private String url;
    private String colorFondo;
    private String colorTexto;

    public Banner() {}

    public Banner(String titulo, String subtitulo, String badge, String cta, String url,
                  String colorFondo, String colorTexto) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.badge = badge;
        this.cta = cta;
        this.url = url;
        this.colorFondo = colorFondo;
        this.colorTexto = colorTexto;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getSubtitulo() { return subtitulo; }
    public void setSubtitulo(String subtitulo) { this.subtitulo = subtitulo; }
    public String getBadge() { return badge; }
    public void setBadge(String badge) { this.badge = badge; }
    public String getCta() { return cta; }
    public void setCta(String cta) { this.cta = cta; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getColorFondo() { return colorFondo; }
    public void setColorFondo(String colorFondo) { this.colorFondo = colorFondo; }
    public String getColorTexto() { return colorTexto; }
    public void setColorTexto(String colorTexto) { this.colorTexto = colorTexto; }
}