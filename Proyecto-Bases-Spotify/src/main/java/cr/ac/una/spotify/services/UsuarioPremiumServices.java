package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Suscripcion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioPremium;
import cr.ac.una.spotify.repository.UsuarioPremiumRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioPremiumServices implements CRUD<UsuarioPremium> {

    @Autowired
    private UsuarioPremiumRepository dao;

    @Autowired
    private EntityManager em;

    @Override
    public void save(UsuarioPremium item) {
        dao.save(item);
    }

    @Override
    public List<UsuarioPremium> getAll() {
        return dao.findAll();
    }

    @Override
    public UsuarioPremium getById(int idUsuario) {
        return dao.findById(idUsuario).orElse(null);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void agregar(int idUsuario, Suscripcion suscripcion) {
        Usuario usuario = em.find(Usuario.class, idUsuario);

        UsuarioPremium up = new UsuarioPremium();
        up.setUsuario(usuario);
        up.setSuscripcion(suscripcion);
        LocalDate inicio = LocalDate.now();
        up.setFechaInicio(inicio);
        up.setFechaFin(inicio.plusMonths(suscripcion.getDuracionMeses()));

        dao.saveAndFlush(up);
        em.clear();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete(int idUsuario) {
        if (dao.existsById(idUsuario)) {
            dao.deleteById(idUsuario);
            dao.flush();
            em.clear();
        }
    }
}