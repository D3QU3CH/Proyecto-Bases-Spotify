package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.domain.Playlist;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioPlaylistCancion;
import cr.ac.una.spotify.repository.CancionRepository;
import cr.ac.una.spotify.repository.PlaylistRepository;
import cr.ac.una.spotify.repository.UsuarioPlaylistCancionRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlaylistCancionService {

    @Autowired
    private UsuarioPlaylistCancionRepository upcRepository;
    @Autowired
    private PlaylistRepository playlistRepository;
    @Autowired
    private CancionRepository cancionRepository;

    public List<Cancion> getCancionesByPlaylist(int idPlaylist) {
        return upcRepository.findByPlaylist_IdPlaylistAndCancionIsNotNullOrderByIdAsc(idPlaylist)
                .stream()
                .map(UsuarioPlaylistCancion::getCancion)
                .collect(Collectors.toList());
    }

    public List<Cancion> getCancionesDisponibles(int idPlaylist) {
        List<Integer> idsAgregados = getCancionesByPlaylist(idPlaylist).stream()
                .map(Cancion::getIdCancion)
                .collect(Collectors.toList());
        return cancionRepository.findAll().stream()
                .filter(c -> !idsAgregados.contains(c.getIdCancion()))
                .collect(Collectors.toList());
    }

    public String getPortada(Playlist playlist) {
        return upcRepository.findFirstByPlaylist_IdPlaylistAndCancionIsNotNullOrderByIdAsc(playlist.getIdPlaylist())
                .map(upc -> upc.getCancion().getPortadaUrl())
                .orElse(null);
    }

    @Transactional
    public String agregarCancion(int idPlaylist, int idCancion, Usuario usuario) {
        Playlist playlist = playlistRepository.findById(idPlaylist).orElse(null);
        if (playlist == null) {
            return "La playlist no existe.";
        }
        Cancion cancion = cancionRepository.findById(idCancion).orElse(null);
        if (cancion == null) {
            return "La canción no existe.";
        }
        if (upcRepository.existsByPlaylist_IdPlaylistAndCancion_IdCancion(idPlaylist, idCancion)) {
            return "Esa canción ya está en la playlist.";
        }
        upcRepository.save(new UsuarioPlaylistCancion(playlist, cancion, usuario));
        return null;
    }

    @Transactional
    public void eliminarCancion(int idPlaylist, int idCancion) {
        upcRepository.deleteByPlaylist_IdPlaylistAndCancion_IdCancion(idPlaylist, idCancion);
    }
}