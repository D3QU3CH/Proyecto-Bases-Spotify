package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Playlist;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioFree;
import cr.ac.una.spotify.domain.UsuarioPlaylistCancion;
import cr.ac.una.spotify.repository.PlaylistRepository;
import cr.ac.una.spotify.repository.UsuarioPlaylistCancionRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PlaylistService implements CRUD<Playlist> {

    @Autowired
    private PlaylistRepository playlistRepository;

    @Autowired
    private UsuarioPlaylistCancionRepository upcRepository;

    @Autowired
    private UsuarioFreeServices usuarioFreeServices;

    @Override
    public void save(Playlist item) {
        playlistRepository.save(item);
    }

    @Override
    public void delete(int id) {
        // Borra primero las canciones de la playlist (FK), luego la playlist
        List<UsuarioPlaylistCancion> filas = upcRepository.findByPlaylist_IdPlaylistOrderByIdAsc(id);
        upcRepository.deleteAll(filas);
        playlistRepository.deleteById(id);
    }

    @Override
    public List<Playlist> getAll() {
        return playlistRepository.findAll();
    }

    @Override
    public Playlist getById(int id) {
        return playlistRepository.findById(id).orElse(null);
    }

    public List<Playlist> getByUsuario(int idUsuario) {
        return playlistRepository.findByUsuario_IdUsuarioOrderByFechaCreacionDesc(idUsuario);
    }

    public void crear(Playlist playlist, Usuario usuario) {
        playlist.setFechaCreacion(LocalDate.now());
        playlist.setUsuario(usuario);
        playlistRepository.save(playlist);
    }

    public String validar(Playlist playlist, int idUsuario) {
        if (playlist.getNombre() == null || playlist.getNombre().trim().length() < 2) {
            return "El nombre de la playlist debe tener al menos 2 caracteres.";
        }
        if (playlist.getNombre().trim().length() > 100) {
            return "El nombre de la playlist no puede superar los 100 caracteres.";
        }
        boolean duplicada = getByUsuario(idUsuario).stream()
                .anyMatch(p -> !p.getIdPlaylist().equals(playlist.getIdPlaylist())
                && p.getNombre().equalsIgnoreCase(playlist.getNombre().trim()));
        if (duplicada) {
            return "Ya tenés una playlist con ese nombre.";
        }

        boolean esNueva = (playlist.getIdPlaylist() == null);
        if (esNueva) {
            UsuarioFree free = usuarioFreeServices.getById(idUsuario);
            if (free != null) {
                long total = getByUsuario(idUsuario).size();
                if (total >= 1) {
                    return "FREE_PLAYLIST_LIMIT"; // código especial para el controller
                }
            }
        }
        return null;
    }

    public String validarEliminar(int id, int idUsuario) {
        return validarPropietario(id, idUsuario);
    }

    public String validarPropietario(int id, int idUsuario) {
        Playlist p = getById(id);
        if (p == null) {
            return "La playlist no existe.";
        }
        if (p.getUsuario() == null || p.getUsuario().getIdUsuario() != idUsuario) {
            return "No tenés permiso para esta playlist.";
        }
        return null;
    }
}
