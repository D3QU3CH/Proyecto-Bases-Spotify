package cr.ac.una.spotify.controller.cliente;

import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.services.CancionServices;
import cr.ac.una.spotify.services.UsuarioServices;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/cliente/top-canciones")
public class TopCancionesController {

    @Autowired
    private CancionServices cancionServices;

    @Autowired
    private UsuarioServices usuarioServices;

    @GetMapping({"", "/"})
    public String index(Model model, Authentication authentication) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());

        List<Object[]> resultados = cancionServices.getTopCancionesConReproducciones(50);

        model.addAttribute("resultados", resultados);
        model.addAttribute("usuario", usuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("activePage", "top-canciones");
        return "cliente/TopCanciones/topCanciones";
    }
}
