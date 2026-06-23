package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.UsuarioPremium;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioPremiumRepository extends JpaRepository<UsuarioPremium, Integer> {

    Optional<UsuarioPremium> findByUsuario_IdUsuario(int idUsuario);

    long countBySuscripcion_Id(int idSuscripcion);

    List<UsuarioPremium> findBySuscripcion_Id(int idSuscripcion);

    List<UsuarioPremium> findByFechaFinBefore(LocalDate fecha);
}
