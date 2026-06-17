package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Cancion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CancionRepository extends JpaRepository<Cancion, Integer> {

    // Busca canciones cuyo título contenga el texto (sin importar mayúsculas)
    List<Cancion> findByTituloContainingIgnoreCase(String titulo);

    boolean existsByTituloIgnoreCase(String titulo);
   
    Optional<Cancion> findByDeezerId(Long deezerId);

}
