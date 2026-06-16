package cr.ac.una.spotify.domain;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "Cancion")
public class Cancion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cancion")
    private Integer idCancion;

    private String titulo;
    private Double duracion;

    @Column(name = "deezer_id")
    private Long deezerId;

    @Column(name = "preview_url")
    private String previewUrl;

    @Column(name = "portada_url")
    private String portadaUrl;

    public Integer getIdCancion() {
        return idCancion;
    }

    public void setIdCancion(Integer idCancion) {
        this.idCancion = idCancion;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Double getDuracion() {
        return duracion;
    }

    public void setDuracion(Double duracion) {
        this.duracion = duracion;
    }

    public Long getDeezerId() {
        return deezerId;
    }

    public void setDeezerId(Long deezerId) {
        this.deezerId = deezerId;
    }

    public String getPreviewUrl() {
        return previewUrl;
    }

    public void setPreviewUrl(String previewUrl) {
        this.previewUrl = previewUrl;
    }

    public String getPortadaUrl() {
        return portadaUrl;
    }

    public void setPortadaUrl(String portadaUrl) {
        this.portadaUrl = portadaUrl;
    }

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "cancion_artista",
            joinColumns = @JoinColumn(name = "id_cancion"),
            inverseJoinColumns = @JoinColumn(name = "id_artista")
    )
    private List<Artista> artistas;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "cancion_genero",
            joinColumns = @JoinColumn(name = "id_cancion"),
            inverseJoinColumns = @JoinColumn(name = "id_genero")
    )
    private List<Genero> generos;

    public Cancion() {
    }

    public List<Artista> getArtistas() {
        return artistas;
    }

    public void setArtistas(List<Artista> artistas) {
        this.artistas = artistas;
    }

    public List<Genero> getGeneros() {
        return generos;
    }

    public void setGeneros(List<Genero> generos) {
        this.generos = generos;
    }

    public String getDuracionFormateada() {
        if (duracion == null) {
            return "0:00";
        }
        int mins = duracion.intValue() / 60;
        int segs = duracion.intValue() % 60;
        return String.format("%d:%02d", mins, segs);
    }
}