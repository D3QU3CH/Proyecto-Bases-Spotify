package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.repository.CancionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CancionServices implements CRUD<Cancion> {

    @Autowired
    private CancionRepository dao;

    // ─── CRUD base ────────────────────────────────────────────────────────────

    @Override
    public void save(Cancion item) {
        dao.save(item);
    }

    @Override
    public void delete(int id) {
        dao.deleteById(id);
    }

    @Override
    public List<Cancion> getAll() {
        return dao.findAll();
    }

    @Override
    public Cancion getById(int id) {
        return dao.findById(id).orElse(null);
    }

    // ─── Validaciones ─────────────────────────────────────────────────────────

    public String validar(Cancion cancion, boolean esNuevo) {

        if (cancion.getTitulo() == null || cancion.getTitulo().trim().isEmpty()) {
            return "El título de la canción es obligatorio.";
        }

        if (cancion.getDuracion() == null || cancion.getDuracion() <= 0) {
            return "La duración debe ser mayor a 0 segundos.";
        }

        if (cancion.getDuracion() > 7200) {
            return "La duración no puede superar las 2 horas (7200 segundos).";
        }

        return null;
    }

    public String validarEliminar(int id) {
        if (getById(id) == null) {
            return "La canción no existe.";
        }
        return null;
    }
}