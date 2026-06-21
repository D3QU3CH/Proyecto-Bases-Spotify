package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Playlist;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaylistRepository extends JpaRepository<Playlist, Integer> {
    List<Playlist> findByUsuario_IdUsuarioOrderByFechaCreacionDesc(int idUsuario);
}