package cr.ac.una.spotify.controller.cliente;

import cr.ac.una.spotify.domain.Playlist;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.dto.CancionSeleccionadaDTO;
import cr.ac.una.spotify.dto.CrearPlaylistRequest;
import cr.ac.una.spotify.services.DeezerService;
import cr.ac.una.spotify.services.PlaylistService;
import cr.ac.una.spotify.services.UsuarioServices;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cliente/playlists")
public class PlaylistClienteController {

    @Autowired
    private UsuarioServices usuarioServices;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private DeezerService deezerService;

    @GetMapping({"", "/"})
    public String index(Authentication authentication, Model model) {
        model.addAttribute("activePage", "playlists");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "cliente/playlist/PlaylistIndex";
    }

    @GetMapping("/buscar-canciones")
    @ResponseBody
    public List<Map<String, Object>> buscarCanciones(@RequestParam String q) {
        return deezerService.buscarCanciones(q);
    }

    @GetMapping("/mis-playlists")
    @ResponseBody
    public List<Map<String, Object>> misPlaylists(Authentication authentication) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
        List<Playlist> playlists = playlistService.obtenerPlaylistsDeUsuario(usuario);
        return playlists.stream().map(p -> {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("idPlaylist", p.getIdPlaylist());
            m.put("nombre", p.getNombre());
            m.put("fechaCreacion", p.getFechaCreacion().toString());
            return m;
        }).collect(java.util.stream.Collectors.toList());
    }

    @GetMapping("/{id}/canciones")
    @ResponseBody
    public List<Map<String, Object>> cancionesDePlaylist(@PathVariable Integer id) {
        return playlistService.obtenerCancionesDePlaylist(id).stream().map(pc -> {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("posicion", pc.getPosicion());
            m.put("titulo", pc.getCancion().getTitulo());
            m.put("portadaUrl", pc.getCancion().getPortadaUrl());
            m.put("previewUrl", pc.getCancion().getAudioUrl());
            m.put("duracion", pc.getCancion().getDuracionFormateada());
            return m;
        }).collect(java.util.stream.Collectors.toList());
    }

    @PostMapping
    @ResponseBody
    public Playlist crearPlaylist(@RequestBody CrearPlaylistRequest request,
                                  Authentication authentication) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
        return playlistService.crearPlaylistConCanciones(request, usuario);
    }

    @PostMapping("/{id}/canciones")
    @ResponseBody
    public ResponseEntity<String> agregarCanciones(
            @PathVariable Integer id,
            @RequestBody List<CancionSeleccionadaDTO> canciones,
            Authentication authentication) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
        playlistService.agregarCancionesAPlaylist(id, canciones, usuario);
        return ResponseEntity.ok("Canciones agregadas");
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<String> eliminarPlaylist(
            @PathVariable Integer id,
            Authentication authentication) {
        try {
            Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
            playlistService.eliminarPlaylist(id, usuario);
            return ResponseEntity.ok("Playlist eliminada correctamente");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}