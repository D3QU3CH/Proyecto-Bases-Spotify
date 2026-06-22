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
import org.springframework.security.core.Authentication;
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

    // ===== Buscar canciones (Deezer) =====
    @GetMapping("/buscar-canciones")
    @ResponseBody
    public List<Map<String, Object>> buscarCanciones(@RequestParam String q) {
        return deezerService.buscarCanciones(q);
    }

    // ===== Listar todas las playlists =====
    @GetMapping({"", "/"})
    public String listar(Authentication authentication, Model model) {
        List<Playlist> playlists = playlistService.getAll();

        Map<Integer, String> portadas = new HashMap<>();
        Map<Integer, List<Cancion>> cancionesPorPlaylist = new HashMap<>();
        for (Playlist p : playlists) {
            portadas.put(p.getIdPlaylist(), playlistCancionService.getPortada(p));
            cancionesPorPlaylist.put(p.getIdPlaylist(), playlistCancionService.getCancionesByPlaylist(p.getIdPlaylist()));
        }

        model.addAttribute("playlists", playlists);
        model.addAttribute("portadas", portadas);
        model.addAttribute("cancionesPorPlaylist", cancionesPorPlaylist);
        model.addAttribute("activePage", "playlists");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/playlist/indexPlaylists";
    }

    // ===== Mostrar formulario de crear =====
    @GetMapping("/crear")
    public String mostrarCrear(Authentication authentication, Model model) {
        List<Usuario> clientes = usuarioServices.getAll().stream()
                .filter(u -> u.getTipoUsuario() != null && !u.getTipoUsuario().equalsIgnoreCase("ADMIN"))
                .toList();

        model.addAttribute("playlist", new Playlist());
        model.addAttribute("clientes", clientes);
        model.addAttribute("activePage", "playlists");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/playlist/formPlaylist";
    }

    // ===== Guardar nueva playlist =====
    @PostMapping("/crear")
    public String crear(@ModelAttribute("playlist") Playlist playlist,
            @RequestParam int idUsuario,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        Usuario usuario = usuarioServices.getById(idUsuario);
        if (usuario == null) {
            model.addAttribute("error", "El usuario seleccionado no existe.");
            model.addAttribute("clientes", usuarioServices.getAll().stream()
                    .filter(u -> u.getTipoUsuario() != null && !u.getTipoUsuario().equalsIgnoreCase("ADMIN"))
                    .toList());
            model.addAttribute("activePage", "playlists");
            model.addAttribute("nombreUsuario", authentication.getName());
            return "administrador/playlist/formPlaylist";
        }

        String error = playlistService.validar(playlist, idUsuario);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("clientes", usuarioServices.getAll().stream()
                    .filter(u -> u.getTipoUsuario() != null && !u.getTipoUsuario().equalsIgnoreCase("ADMIN"))
                    .toList());
            model.addAttribute("activePage", "playlists");
            model.addAttribute("nombreUsuario", authentication.getName());
            return "administrador/playlist/formPlaylist";
        }

        playlistService.crear(playlist, usuario);
        redirectAttributes.addFlashAttribute("mensaje", "Playlist creada. Ahora agregá canciones.");
        return "redirect:/admin/playlists/ver/" + playlist.getIdPlaylist();
    }

    // ===== Cambiar nombre desde vista "ver" =====
    @PostMapping("/{id}/nombre")
    public String cambiarNombre(@PathVariable int id, @RequestParam String nombre,
            RedirectAttributes redirectAttributes) {

        Playlist playlist = playlistService.getById(id);
        if (playlist == null) {
            redirectAttributes.addFlashAttribute("error", "La playlist no existe.");
            return "redirect:/admin/playlists/";
        }

        playlist.setNombre(nombre);
        String error = playlistService.validar(playlist, playlist.getUsuario().getIdUsuario());
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
        } else {
            playlistService.save(playlist);
            redirectAttributes.addFlashAttribute("mensaje", "Nombre actualizado.");
        }
        return "redirect:/admin/playlists/ver/" + id;
    }

    // ===== Eliminar playlist =====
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

    // ===== Ver playlist y gestionar canciones =====
    @GetMapping("/ver/{id}")
    public String verPlaylist(@PathVariable int id, Authentication authentication,
            Model model, RedirectAttributes redirectAttributes) {

        Playlist playlist = playlistService.getById(id);
        if (playlist == null) {
            redirectAttributes.addFlashAttribute("error", "La playlist no existe.");
            return "redirect:/admin/playlists/";
        }

        List<Cancion> canciones = playlistCancionService.getCancionesByPlaylist(id);
        List<Cancion> disponibles = playlistCancionService.getCancionesDisponibles(id);

        model.addAttribute("playlist", playlist);
        model.addAttribute("canciones", canciones);
        model.addAttribute("disponibles", disponibles);
        model.addAttribute("portada", playlistCancionService.getPortada(playlist));
        model.addAttribute("activePage", "playlists");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/playlist/verPlaylist";
    }

    // ===== Agregar canción =====
    @PostMapping("/{id}/canciones/agregar")
    public String agregarCancion(@PathVariable int id, @RequestParam int idCancion,
            RedirectAttributes redirectAttributes) {

        Playlist playlist = playlistService.getById(id);
        if (playlist == null) {
            redirectAttributes.addFlashAttribute("error", "La playlist no existe.");
            return "redirect:/admin/playlists/";
        }

        String error = playlistCancionService.agregarCancion(id, idCancion, playlist.getUsuario());
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
        } else {
            redirectAttributes.addFlashAttribute("mensaje", "Canción agregada a la playlist.");
        }
        return "redirect:/admin/playlists/ver/" + id;
    }

    // ===== Eliminar canción =====
    @PostMapping("/{id}/canciones/eliminar/{idCancion}")
    public String eliminarCancion(@PathVariable int id, @PathVariable int idCancion,
            RedirectAttributes redirectAttributes) {

        Playlist playlist = playlistService.getById(id);
        if (playlist == null) {
            redirectAttributes.addFlashAttribute("error", "La playlist no existe.");
            return "redirect:/admin/playlists/";
        }

        playlistCancionService.eliminarCancion(id, idCancion);
        redirectAttributes.addFlashAttribute("mensaje", "Canción eliminada de la playlist.");
        return "redirect:/admin/playlists/ver/" + id;
    }
}