package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Suscripcion;
import cr.ac.una.spotify.repository.SuscripcionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SuscripcionService implements CRUD<Suscripcion> {

    @Autowired
    private SuscripcionRepository suscripcionRepository;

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

    @Transactional
    public String crearSuscripcion(Suscripcion s) {
        String err = validarSuscripcion(s);
        if (err != null) {
            return err;
        }

        s.setEstado(true);
        suscripcionRepository.save(s);
        return null;
    }

    @Transactional
    public String actualizarSuscripcion(int id, Suscripcion datos) {
        Suscripcion existente = suscripcionRepository.findById(id).orElse(null);
        if (existente == null || !existente.isEstado()) {
            return "Plan no encontrado.";
        }

        String err = validarSuscripcion(datos);
        if (err != null) {
            return err;
        }

        existente.setNombre(datos.getNombre());
        existente.setPrecio(datos.getPrecio());
        existente.setDuracionMeses(datos.getDuracionMeses());
        suscripcionRepository.save(existente);
        return null;
    }

    @Transactional
    public String eliminarSuscripcion(int id) {
        Suscripcion s = suscripcionRepository.findById(id).orElse(null);
        if (s == null || !s.isEstado()) {
            return "Plan no encontrado.";
        }
        suscripcionRepository.deleteById(id);
        return null;
    }

    private String validarSuscripcion(Suscripcion s) {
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
    
}
