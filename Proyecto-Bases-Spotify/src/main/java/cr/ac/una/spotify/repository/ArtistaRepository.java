package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Artista;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArtistaRepository extends JpaRepository<Artista, Integer> {

    boolean existsByNombre(String nombre);

    List<Artista> findByNombreContainingIgnoreCase(String nombre);
    
    boolean existsByNombreIgnoreCase(String nombre);
}