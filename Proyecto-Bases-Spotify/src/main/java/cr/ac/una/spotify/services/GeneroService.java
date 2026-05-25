package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.domain.Genero;
import cr.ac.una.spotify.repository.ArtistaRepository;
import cr.ac.una.spotify.repository.CancionRepository;
import cr.ac.una.spotify.repository.GeneroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class GeneroService implements CRUD<Genero> {

    @Autowired
    private GeneroRepository generoRepository;

    @Autowired
    private ArtistaRepository artistaRepository;

    @Autowired
    private CancionRepository cancionRepository;

    @Override
    public void save(Genero item) {
        generoRepository.save(item);
    }

    @Override
    public void delete(int id) {
        generoRepository.deleteById(id);
    }

    @Override
    public List<Genero> getAll() {
        return generoRepository.findAll();
    }

    @Override
    public Genero getById(int id) {
        return generoRepository.findById(id).orElse(null);
    }

    @Transactional
    public String crear(Genero genero) {
        if (genero.getNombre() == null || genero.getNombre().isBlank()) {
            return "El nombre del género es obligatorio.";
        }
        if (generoRepository.existsByNombreIgnoreCase(genero.getNombre().trim())) {
            return "Ya existe un género con ese nombre.";
        }
        genero.setNombre(genero.getNombre().trim());
        generoRepository.save(genero);
        return null;
    }

    @Transactional
    public String actualizar(int id, Genero datos) {
        Genero existente = generoRepository.findById(id).orElse(null);
        if (existente == null) {
            return "Género no encontrado.";
        }
        if (datos.getNombre() == null || datos.getNombre().isBlank()) {
            return "El nombre del género es obligatorio.";
        }

        String nuevoNombre = datos.getNombre().trim();

        if (!nuevoNombre.equalsIgnoreCase(existente.getNombre())
                && generoRepository.existsByNombreIgnoreCase(nuevoNombre)) {
            return "Ya existe un género con ese nombre.";
        }

        existente.setNombre(nuevoNombre);
        generoRepository.save(existente);
        return null;
    }

    @Transactional
    public String eliminar(int id) {
        if (!generoRepository.existsById(id)) {
            return "Género no encontrado.";
        }
        try {
            generoRepository.deleteById(id);
            return null;
        } catch (Exception e) {
            return "No se puede eliminar el género porque está en uso.";
        }
    }

    @Transactional
    public String eliminarConRelaciones(int id) {
        Genero genero = generoRepository.findById(id).orElse(null);
        if (genero == null) {
            return "Género no encontrado.";
        }

        // 1. Quitar el género de todas las canciones
        for (Cancion cancion : cancionRepository.findAll()) {
            if (cancion.getGeneros() != null && cancion.getGeneros().contains(genero)) {
                cancion.getGeneros().remove(genero);
                cancionRepository.save(cancion);
            }
        }

        // 2. Quitar el género de todos los artistas
        for (Artista artista : artistaRepository.findAll()) {
            if (artista.getGeneros() != null && artista.getGeneros().contains(genero)) {
                artista.getGeneros().remove(genero);
                artistaRepository.save(artista);
            }
        }

        // 3. Eliminar el género
        generoRepository.deleteById(id);
        return null;
    }

}
