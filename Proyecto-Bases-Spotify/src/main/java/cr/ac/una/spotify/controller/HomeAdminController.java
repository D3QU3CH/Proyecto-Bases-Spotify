package cr.ac.una.spotify.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class HomeAdminController {

    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("activePage", "home");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/home/index";
    }
}