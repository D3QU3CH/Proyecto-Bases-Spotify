package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.domain.Genero;
import cr.ac.una.spotify.repository.ArtistaRepository;
import cr.ac.una.spotify.repository.GeneroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArtistaServices implements CRUD<Artista> {

    @Autowired
    private ArtistaRepository dao;
    
    @Autowired
    private GeneroRepository generoRepository;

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

    public void saveConGeneros(Artista artista, List<Integer> generoIds) {
        if (generoIds != null && !generoIds.isEmpty()) {
            List<Genero> generos = generoRepository.findAllById(generoIds);
            artista.setGeneros(generos);
        } else {
            artista.setGeneros(new java.util.ArrayList<>());
        }
        dao.save(artista);
    }

    public String validar(Artista artista, boolean esNuevo) {

        if (artista.getNombre() == null || artista.getNombre().trim().length() < 2) {
            return "El nombre del artista debe tener al menos 2 caracteres.";
        }

        if (artista.getPais() == null || artista.getPais().trim().isEmpty()) {
            return "El país es obligatorio.";
        }

        if (esNuevo && dao.existsByNombre(artista.getNombre().trim())) {
            return "Ya existe un artista con ese nombre.";
        }

        if (!esNuevo) {
            Artista existente = dao.findById(artista.getIdArtista()).orElse(null);
            if (existente != null
                    && !existente.getNombre().equalsIgnoreCase(artista.getNombre().trim())
                    && dao.existsByNombre(artista.getNombre().trim())) {
                return "Ya existe un artista con ese nombre.";
            }
        }

        return null;
    }

    public String validarEliminar(int id) {
        if (getById(id) == null) {
            return "El artista no existe.";
        }
        return null;
    }
}
