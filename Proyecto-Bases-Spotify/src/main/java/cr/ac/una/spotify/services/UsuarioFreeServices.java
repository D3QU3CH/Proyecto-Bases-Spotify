package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioFree;
import cr.ac.una.spotify.repository.UsuarioFreeRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioFreeServices implements CRUD<UsuarioFree> {

    @Autowired
    private UsuarioFreeRepository dao;

    @Autowired
    private EntityManager em;

    @Override
    public void save(UsuarioFree item) {
        dao.save(item);
    }

    @Override
    public List<UsuarioFree> getAll() {
        return dao.findAll();
    }

    @Override
    public UsuarioFree getById(int idUsuario) {
        return dao.findById(idUsuario).orElse(null);
    }

    @Transactional
    public void delete(int idUsuario) {
        if (dao.existsById(idUsuario)) {
            dao.deleteById(idUsuario);
        }
    }

    @Transactional
    public void agregar(int idUsuario) {
        Usuario usuario = em.find(Usuario.class, idUsuario);
        UsuarioFree f = new UsuarioFree();
        f.setUsuario(usuario);
        f.setCantidadDeSaltos(6);
        dao.saveAndFlush(f);
    }

    // Agregar en UsuarioFreeServices.java
    @Transactional
    public boolean decrementarSalto(int idUsuario) {
        UsuarioFree free = dao.findById(idUsuario).orElse(null);
        if (free == null) {
            return false;
        }
        if (free.getCantidadDeSaltos() <= 0) {
            return false;
        }
        free.setCantidadDeSaltos(free.getCantidadDeSaltos() - 1);
        dao.save(free);
        return true;
    }

    public int getSaltos(int idUsuario) {
        UsuarioFree free = dao.findById(idUsuario).orElse(null);
        return free != null ? free.getCantidadDeSaltos() : 0;
    }

}
