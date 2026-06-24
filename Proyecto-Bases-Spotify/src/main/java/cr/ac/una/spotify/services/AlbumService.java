package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Album;
import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.repository.AlbumRepository;
import cr.ac.una.spotify.repository.ArtistaRepository;
import cr.ac.una.spotify.repository.CancionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AlbumService implements CRUD<Album> {

    @Autowired
    private AlbumRepository dao;

    @Autowired
    private ArtistaRepository artistaRepository;

    @Autowired
    private CancionRepository cancionRepository;

    @Override
    public void save(Album item) {
        dao.save(item);
    }

    @Override
    public void delete(int id) {
        dao.deleteById(id);
    }

    @Override
    public List<Album> getAll() {
        return dao.findAll();
    }

    @Override
    public Album getById(int id) {
        return dao.findById(id).orElse(null);
    }

    @Transactional
    public void saveConRelaciones(Album album, Integer artistaId, List<Integer> cancionIds) {
        if (artistaId != null) {
            Artista artista = artistaRepository.findById(artistaId).orElse(null);
            album.setArtista(artista);
        }

        if (cancionIds != null && !cancionIds.isEmpty()) {
            List<Cancion> canciones = cancionRepository.findAllById(cancionIds);
            album.setCanciones(canciones);
        } else {
            album.setCanciones(new ArrayList<>());
        }

        dao.save(album);
    }

    public String validar(Album album, boolean esNuevo) {
        if (album.getNombre() == null || album.getNombre().trim().length() < 2) {
            return "El nombre del álbum debe tener al menos 2 caracteres.";
        }

        if (album.getArtista() == null) {
            return "Debe seleccionar un artista.";
        }

        if (esNuevo && dao.existsByNombreIgnoreCase(album.getNombre().trim())) {
            return "Ya existe un álbum con ese nombre.";
        }

        if (!esNuevo) {
            Album existente = dao.findById(album.getIdAlbum()).orElse(null);
            if (existente != null
                    && !existente.getNombre().equalsIgnoreCase(album.getNombre().trim())
                    && dao.existsByNombreIgnoreCase(album.getNombre().trim())) {
                return "Ya existe un álbum con ese nombre.";
            }
        }

        if (album.getPortadaUrl() != null && !album.getPortadaUrl().trim().isEmpty()) {
            String url = album.getPortadaUrl().trim();
            if (!url.matches("^https?://.+\\.(jpg|jpeg|png|webp|gif)$")) {
                return "La URL de la portada debe ser un link válido a una imagen (jpg, png, webp, gif).";
            }
        }

        return null;
    }

    public String validarEliminar(int id) {
        if (getById(id) == null) {
            return "El álbum no existe.";
        }
        return null;
    }
}
