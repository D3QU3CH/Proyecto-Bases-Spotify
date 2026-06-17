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
import java.util.Arrays;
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

        // Artistas destacados (desde la BD)
        List<Artista> artistas = artistaServices.getAll().stream()
                .sorted(Comparator.comparing(Artista::getIdArtista).reversed())
                .limit(LIMITE_DESTACADOS)
                .collect(Collectors.toList());

        // Canciones recientes (desde la BD)
        List<CancionVista> canciones = cancionServices.getAll().stream()
                .sorted(Comparator.comparing(Cancion::getIdCancion).reversed())
                .limit(LIMITE_DESTACADOS)
                .map(this::aVista)
                .collect(Collectors.toList());

        // 🔥 NUEVAS SECCIONES PARA EL HOME 🔥
        
        // 1. Lanzamientos recientes - diferentes queries para variedad
        List<String> lanzamientosQueries = Arrays.asList(
            "new release 2024",
            "album nuevo", 
            "latest singles",
            "nuevos lanzamientos"
        );
        
        // 2. Estaciones recomendadas - por género/mood
        List<EstacionRecomendada> estaciones = Arrays.asList(
            new EstacionRecomendada("🎧 Para concentrarse", "focus study work", "#1"),
            new EstacionRecomendada("🏋️ Para entrenar", "workout gym exercise", "#2"),
            new EstacionRecomendada("😌 Relajación", "relax calm chill", "#3"),
            new EstacionRecomendada("🎉 Fiesta", "party dance latin", "#4"),
            new EstacionRecomendada("💔 Desamor", "sad love ballads", "#5"),
            new EstacionRecomendada("🚗 Road trip", "road trip driving", "#6")
        );
        
        // 3. Artistas populares para sección de lanzamientos
        List<ArtistaPopular> artistasPopulares = Arrays.asList(
            new ArtistaPopular("Bad Bunny", "bad bunny new", "swatch-0"),
            new ArtistaPopular("Taylor Swift", "taylor swift", "swatch-1"),
            new ArtistaPopular("Feid", "feid new", "swatch-2"),
            new ArtistaPopular("Karol G", "karol g", "swatch-3"),
            new ArtistaPopular("Myke Towers", "myke towers", "swatch-4"),
            new ArtistaPopular("Shakira", "shakira", "swatch-5")
        );

        model.addAttribute("activePage", "home");
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("usuario", usuario);
        model.addAttribute("saludo", saludoSegunHora());
        model.addAttribute("artistas", artistas);
        model.addAttribute("canciones", canciones);
        
        // 🔥 NUEVOS ATRIBUTOS PARA LAS SECCIONES
        model.addAttribute("lanzamientosQueries", lanzamientosQueries);
        model.addAttribute("estaciones", estaciones);
        model.addAttribute("artistasPopulares", artistasPopulares);

        return "cliente/home/index";
    }

    // ── Endpoints para Deezer ──────────────────────────────────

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
    
    // ── Eliminar playlist ─────────────────────────────────────────

    @DeleteMapping("/playlists/{id}")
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

    // ── Métodos auxiliares ────────────────────────────────────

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
        if (hora < 12) return "Buenos días";
        else if (hora < 19) return "Buenas tardes";
        return "Buenas noches";
    }

    // ── DTOs ───────────────────────────────────────────────────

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

        public Integer getIdCancion() { return idCancion; }
        public String getTitulo() { return titulo; }
        public String getDuracion() { return duracion; }
        public String getArtistas() { return artistas; }
    }

    public static class EstacionRecomendada {
        private final String nombre;
        private final String query;
        private final String icono;

        public EstacionRecomendada(String nombre, String query, String icono) {
            this.nombre = nombre;
            this.query = query;
            this.icono = icono;
        }

        public String getNombre() { return nombre; }
        public String getQuery() { return query; }
        public String getIcono() { return icono; }
    }

    public static class ArtistaPopular {
        private final String nombre;
        private final String query;
        private final String color;

        public ArtistaPopular(String nombre, String query, String color) {
            this.nombre = nombre;
            this.query = query;
            this.color = color;
        }

        public String getNombre() { return nombre; }
        public String getQuery() { return query; }
        public String getColor() { return color; }
    }
}