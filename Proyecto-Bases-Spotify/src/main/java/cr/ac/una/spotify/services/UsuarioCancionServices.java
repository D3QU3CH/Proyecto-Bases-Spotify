package cr.ac.una.spotify.service;

import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioCancion;
import cr.ac.una.spotify.repository.CancionRepository;
import cr.ac.una.spotify.repository.UsuarioCancionRepository;
import cr.ac.una.spotify.repository.UsuarioRepository;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UsuarioCancionServices {

    @Autowired
    private UsuarioCancionRepository usuarioCancionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CancionRepository cancionRepository;

    public void registrarReproduccion(int idUsuario, int idCancion) {
        Optional<UsuarioCancion> existing = usuarioCancionRepository
            .findByUsuarioIdUsuarioAndCancionIdCancion(idUsuario, idCancion);

        if (existing.isPresent()) {
            UsuarioCancion uc = existing.get();
            uc.incrementar();
            usuarioCancionRepository.save(uc);
        } else {
            Usuario usuario = usuarioRepository.findById(idUsuario).orElseThrow();
            Cancion cancion = cancionRepository.findById(idCancion).orElseThrow();
            usuarioCancionRepository.save(new UsuarioCancion(usuario, cancion));
        }
    }
}