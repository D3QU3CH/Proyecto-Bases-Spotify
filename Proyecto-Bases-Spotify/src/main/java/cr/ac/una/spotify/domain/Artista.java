package cr.ac.una.spotify.domain;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "Artista")
public class Artista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_artista")
    private Integer idArtista;

    private String nombre;
    private String pais;

    public Integer getIdArtista() {
        return idArtista;
    }

    public void setIdArtista(Integer idArtista) {
        this.idArtista = idArtista;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "artista_colaboracion",
            joinColumns = @JoinColumn(name = "id_artista"),
            inverseJoinColumns = @JoinColumn(name = "id_colaborador")
    )
    private List<Artista> colaboradores;

    public List<Artista> getColaboradores() {
        return colaboradores;
    }

    public void setColaboradores(List<Artista> colaboradores) {
        this.colaboradores = colaboradores;
    }

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "artista_genero",
            joinColumns = @JoinColumn(name = "id_artista"),
            inverseJoinColumns = @JoinColumn(name = "id_genero")
    )
    private List<Genero> generos;

    public List<Genero> getGeneros() {
        return generos;
    }

    public void setGeneros(List<Genero> generos) {
        this.generos = generos;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Artista)) {
            return false;
        }
        Artista artista = (Artista) o;
        return java.util.Objects.equals(idArtista, artista.idArtista);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(idArtista);
    }
}
