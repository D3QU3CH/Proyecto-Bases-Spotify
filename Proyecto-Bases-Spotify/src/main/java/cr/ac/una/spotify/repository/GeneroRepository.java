package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Genero;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GeneroRepository extends JpaRepository<Genero, Integer> {

    List<Genero> findAllByOrderByNombreAsc();

    Optional<Genero> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);
}