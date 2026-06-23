package cr.ac.una.spotify.controller.admin;

import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.domain.Playlist;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.services.DeezerService;
import cr.ac.una.spotify.services.PlaylistCancionService;
import cr.ac.una.spotify.services.PlaylistService;
import cr.ac.una.spotify.services.UsuarioServices;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/playlists")
public class PlaylistAdminController {

    @Autowired
    private DeezerService deezerService;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private PlaylistCancionService playlistCancionService;

    @Autowired
    private UsuarioServices usuarioServices;

    @GetMapping("/buscar-canciones")
    @ResponseBody
    public List<Map<String, Object>> buscarCanciones(@RequestParam String q) {
        return deezerService.buscarCanciones(q);
    }

    @GetMapping({"", "/"})
    public String listar(Model model) {
        List<Playlist> playlists = playlistService.getAll();
        Map<Integer, List<Cancion>> cancionesPorPlaylist = new HashMap<>();
        Map<Integer, String> portadasPorPlaylist = new HashMap<>();   // ← AGREGAR

        for (Playlist p : playlists) {
            List<Cancion> canciones = playlistCancionService.getCancionesByPlaylist(p.getIdPlaylist());
            cancionesPorPlaylist.put(p.getIdPlaylist(), canciones);
            // Primera canción con portada
            canciones.stream()
                    .filter(c -> c.getPortadaUrl() != null && !c.getPortadaUrl().isBlank())
                    .findFirst()
                    .ifPresent(c -> portadasPorPlaylist.put(p.getIdPlaylist(), c.getPortadaUrl()));
        }

        model.addAttribute("playlists", playlists);
        model.addAttribute("cancionesPorPlaylist", cancionesPorPlaylist);
        model.addAttribute("portadasPorPlaylist", portadasPorPlaylist);  // ← AGREGAR
        model.addAttribute("activePage", "playlists");
        return "administrador/playlist/listPlaylist";
    }

    @GetMapping("/crear")
    public String mostrarCrear(Model model) {
        List<Usuario> clientes = usuarioServices.getAll().stream()
                .filter(u -> u.getTipoUsuario() != null && !u.getTipoUsuario().equalsIgnoreCase("ADMIN"))
                .toList();
        model.addAttribute("playlist", new Playlist());
        model.addAttribute("clientes", clientes);
        model.addAttribute("activePage", "playlists");
        return "administrador/playlist/formPlaylist";
    }

    @PostMapping("/crear")
    public String crear(@ModelAttribute("playlist") Playlist playlist,
            @RequestParam int idUsuario,
            RedirectAttributes redirectAttributes,
            Model model) {
        Usuario usuario = usuarioServices.getById(idUsuario);
        if (usuario == null) {
            model.addAttribute("error", "El usuario seleccionado no existe.");
            model.addAttribute("clientes", clientesFiltrados());
            model.addAttribute("activePage", "playlists");
            return "administrador/playlist/formPlaylist";
        }
        String error = playlistService.validar(playlist, idUsuario);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("clientes", clientesFiltrados());
            model.addAttribute("activePage", "playlists");
            return "administrador/playlist/formPlaylist";
        }
        playlistService.crear(playlist, usuario);
        // ✅ Redirige a editar para poder agregar canciones de inmediato
        redirectAttributes.addFlashAttribute("mensaje", "Playlist creada. Ahora podés agregar canciones.");
        return "redirect:/admin/playlists/editar/" + playlist.getIdPlaylist();
    }

    @GetMapping("/editar/{id}")
    public String mostrarEditar(@PathVariable int id, Model model,
            RedirectAttributes redirectAttributes) {
        Playlist playlist = playlistService.getById(id);
        if (playlist == null) {
            redirectAttributes.addFlashAttribute("error", "La playlist no existe.");
            return "redirect:/admin/playlists/";
        }
        List<Cancion> canciones = playlistCancionService.getCancionesByPlaylist(id);
        String portada = canciones.isEmpty() ? null : canciones.get(0).getPortadaUrl();

        model.addAttribute("playlist", playlist);
        model.addAttribute("clientes", clientesFiltrados());
        model.addAttribute("canciones", canciones);
        model.addAttribute("disponibles", playlistCancionService.getCancionesDisponibles(id));
        model.addAttribute("portada", portada);
        model.addAttribute("activePage", "playlists");
        return "administrador/playlist/formPlaylist";
    }

    @PostMapping("/editar/{id}")
    public String editar(@PathVariable int id,
            @ModelAttribute("playlist") Playlist playlist,
            @RequestParam int idUsuario,
            RedirectAttributes redirectAttributes,
            Model model) {
        Usuario usuario = usuarioServices.getById(idUsuario);
        playlist.setIdPlaylist(id);
        String error = playlistService.validar(playlist, idUsuario);
        if (error != null) {
            List<Cancion> canciones = playlistCancionService.getCancionesByPlaylist(id);
            String portada = canciones.isEmpty() ? null : canciones.get(0).getPortadaUrl();
            model.addAttribute("error", error);
            model.addAttribute("clientes", clientesFiltrados());
            model.addAttribute("canciones", canciones);
            model.addAttribute("disponibles", playlistCancionService.getCancionesDisponibles(id));
            model.addAttribute("portada", portada);
            model.addAttribute("activePage", "playlists");
            return "administrador/playlist/formPlaylist";
        }
        playlist.setUsuario(usuario);
        playlist.setFechaCreacion(playlistService.getById(id).getFechaCreacion());
        playlistService.save(playlist);
        redirectAttributes.addFlashAttribute("mensaje", "Playlist actualizada correctamente.");
        return "redirect:/admin/playlists/";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id, RedirectAttributes redirectAttributes) {
        Playlist playlist = playlistService.getById(id);
        if (playlist == null) {
            redirectAttributes.addFlashAttribute("error", "La playlist no existe.");
            return "redirect:/admin/playlists/";
        }
        playlistService.delete(id);
        redirectAttributes.addFlashAttribute("mensaje", "Playlist eliminada exitosamente.");
        return "redirect:/admin/playlists/";
    }

    // ── AJAX: agregar / quitar canciones ─────────────────────────────────────
    @PostMapping("/{id}/canciones/agregar-ajax")
    @ResponseBody
    public Map<String, Object> agregarCancionAjax(@PathVariable int id,
            @RequestParam int idCancion) {
        Map<String, Object> resp = new HashMap<>();
        Playlist playlist = playlistService.getById(id);
        if (playlist == null) {
            resp.put("ok", false);
            resp.put("error", "La playlist no existe.");
            return resp;
        }
        String error = playlistCancionService.agregarCancion(id, idCancion, playlist.getUsuario());
        if (error != null) {
            resp.put("ok", false);
            resp.put("error", error);
        } else {
            resp.put("ok", true);
        }
        return resp;
    }

    @PostMapping("/{id}/canciones/eliminar-ajax/{idCancion}")
    @ResponseBody
    public Map<String, Object> eliminarCancionAjax(@PathVariable int id,
            @PathVariable int idCancion) {
        Map<String, Object> resp = new HashMap<>();
        Playlist playlist = playlistService.getById(id);
        if (playlist == null) {
            resp.put("ok", false);
            resp.put("error", "La playlist no existe.");
            return resp;
        }
        playlistCancionService.eliminarCancion(id, idCancion);
        resp.put("ok", true);
        return resp;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private List<Usuario> clientesFiltrados() {
        return usuarioServices.getAll().stream()
                .filter(u -> u.getTipoUsuario() != null && !u.getTipoUsuario().equalsIgnoreCase("ADMIN"))
                .toList();
    }
}
