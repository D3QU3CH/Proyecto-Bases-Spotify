package cr.ac.una.spotify.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import static java.util.Objects.hash;

@Entity
@Table(name = "Playlist")
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_playlist")
    private Integer idPlaylist;

    private String nombre;

    @Column(name = "fecha_creacion")
    private LocalDate fechaCreacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    public Integer getIdPlaylist() { return idPlaylist; }
    public void setIdPlaylist(Integer idPlaylist) { this.idPlaylist = idPlaylist; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Playlist)) return false;
        Playlist playlist = (Playlist) o;
        return java.util.Objects.equals(idPlaylist, playlist.idPlaylist);
    }

    @Override
    public int hashCode() {
        return hash(idPlaylist);
    }
}