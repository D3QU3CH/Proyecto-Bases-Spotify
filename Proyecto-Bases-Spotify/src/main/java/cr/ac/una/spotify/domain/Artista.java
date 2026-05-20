package cr.ac.una.spotify.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "artista")
public class Artista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_artista")
    private Integer idArtista;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "pais", nullable = false)
    private String pais;

    // ─── Constructores ────────────────────────────────────────────────────────
    public Artista() {}

    public Artista(String nombre, String pais) {
        this.nombre = nombre;
        this.pais   = pais;
    }

    // ─── Getters y Setters ────────────────────────────────────────────────────
    public Integer getIdArtista()              { return idArtista; }
    public void setIdArtista(Integer idArtista){ this.idArtista = idArtista; }

    public String getNombre()                  { return nombre; }
    public void setNombre(String nombre)       { this.nombre = nombre; }

    public String getPais()                    { return pais; }
    public void setPais(String pais)           { this.pais = pais; }
}