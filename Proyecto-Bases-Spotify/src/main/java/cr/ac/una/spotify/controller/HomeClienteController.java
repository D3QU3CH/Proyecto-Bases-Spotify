package cr.ac.una.spotify.controller;

import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.domain.Playlist;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.dto.CancionSeleccionadaDTO;
import cr.ac.una.spotify.dto.CrearPlaylistRequest;
import cr.ac.una.spotify.services.ArtistaServices;
import cr.ac.una.spotify.services.CancionServices;
import cr.ac.una.spotify.services.DeezerService;
import cr.ac.una.spotify.services.PlaylistService;
import cr.ac.una.spotify.services.UsuarioServices;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cliente")
public class HomeClienteController {

    private static final int LIMITE_DESTACADOS = 10;

    @Autowired
    private UsuarioServices usuarioServices;

    @Autowired
    private ArtistaServices artistaServices;

    @Autowired
    private CancionServices cancionServices;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private DeezerService deezerService;

    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());

        List<Artista> artistas = artistaServices.getAll().stream()
                .sorted(Comparator.comparing(Artista::getIdArtista).reversed())
                .limit(LIMITE_DESTACADOS)
                .collect(Collectors.toList());

        List<CancionVista> canciones = cancionServices.getAll().stream()
                .sorted(Comparator.comparing(Cancion::getIdCancion).reversed())
                .limit(LIMITE_DESTACADOS)
                .map(this::aVista)
                .collect(Collectors.toList());

        model.addAttribute("activePage", "home");
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("usuario", usuario);
        model.addAttribute("saludo", saludoSegunHora());
        model.addAttribute("artistas", artistas);
        model.addAttribute("canciones", canciones);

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
        }).collect(Collectors.toList());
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
        }).collect(Collectors.toList());
    }

    @PostMapping("/playlists")
    @ResponseBody
    public Playlist crearPlaylist(@RequestBody CrearPlaylistRequest request,
                                  Authentication authentication) {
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

    // ── Vista de playlists ─────────────────────────────────────

    @GetMapping({"/playlists", "/playlists/"})
    public String playlists(Authentication authentication, Model model) {
        model.addAttribute("activePage", "playlists");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "cliente/playlist/PlaylistIndex";
    }

    // ── Métodos auxiliares para Home ───────────────────────────

    private CancionVista aVista(Cancion cancion) {
        String artistasTexto = (cancion.getArtistas() == null || cancion.getArtistas().isEmpty())
                ? "Artista desconocido"
                : cancion.getArtistas().stream()
                        .map(Artista::getNombre)
                        .collect(Collectors.joining(", "));

        return new CancionVista(
                cancion.getIdCancion(),
                cancion.getTitulo(),
                cancion.getDuracionFormateada(),
                artistasTexto
        );
    }

    private String saludoSegunHora() {
        int hora = LocalTime.now().getHour();

        if (hora < 12) {
            return "Buenos días";
        } else if (hora < 19) {
            return "Buenas tardes";
        }

        return "Buenas noches";
    }

    /**
     * DTO liviano solo para la vista de inicio.
     */
    public static class CancionVista {

        private final Integer idCancion;
        private final String titulo;
        private final String duracion;
        private final String artistas;

        public CancionVista(Integer idCancion, String titulo, String duracion, String artistas) {
            this.idCancion = idCancion;
            this.titulo = titulo;
            this.duracion = duracion;
            this.artistas = artistas;
        }

        public Integer getIdCancion() {
            return idCancion;
        }

        public String getTitulo() {
            return titulo;
        }

        public String getDuracion() {
            return duracion;
        }

        public String getArtistas() {
            return artistas;
        }
    }
}