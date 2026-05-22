package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.UsuarioFree;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioFreeRepository extends JpaRepository<UsuarioFree, Integer> {

    Optional<UsuarioFree> findByUsuario_IdUsuario(int idUsuario);
}
