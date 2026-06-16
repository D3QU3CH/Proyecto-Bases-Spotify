package cr.ac.una.spotify.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "Premium_Agrega_Cancion_Playlist")
public class PlaylistCancion {

    @EmbeddedId
    private PlaylistCancionId id;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("idPlaylist")
    @JoinColumn(name = "id_playlist")
    private Playlist playlist;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("idCancion")
    @JoinColumn(name = "id_cancion")
    private Cancion cancion;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("idUsuario")
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    private Integer posicion;

    public PlaylistCancion() {
    }

    public PlaylistCancion(Playlist playlist, Cancion cancion, Usuario usuario, Integer posicion) {
        this.playlist = playlist;
        this.cancion = cancion;
        this.usuario = usuario;
        this.posicion = posicion;
        this.id = new PlaylistCancionId(
                playlist.getIdPlaylist(),
                cancion.getIdCancion(),
                usuario.getIdUsuario()
        );
    }

    public PlaylistCancionId getId() {
        return id;
    }

    public void setId(PlaylistCancionId id) {
        this.id = id;
    }

    public Playlist getPlaylist() {
        return playlist;
    }

    public void setPlaylist(Playlist playlist) {
        this.playlist = playlist;
    }

    public Cancion getCancion() {
        return cancion;
    }

    public void setCancion(Cancion cancion) {
        this.cancion = cancion;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Integer getPosicion() {
        return posicion;
    }

    public void setPosicion(Integer posicion) {
        this.posicion = posicion;
    }
}