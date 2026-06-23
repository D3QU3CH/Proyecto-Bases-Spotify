package cr.ac.una.spotify.controller.cliente;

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
@RequestMapping("/cliente/playlists")
public class PlaylistClienteController {

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private PlaylistCancionService playlistCancionService;

    @Autowired
    private UsuarioServices usuarioServices;

    @Autowired
    private DeezerService deezerService;

    @GetMapping("/buscar-canciones")
    @ResponseBody
    public List<Map<String, Object>> buscarCanciones(@RequestParam String q) {
        return deezerService.buscarCanciones(q);
    }

    private Usuario usuarioActual(Authentication authentication) {
        return usuarioServices.getByCorreo(authentication.getName());
    }

    @GetMapping({"", "/"})
    public String listar(Authentication authentication, Model model) {
        Usuario usuario = usuarioActual(authentication);
        List<Playlist> playlists = playlistService.getByUsuario(usuario.getIdUsuario());

        Map<Integer, String> portadas = new HashMap<>();
        Map<Integer, List<Cancion>> cancionesPorPlaylist = new HashMap<>();
        for (Playlist p : playlists) {
            portadas.put(p.getIdPlaylist(), playlistCancionService.getPortada(p));
            cancionesPorPlaylist.put(p.getIdPlaylist(), playlistCancionService.getCancionesByPlaylist(p.getIdPlaylist()));
        }

        model.addAttribute("playlists", playlists);
        model.addAttribute("portadas", portadas);
        model.addAttribute("cancionesPorPlaylist", cancionesPorPlaylist);
        model.addAttribute("usuario", usuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("activePage", "playlists");
        return "cliente/playlist/indexPlaylists";
    }

    @GetMapping("/crear")
    public String mostrarCrear(Authentication authentication, Model model) {
        Usuario usuario = usuarioActual(authentication);

        model.addAttribute("playlist", new Playlist());
        model.addAttribute("usuario", usuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("activePage", "playlists");
        return "cliente/playlist/formPlaylist";
    }

    @PostMapping("/crear")
    public String crear(@ModelAttribute("playlist") Playlist playlist,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {
        Usuario usuario = usuarioActual(authentication);

        String error = playlistService.validar(playlist, usuario.getIdUsuario());
        if (error != null) {
            if ("FREE_PLAYLIST_LIMIT".equals(error)) {
                model.addAttribute("errorFreeLimit", true); // bandera especial para mostrar modal
            } else {
                model.addAttribute("error", error);
            }
            model.addAttribute("usuario", usuario);
            model.addAttribute("nombreUsuario", usuario.getNombre());
            model.addAttribute("activePage", "playlists");
            return "cliente/playlist/formPlaylist";
        }

        playlistService.crear(playlist, usuario);
        redirectAttributes.addFlashAttribute("mensaje", "Playlist creada. Ahora agregá canciones.");
        return "redirect:/cliente/playlists/ver/" + playlist.getIdPlaylist();
    }

    @PostMapping("/{id}/nombre")
    public String cambiarNombre(@PathVariable int id, @RequestParam String nombre,
            Authentication authentication, RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioActual(authentication);

        String errorPropietario = playlistService.validarPropietario(id, usuario.getIdUsuario());
        if (errorPropietario != null) {
            redirectAttributes.addFlashAttribute("error", errorPropietario);
            return "redirect:/cliente/playlists/";
        }

        Playlist playlist = playlistService.getById(id);
        playlist.setNombre(nombre);
        String error = playlistService.validar(playlist, usuario.getIdUsuario());
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
        } else {
            playlistService.save(playlist);
            redirectAttributes.addFlashAttribute("mensaje", "Nombre actualizado.");
        }
        return "redirect:/cliente/playlists/ver/" + id;
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id, Authentication authentication,
            RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioActual(authentication);

        String error = playlistService.validarEliminar(id, usuario.getIdUsuario());
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:/cliente/playlists/";
        }

        playlistService.delete(id);
        redirectAttributes.addFlashAttribute("mensaje", "Playlist eliminada exitosamente.");
        return "redirect:/cliente/playlists/";
    }

    @GetMapping("/ver/{id}")
    public String verPlaylist(@PathVariable int id, Authentication authentication,
            Model model, RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioActual(authentication);

        String error = playlistService.validarPropietario(id, usuario.getIdUsuario());
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:/cliente/playlists/";
        }

        Playlist playlist = playlistService.getById(id);
        List<Cancion> canciones = playlistCancionService.getCancionesByPlaylist(id);
        List<Cancion> disponibles = playlistCancionService.getCancionesDisponibles(id);

        model.addAttribute("playlist", playlist);
        model.addAttribute("canciones", canciones);
        model.addAttribute("disponibles", disponibles);
        model.addAttribute("portada", playlistCancionService.getPortada(playlist));
        model.addAttribute("usuario", usuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("activePage", "playlists");
        return "cliente/playlist/verPlaylist";
    }

    @PostMapping("/{id}/canciones/agregar")
    public String agregarCancion(@PathVariable int id, @RequestParam int idCancion,
            Authentication authentication, RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioActual(authentication);

        String errorPropietario = playlistService.validarPropietario(id, usuario.getIdUsuario());
        if (errorPropietario != null) {
            redirectAttributes.addFlashAttribute("error", errorPropietario);
            return "redirect:/cliente/playlists/";
        }

        String error = playlistCancionService.agregarCancion(id, idCancion, usuario);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
        } else {
            redirectAttributes.addFlashAttribute("mensaje", "Canción agregada a la playlist.");
        }
        return "redirect:/cliente/playlists/ver/" + id;
    }

    @PostMapping("/{id}/canciones/eliminar/{idCancion}")
    public String eliminarCancion(@PathVariable int id, @PathVariable int idCancion,
            Authentication authentication, RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioActual(authentication);

        String errorPropietario = playlistService.validarPropietario(id, usuario.getIdUsuario());
        if (errorPropietario != null) {
            redirectAttributes.addFlashAttribute("error", errorPropietario);
            return "redirect:/cliente/playlists/";
        }

        playlistCancionService.eliminarCancion(id, idCancion);
        redirectAttributes.addFlashAttribute("mensaje", "Canción eliminada de la playlist.");
        return "redirect:/cliente/playlists/ver/" + id;
    }
}
