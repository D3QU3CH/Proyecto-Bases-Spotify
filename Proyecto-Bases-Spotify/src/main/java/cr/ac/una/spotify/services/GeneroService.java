package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Genero;
import cr.ac.una.spotify.repository.GeneroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class GeneroService {

    @Autowired
    private GeneroRepository generoRepository;

    public List<Genero> listarTodos() {
        return generoRepository.findAllByOrderByNombreAsc();
    }

    public Genero obtenerPorId(int id) {
        return generoRepository.findById(id).orElse(null);
    }

   
    @Transactional
    public String crear(Genero genero) {
        if (genero.getNombre() == null || genero.getNombre().isBlank())
            return "El nombre del género es obligatorio.";
        if (generoRepository.existsByNombreIgnoreCase(genero.getNombre().trim()))
            return "Ya existe un género con ese nombre.";
        genero.setNombre(genero.getNombre().trim());
        generoRepository.save(genero);
        return null;
    }

   
    @Transactional
    public String actualizar(int id, Genero datos) {
        Genero existente = generoRepository.findById(id).orElse(null);
        if (existente == null) return "Género no encontrado.";
        if (datos.getNombre() == null || datos.getNombre().isBlank())
            return "El nombre del género es obligatorio.";

        String nuevoNombre = datos.getNombre().trim();

        if (!nuevoNombre.equalsIgnoreCase(existente.getNombre())
                && generoRepository.existsByNombreIgnoreCase(nuevoNombre))
            return "Ya existe un género con ese nombre.";

        existente.setNombre(nuevoNombre);
        generoRepository.save(existente);
        return null;
    }


    @Transactional
    public String eliminar(int id) {
        if (!generoRepository.existsById(id)) return "Género no encontrado.";
        try {
            generoRepository.deleteById(id);
            return null;
        } catch (Exception e) {
            return "No se puede eliminar el género porque está en uso.";
        }
    }
}