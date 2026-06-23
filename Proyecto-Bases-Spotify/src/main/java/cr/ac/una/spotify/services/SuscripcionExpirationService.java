package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.UsuarioFree;
import cr.ac.una.spotify.domain.UsuarioPremium;
import cr.ac.una.spotify.repository.UsuarioPremiumRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SuscripcionExpirationService {

    @Autowired
    private UsuarioPremiumRepository usuarioPremiumRepository;

    @Autowired
    private UsuarioPremiumServices usuarioPremiumServices;

    @Autowired
    private UsuarioFreeServices usuarioFreeServices;

    @Autowired
    private UsuarioServices usuarioServices;

    @Scheduled(cron = "0 0 3 * * *") // Todos los días a las 3 AM
    @Transactional
    public void expirarSuscripciones() {
        List<UsuarioPremium> vencidos = usuarioPremiumRepository
                .findByFechaFinBefore(LocalDate.now());

        for (UsuarioPremium up : vencidos) {
            int idUsuario = up.getUsuario().getIdUsuario();

            usuarioPremiumServices.delete(idUsuario);

            var usuario = usuarioServices.getById(idUsuario);
            usuario.setTipoUsuario("FREE");
            usuarioServices.save(usuario);

            usuarioFreeServices.agregar(idUsuario);
        }
    }

    @Scheduled(cron = "0 0 * * * *") // Cada hora en punto
    @Transactional
    public void reiniciarSaltos() {
        List<UsuarioFree> todos = usuarioFreeServices.getAll();
        for (UsuarioFree free : todos) {
            free.setCantidadDeSaltos(6);
            usuarioFreeServices.save(free);
        }
    }
}
