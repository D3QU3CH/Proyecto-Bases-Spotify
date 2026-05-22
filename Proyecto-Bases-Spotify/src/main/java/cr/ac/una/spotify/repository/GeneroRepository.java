package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Genero;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GeneroRepository extends JpaRepository<Genero, Integer> {
    
    boolean existsByNombreIgnoreCase(String nombre);
    
}