package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Suscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SuscripcionRepository extends JpaRepository<Suscripcion, Integer> {

    
    List<Suscripcion> findByEsPlantillaTrue();
    List<Suscripcion> findByEsPlantillaTrueOrderByNombreAsc();

    
    Optional<Suscripcion> findByUsuario_IdUsuarioAndEsPlantillaFalse(int idUsuario);

    
    List<Suscripcion> findByEsPlantillaFalseOrderByFechaInicioDesc();
    List<Suscripcion> findByTipoAndEsPlantillaFalseOrderByFechaInicioDesc(String tipo);

    @Query("SELECT s FROM Suscripcion s WHERE s.usuario.idUsuario = :idUsuario AND s.esPlantilla = false AND s.fechaFin >= CURRENT_DATE")
    Optional<Suscripcion> findActivaByUsuario(@Param("idUsuario") int idUsuario);
}