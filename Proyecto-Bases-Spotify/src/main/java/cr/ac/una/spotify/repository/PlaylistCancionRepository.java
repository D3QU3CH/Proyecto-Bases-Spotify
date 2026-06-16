package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.PlaylistCancion;
import cr.ac.una.spotify.domain.PlaylistCancionId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlaylistCancionRepository extends JpaRepository<PlaylistCancion, PlaylistCancionId> {

    List<PlaylistCancion> findByPlaylist_IdPlaylist(Integer idPlaylist);
}