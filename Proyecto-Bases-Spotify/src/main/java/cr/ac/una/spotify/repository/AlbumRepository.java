package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Album;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlbumRepository extends JpaRepository<Album, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
}