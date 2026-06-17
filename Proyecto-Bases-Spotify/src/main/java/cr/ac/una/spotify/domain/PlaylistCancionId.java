package cr.ac.una.spotify.domain;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PlaylistCancionId implements Serializable {

    private Integer idPlaylist;
    private Integer idCancion;
    private Integer idUsuario;

    public PlaylistCancionId() {
    }

    public PlaylistCancionId(Integer idPlaylist, Integer idCancion, Integer idUsuario) {
        this.idPlaylist = idPlaylist;
        this.idCancion = idCancion;
        this.idUsuario = idUsuario;
    }

    public Integer getIdPlaylist() {
        return idPlaylist;
    }

    public void setIdPlaylist(Integer idPlaylist) {
        this.idPlaylist = idPlaylist;
    }

    public Integer getIdCancion() {
        return idCancion;
    }

    public void setIdCancion(Integer idCancion) {
        this.idCancion = idCancion;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlaylistCancionId)) {
            return false;
        }
        PlaylistCancionId that = (PlaylistCancionId) o;
        return Objects.equals(idPlaylist, that.idPlaylist)
                && Objects.equals(idCancion, that.idCancion)
                && Objects.equals(idUsuario, that.idUsuario);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPlaylist, idCancion, idUsuario);
    }
}