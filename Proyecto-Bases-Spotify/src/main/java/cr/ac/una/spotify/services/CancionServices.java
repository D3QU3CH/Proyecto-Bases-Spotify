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
import java.util.ArrayList;
import java.util.List;

@Service
public class CancionServices implements CRUD<Cancion> {

    @Autowired
    private CancionRepository dao;

    @Autowired
    private ArtistaRepository artistaRepository;

    @Autowired
    private GeneroRepository generoRepository;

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

// Top N canciones más escuchadas
    public List<Cancion> getTopCanciones(int limite) {
        return dao.findTopCanciones(limite);
    }

    public List<Object[]> getTopCancionesConReproducciones(int limite) {
        return dao.findTopCancionesConReproducciones(limite);
    }

    @Transactional
    public void saveConRelaciones(Cancion cancion,
            List<Integer> artistaIds,
            List<Integer> generoIds) {
        if (artistaIds != null && !artistaIds.isEmpty()) {
            cancion.setArtistas(artistaRepository.findAllById(artistaIds));
        } else {
            cancion.setArtistas(new ArrayList<>());
        }

        if (generoIds != null && !generoIds.isEmpty()) {
            cancion.setGeneros(generoRepository.findAllById(generoIds));
        } else {
            cancion.setGeneros(new ArrayList<>());
        }

        dao.save(cancion);
        sincronizarColaboraciones();
    }

    @Transactional
    private void sincronizarColaboraciones() {
        for (Artista artista : artistaRepository.findAll()) {
            artista.getColaboradores().clear();
            artistaRepository.save(artista);
        }
        for (Cancion c : dao.findAll()) {
            List<Artista> artistas = c.getArtistas();
            if (artistas == null || artistas.size() < 2) {
                continue;
            }
            for (int i = 0; i < artistas.size(); i++) {
                for (int j = 0; j < artistas.size(); j++) {
                    if (i == j) {
                        continue;
                    }
                    Artista a = artistaRepository.findById(artistas.get(i).getIdArtista()).orElse(null);
                    Artista b = artistaRepository.findById(artistas.get(j).getIdArtista()).orElse(null);
                    if (a == null || b == null) {
                        continue;
                    }
                    if (!a.getColaboradores().contains(b)) {
                        a.getColaboradores().add(b);
                        artistaRepository.save(a);
                    }
                }
            }
        }
    }

    public String validar(Cancion cancion, boolean esNuevo) {
        if (cancion.getTitulo() == null || cancion.getTitulo().trim().length() < 2) {
            return "El título debe tener al menos 2 caracteres.";
        }

        if (cancion.getDuracion() == null || cancion.getDuracion() <= 0) {
            return "La duración debe ser mayor a 0 segundos.";
        }

        if (cancion.getDuracion() > 7200) {
            return "La duración no puede superar las 2 horas (7200 segundos).";
        }

        if (esNuevo) {
            if (dao.existsByTituloIgnoreCase(cancion.getTitulo().trim())) {
                return "Ya existe una canción con ese título.";
            }
        } else {
            Cancion existente = dao.findById(cancion.getIdCancion()).orElse(null);
            if (existente != null
                    && !existente.getTitulo().equalsIgnoreCase(cancion.getTitulo().trim())
                    && dao.existsByTituloIgnoreCase(cancion.getTitulo().trim())) {
                return "Ya existe una canción con ese título.";
            }
        }

        if (cancion.getPortadaUrl() != null && !cancion.getPortadaUrl().trim().isEmpty()) {
            String url = cancion.getPortadaUrl().trim();
            if (!url.matches("^https?://.+\\.(jpg|jpeg|png|webp|gif)$")) {
                return "La URL de la portada debe ser un link válido a una imagen (jpg, png, webp, gif).";
            }
        }

        if (cancion.getAudioUrl() != null && !cancion.getAudioUrl().trim().isEmpty()) {
            String url = cancion.getAudioUrl().trim();
            if (!url.matches("^https?://.+\\.(mp3|wav|ogg|m4a)$")) {
                return "La URL del audio debe ser un link válido a un archivo de audio (mp3, wav, ogg, m4a).";
            }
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
