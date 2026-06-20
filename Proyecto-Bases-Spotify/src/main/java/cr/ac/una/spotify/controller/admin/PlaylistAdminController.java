package cr.ac.una.spotify.controller.admin;

import cr.ac.una.spotify.domain.Playlist;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.dto.CrearPlaylistRequest;
import cr.ac.una.spotify.services.DeezerService;
import cr.ac.una.spotify.services.PlaylistService;
import cr.ac.una.spotify.services.UsuarioServices;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/playlists")
public class PlaylistAdminController {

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
        return "administrador/playlist/PlaylistIndex";
    }

    @GetMapping("/buscar-canciones")
    @ResponseBody
    public List<Map<String, Object>> buscarCanciones(@RequestParam String q) {
        return deezerService.buscarCanciones(q);
    }

    @PostMapping
    @ResponseBody
    public Playlist crearPlaylist(@RequestBody CrearPlaylistRequest request,
                                  Authentication authentication) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
        return playlistService.crearPlaylistConCanciones(request, usuario);
    }
}