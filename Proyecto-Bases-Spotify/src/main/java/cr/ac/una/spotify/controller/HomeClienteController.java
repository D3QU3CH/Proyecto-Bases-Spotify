package cr.ac.una.spotify.controller;

import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.services.UsuarioServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente")
public class HomeClienteController {

    @Autowired
    private UsuarioServices usuarioServices;

    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());

        model.addAttribute("activePage",    "home");
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("usuario",       usuario);

        // promoActiva se puede agregar aquí cuando exista el servicio de promos
        // model.addAttribute("promoActiva", promoActiva);

        return "cliente/home/index";
    }
}