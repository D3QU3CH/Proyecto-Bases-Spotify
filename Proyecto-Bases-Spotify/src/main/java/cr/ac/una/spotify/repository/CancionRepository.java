package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Cancion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CancionRepository extends JpaRepository<Cancion, Integer> {

    List<Cancion> findByTituloContainingIgnoreCase(String titulo);

    boolean existsByTituloIgnoreCase(String titulo);

    // Top N canciones más escuchadas por suma de reproducciones
    @Query(value = """
        SELECT TOP (:limite) c.*
        FROM Cancion c
        JOIN Usuario_Cancion uc ON c.id_cancion = uc.id_cancion
        GROUP BY c.id_cancion, c.titulo, c.portada_url, c.audio_url, c.duracion
        ORDER BY SUM(uc.reproducciones) DESC
        """, nativeQuery = true)
    List<Cancion> findTopCanciones(@Param("limite") int limite);

    @Query(value = """
    SELECT TOP (:limite) c.id_cancion, c.titulo, c.duracion, c.audio_url, c.portada_url,
           SUM(uc.reproducciones) AS total_reproducciones
    FROM Cancion c
    JOIN Usuario_Cancion uc ON c.id_cancion = uc.id_cancion
    GROUP BY c.id_cancion, c.titulo, c.duracion, c.audio_url, c.portada_url
    ORDER BY SUM(uc.reproducciones) DESC
    """, nativeQuery = true)
    List<Object[]> findTopCancionesConReproducciones(@Param("limite") int limite);
}
