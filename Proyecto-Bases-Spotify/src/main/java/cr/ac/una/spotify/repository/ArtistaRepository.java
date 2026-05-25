package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Artista;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArtistaRepository extends JpaRepository<Artista, Integer> {

    // Verifica si ya existe un artista con ese nombre (para evitar duplicados)
    boolean existsByNombre(String nombre);

    // Busca artistas por nombre (búsqueda parcial, sin importar mayúsculas)
    List<Artista> findByNombreContainingIgnoreCase(String nombre);
    
    boolean existsByNombreIgnoreCase(String nombre);
}