package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Suscripcion;
import cr.ac.una.spotify.domain.UsuarioPremium;
import cr.ac.una.spotify.repository.SuscripcionRepository;
import cr.ac.una.spotify.repository.UsuarioPremiumRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SuscripcionService implements CRUD<Suscripcion> {

    @Autowired
    private SuscripcionRepository suscripcionRepository;

    @Autowired
    private UsuarioPremiumRepository usuarioPremiumRepository;

    
    @Override
    public void save(Suscripcion item) {
        suscripcionRepository.save(item);
    }

    @Override
    public void delete(int id) {
        suscripcionRepository.deleteById(id);
    }

    @Override
    public List<Suscripcion> getAll() {
        return suscripcionRepository.findAll();
    }

    @Override
    public Suscripcion getById(int id) {
        return suscripcionRepository.findById(id).orElse(null);
    }

    
    public String validar(Suscripcion s, boolean esNuevo) {
        if (s.getNombre() == null || s.getNombre().isBlank()) {
            return "El nombre es obligatorio.";
        }
        if (s.getPrecio() < 0) {
            return "El precio no puede ser negativo.";
        }
        if (s.getDuracionMeses() <= 0) {
            return "La duración debe ser mayor a 0 meses.";
        }
        return null;
    }

    public String validarEliminar(int id) {
        Suscripcion s = suscripcionRepository.findById(id).orElse(null);
        if (s == null) {
            return "Plan no encontrado.";
        }
        long usuariosActivos = usuarioPremiumRepository.countBySuscripcion_Id(id);
        if (usuariosActivos > 0) {
            return "No se puede eliminar: hay " + usuariosActivos + " usuario(s) usando este plan.";
        }
        return null;
    }

    
    @Transactional
    public String toggleEstado(int id) {
        Suscripcion s = suscripcionRepository.findById(id).orElse(null);
        if (s == null) {
            return "Plan no encontrado.";
        }

        if (s.isEstado()) {
            long usuariosActivos = usuarioPremiumRepository.countBySuscripcion_Id(id);
            if (usuariosActivos > 0) {
                return "No se puede desactivar: hay " + usuariosActivos
                        + " usuario(s) usando este plan actualmente.";
            }
        }

        s.setEstado(!s.isEstado());
        suscripcionRepository.save(s);
        return null;
    }

    @Transactional
    public void recalcularFechasUsuariosPremium(int idSuscripcion, int nuevasDuracionMeses) {
        List<UsuarioPremium> usuarios = usuarioPremiumRepository.findBySuscripcion_Id(idSuscripcion);
        for (UsuarioPremium up : usuarios) {
            // Se respeta la fechaInicio original, solo se recalcula el fin
            up.setFechaFin(up.getFechaInicio().plusMonths(nuevasDuracionMeses));
            usuarioPremiumRepository.save(up);
        }
    }
}
