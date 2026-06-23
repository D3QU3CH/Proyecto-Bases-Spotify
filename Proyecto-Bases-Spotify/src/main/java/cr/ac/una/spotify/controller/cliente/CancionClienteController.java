package cr.ac.una.spotify.controller.cliente;

import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.service.UsuarioCancionServices;
import cr.ac.una.spotify.services.CancionServices;
import cr.ac.una.spotify.services.UsuarioServices;
import java.security.Principal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/cliente")
public class CancionClienteController {

    @Autowired
    private CancionServices cancionServices;

    @Autowired
    private UsuarioServices usuarioServices;

    @Autowired
    private UsuarioCancionServices usuarioCancionServices;

    @GetMapping({"/canciones", "/canciones/"})
    public String listarCanciones(Authentication authentication, Model model) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());
        model.addAttribute("canciones", cancionServices.getAll());
        model.addAttribute("usuario", usuario);
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("activePage", "canciones");
        return "cliente/canciones/indexCanciones";
    }

    @PostMapping("/reproduccion/{idCancion}")
    @ResponseBody
    public ResponseEntity<?> registrarReproduccion(@PathVariable int idCancion, Principal principal) {
        Usuario usuario = usuarioServices.getByCorreo(principal.getName());
        usuarioCancionServices.registrarReproduccion(usuario.getIdUsuario(), idCancion);
        return ResponseEntity.ok().build();
    }
}
