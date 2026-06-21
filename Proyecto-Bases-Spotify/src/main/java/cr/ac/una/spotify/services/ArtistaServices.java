package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.domain.Genero;
import cr.ac.una.spotify.repository.ArtistaRepository;
import cr.ac.una.spotify.repository.CancionRepository;
import cr.ac.una.spotify.repository.GeneroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ArtistaServices implements CRUD<Artista> {

    @Autowired
    private ArtistaRepository dao;

    @Autowired
    private CancionRepository cancionRepository;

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

        if (artista.getFotoPerfil_url() != null && !artista.getFotoPerfil_url().trim().isEmpty()) {
            String url = artista.getFotoPerfil_url().trim();
            if (!url.matches("^https?://.+\\.(jpg|jpeg|png|webp|gif)$")) {
                return "La URL de la foto debe ser un link válido a una imagen (jpg, png, webp, gif).";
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

    @Transactional
    public void eliminarConRelaciones(int id) {
        Artista artista = dao.findById(id).orElse(null);
        if (artista == null) {
            return;
        }

        // 1. Quitar al artista de todas las canciones donde aparece
        for (Cancion cancion : cancionRepository.findAll()) {
            if (cancion.getArtistas() != null && cancion.getArtistas().contains(artista)) {
                cancion.getArtistas().remove(artista);
                cancionRepository.save(cancion);
            }
        }

        // 2. Quitar al artista de las colaboraciones de otros artistas
        for (Artista otro : dao.findAll()) {
            if (otro.getColaboradores() != null && otro.getColaboradores().contains(artista)) {
                otro.getColaboradores().remove(artista);
                dao.save(otro);
            }
        }

        // 3. Limpiar sus propias colaboraciones
        artista.getColaboradores().clear();
        dao.save(artista);

        // 4. Eliminar el artista
        dao.deleteById(id);
    }

    public List<Cancion> getCancionesByArtista(int idArtista) {
        Artista artista = getById(idArtista);
        if (artista == null) {
            return new java.util.ArrayList<>();
        }
        return cancionRepository.findAll().stream()
                .filter(c -> c.getArtistas() != null && c.getArtistas().contains(artista))
                .collect(java.util.stream.Collectors.toList());
    }
}
