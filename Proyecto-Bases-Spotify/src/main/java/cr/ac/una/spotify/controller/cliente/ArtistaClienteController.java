package cr.ac.una.spotify.controller.cliente;

import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.services.ArtistaServices;
import cr.ac.una.spotify.services.UsuarioServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente")
public class ArtistaClienteController {

    @Autowired
    private ArtistaServices artistaServices;
    @Autowired
    private UsuarioServices usuarioServices;

    @GetMapping({"/artistas", "/artistas/"})
    public String listarArtistas(Authentication authentication, Model model) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
        model.addAttribute("artistas",      artistaServices.getAll());
        model.addAttribute("usuario",       usuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("activePage",    "artistas");
        return "cliente/artistas/indexArtistas";
    }

    @GetMapping("/artistas/{id}")
    public String verArtista(@PathVariable("id") Integer id, Authentication authentication, Model model) {
        Artista artista = artistaServices.getById(id);
        if (artista == null) {
            return "redirect:/cliente/artistas";
        }

        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());

        model.addAttribute("artista",       artista);
        model.addAttribute("colaboradores", artista.getColaboradores());
        model.addAttribute("canciones",     artistaServices.getCancionesByArtista(id));
        model.addAttribute("usuario",       usuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("activePage",    "artistas");
        return "cliente/artistas/verArtista";
    }
}