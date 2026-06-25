package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.UsuarioCancion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioCancionRepository extends JpaRepository<UsuarioCancion, Integer> {
    Optional<UsuarioCancion> findByUsuarioIdUsuarioAndCancionIdCancion(int idUsuario, int idCancion);
    void deleteByUsuarioIdUsuario(int idUsuario);
}