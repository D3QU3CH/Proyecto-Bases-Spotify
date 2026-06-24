package cr.ac.una.spotify.controller.cliente;

import cr.ac.una.spotify.domain.Album;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.services.AlbumService;
import cr.ac.una.spotify.services.UsuarioServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cliente/albums")
public class AlbumClienteController {

    @Autowired private AlbumService    albumService;
    @Autowired private UsuarioServices usuarioServices;

    @GetMapping("/")
    public String index(Authentication authentication, Model model) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
        model.addAttribute("albums",        albumService.getAll());
        model.addAttribute("usuario",       usuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("activePage",    "albums");
        return "cliente/albums/indexAlbums";
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable int id, Authentication authentication, Model model) {
        Album album = albumService.getById(id);
        if (album == null) return "redirect:/cliente/albums/";
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
        model.addAttribute("album",         album);
        model.addAttribute("usuario",       usuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("activePage",    "albums");
        return "cliente/albums/verAlbum";
    }
}