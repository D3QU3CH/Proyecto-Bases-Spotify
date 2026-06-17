package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.domain.Playlist;
import cr.ac.una.spotify.domain.PlaylistCancion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.dto.CancionSeleccionadaDTO;
import cr.ac.una.spotify.dto.CrearPlaylistRequest;
import cr.ac.una.spotify.repository.CancionRepository;
import cr.ac.una.spotify.repository.PlaylistCancionRepository;
import cr.ac.una.spotify.repository.PlaylistRepository;
import cr.ac.una.spotify.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class PlaylistService {

    @Autowired
    private PlaylistRepository playlistRepository;

    @Autowired
    private CancionRepository cancionRepository;

    @Autowired
    private PlaylistCancionRepository playlistCancionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<Playlist> obtenerPlaylistsDeUsuario(Usuario usuario) {
        return playlistRepository.findByUsuario_IdUsuario(usuario.getIdUsuario());
    }

    public List<PlaylistCancion> obtenerCancionesDePlaylist(Integer idPlaylist) {
        return playlistCancionRepository.findByPlaylist_IdPlaylist(idPlaylist);
    }

    @Transactional
    public void agregarCancionesAPlaylist(Integer idPlaylist, List<CancionSeleccionadaDTO> canciones, Usuario usuario) {
        Playlist playlist = playlistRepository.findById(idPlaylist)
                .orElseThrow(() -> new RuntimeException("Playlist no encontrada"));

        List<PlaylistCancion> existentes = playlistCancionRepository.findByPlaylist_IdPlaylist(idPlaylist);
        int posicion = existentes.size() + 1;

        for (CancionSeleccionadaDTO dto : canciones) {
            Cancion cancion = cancionRepository.findByDeezerId(dto.getDeezerId())
                    .orElseGet(() -> {
                        Cancion nueva = new Cancion();
                        nueva.setTitulo(dto.getTitulo());
                        nueva.setDuracion(dto.getDuracion());
                        nueva.setDeezerId(dto.getDeezerId());
                        nueva.setPreviewUrl(dto.getPreviewUrl());
                        nueva.setPortadaUrl(dto.getPortadaUrl());
                        return cancionRepository.save(nueva);
                    });

            PlaylistCancion pc = new PlaylistCancion(playlist, cancion, usuario, posicion);
            playlistCancionRepository.save(pc);
            posicion++;
        }
    }

    @Transactional
    public Playlist crearPlaylistConCanciones(CrearPlaylistRequest request, Usuario usuario) {

        Playlist playlist = new Playlist();
        playlist.setNombre(request.getNombre());
        playlist.setFechaCreacion(LocalDate.now());
        playlist.setUsuario(usuario);
        playlist = playlistRepository.save(playlist);

        int posicion = 1;

        if (request.getCanciones() != null) {
            for (CancionSeleccionadaDTO dto : request.getCanciones()) {

                Cancion cancion = cancionRepository.findByDeezerId(dto.getDeezerId())
                        .orElseGet(() -> {
                            Cancion nueva = new Cancion();
                            nueva.setTitulo(dto.getTitulo());
                            nueva.setDuracion(dto.getDuracion());
                            nueva.setDeezerId(dto.getDeezerId());
                            nueva.setPreviewUrl(dto.getPreviewUrl());
                            nueva.setPortadaUrl(dto.getPortadaUrl());
                            return cancionRepository.save(nueva);
                        });

                PlaylistCancion pc = new PlaylistCancion(playlist, cancion, usuario, posicion);
                playlistCancionRepository.save(pc);
                posicion++;
            }
        }

        return playlist;
    }

    // 🔥 NUEVO MÉTODO PARA ELIMINAR PLAYLIST 🔥
    @Transactional
    public void eliminarPlaylist(Integer idPlaylist, Usuario usuario) {
        Playlist playlist = playlistRepository.findById(idPlaylist)
                .orElseThrow(() -> new RuntimeException("Playlist no encontrada"));

        // ✅ CORRECTO - usar == para comparar ints
        if (playlist.getUsuario().getIdUsuario() != usuario.getIdUsuario()) {
            throw new RuntimeException("No tienes permiso para eliminar esta playlist");
        }

        // Primero eliminar todas las canciones asociadas a la playlist
        List<PlaylistCancion> canciones = playlistCancionRepository.findByPlaylist_IdPlaylist(idPlaylist);
        playlistCancionRepository.deleteAll(canciones);

        // Luego eliminar la playlist
        playlistRepository.delete(playlist);
    }
}