package cr.ac.una.spotify.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "Usuario_Agrega_Cancion_Playlist")
public class UsuarioPlaylistCancion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_playlist")
    private Playlist playlist;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_cancion")
    private Cancion cancion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    public UsuarioPlaylistCancion() {}

    public UsuarioPlaylistCancion(Playlist playlist, Cancion cancion, Usuario usuario) {
        this.playlist = playlist;
        this.cancion = cancion;
        this.usuario = usuario;
    }

     // GETTERS Y SETTERS

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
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
}
