package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // Busca un usuario por su correo (usado por Spring Security y AuthController)
    Optional<Usuario> findByCorreo(String correo);

    // Verifica si ya existe un correo registrado (para evitar duplicados al registrar)
    boolean existsByCorreo(String correo);

    // Trae todos los usuarios excepto el que está logueado actualmente
    List<Usuario> findByCorreoNot(String correo);
}