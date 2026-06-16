package cr.ac.una.spotify.controller;

import cr.ac.una.spotify.domain.Playlist;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.dto.CancionSeleccionadaDTO;
import cr.ac.una.spotify.dto.CrearPlaylistRequest;
import cr.ac.una.spotify.services.DeezerService;
import cr.ac.una.spotify.services.PlaylistService;
import cr.ac.una.spotify.services.UsuarioServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/cliente")
public class HomeClienteController {

    @Autowired
    private UsuarioServices usuarioServices;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private DeezerService deezerService;

    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
        model.addAttribute("activePage", "home");
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("usuario", usuario);
        return "cliente/home/index";
    }

    // ── Endpoints específicos PRIMERO ──────────────────────────
    @GetMapping("/playlists/buscar-canciones")
    @ResponseBody
    public List<Map<String, Object>> buscarCanciones(@RequestParam String q) {
        return deezerService.buscarCanciones(q);
    }

    @GetMapping("/playlists/mis-playlists")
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

    @GetMapping("/playlists/{id}/canciones")
    @ResponseBody
    public List<Map<String, Object>> cancionesDePlaylist(@PathVariable Integer id) {
        return playlistService.obtenerCancionesDePlaylist(id).stream().map(pc -> {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("posicion", pc.getPosicion());
            m.put("titulo", pc.getCancion().getTitulo());
            m.put("portadaUrl", pc.getCancion().getPortadaUrl());
            m.put("previewUrl", pc.getCancion().getPreviewUrl());
            m.put("duracion", pc.getCancion().getDuracionFormateada());
            return m;
        }).collect(java.util.stream.Collectors.toList());
    }

    @PostMapping("/playlists")
    @ResponseBody
    public Playlist crearPlaylist(@RequestBody CrearPlaylistRequest request, Authentication authentication) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
        return playlistService.crearPlaylistConCanciones(request, usuario);
    }

    @PostMapping("/playlists/{id}/canciones")
    @ResponseBody
    public ResponseEntity<String> agregarCanciones(
            @PathVariable Integer id,
            @RequestBody List<CancionSeleccionadaDTO> canciones,
            Authentication authentication) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
        playlistService.agregarCancionesAPlaylist(id, canciones, usuario);
        return ResponseEntity.ok("Canciones agregadas");
    }

    // ── Vista al final, solo sin barra ─────────────────────────
    // ── Vista AL FINAL con ambas variantes ─────────────────────────
    @GetMapping({"/playlists", "/playlists/"})
    public String playlists(Authentication authentication, Model model) {
        model.addAttribute("activePage", "playlists");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "cliente/playlist/PlaylistIndex";
    }
}
