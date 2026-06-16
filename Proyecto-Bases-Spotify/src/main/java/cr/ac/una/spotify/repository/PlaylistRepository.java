package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlaylistRepository extends JpaRepository<Playlist, Integer> {

    List<Playlist> findByUsuario_IdUsuario(Integer idUsuario);

    List<Playlist> findByNombreContainingIgnoreCase(String nombre);
}