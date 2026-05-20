package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.repository.ArtistaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArtistaServices implements CRUD<Artista> {

    @Autowired
    private ArtistaRepository dao;

    // ─── CRUD base ────────────────────────────────────────────────────────────

    @Override
    public void save(Artista item) {
        dao.save(item);
    }

    @Override
    public void delete(int id) {
        dao.deleteById(id);
    }

    @Override
    public List<Artista> getAll() {
        return dao.findAll();
    }

    @Override
    public Artista getById(int id) {
        return dao.findById(id).orElse(null);
    }

    // ─── Validaciones ─────────────────────────────────────────────────────────

    /**
     * Valida los datos del artista antes de guardar o actualizar.
     *
     * @param artista El artista a validar
     * @param esNuevo true si es un registro nuevo, false si es edición
     * @return Mensaje de error si hay problema, null si todo está bien
     */
    public String validar(Artista artista, boolean esNuevo) {

        // Nombre obligatorio, mínimo 2 caracteres
        if (artista.getNombre() == null || artista.getNombre().trim().length() < 2) {
            return "El nombre del artista debe tener al menos 2 caracteres.";
        }

        // País obligatorio
        if (artista.getPais() == null || artista.getPais().trim().isEmpty()) {
            return "El país es obligatorio.";
        }

        // Nombre duplicado al crear
        if (esNuevo && dao.existsByNombre(artista.getNombre().trim())) {
            return "Ya existe un artista con ese nombre.";
        }

        // Nombre duplicado al editar (verificar que no sea el mismo registro)
        if (!esNuevo) {
            Artista existente = dao.findById(artista.getIdArtista()).orElse(null);
            if (existente != null
                    && !existente.getNombre().equalsIgnoreCase(artista.getNombre().trim())
                    && dao.existsByNombre(artista.getNombre().trim())) {
                return "Ya existe un artista con ese nombre.";
            }
        }

        return null; // Sin errores
    }

    /**
     * Valida que el artista a eliminar exista.
     *
     * @return Mensaje de error si no existe, null si puede eliminarse
     */
    public String validarEliminar(int id) {
        if (getById(id) == null) {
            return "El artista no existe.";
        }
        return null;
    }
}