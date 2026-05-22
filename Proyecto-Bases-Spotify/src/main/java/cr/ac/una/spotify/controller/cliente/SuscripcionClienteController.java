package cr.ac.una.spotify.controller.cliente;

import cr.ac.una.spotify.domain.Suscripcion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.services.SuscripcionService;
import cr.ac.una.spotify.services.UsuarioServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/cliente/suscripciones")
public class SuscripcionClienteController {

    @Autowired
    private SuscripcionService suscripcionService;

    @Autowired
    private UsuarioServices usuarioServices;

    @GetMapping({"", "/"})
    public String miSuscripcion(Model model, Authentication authentication) {
        Usuario u = usuarioServices.getByCorreo(authentication.getName());
        var suscripcionActual = suscripcionService.getById(u.getIdUsuario());
        var planesDisponibles = suscripcionService.getAll();

        model.addAttribute("suscripcionActual", suscripcionActual);
        model.addAttribute("planes", planesDisponibles);
        model.addAttribute("nombreUsuario", u.getNombre());
        model.addAttribute("usuario", u);
        return "cliente/suscripciones/listSuscripciones";
    }

    @GetMapping("/confirmar")
    public String confirmar(@RequestParam int idPlan, Model model, Authentication authentication) {
        Usuario u = usuarioServices.getByCorreo(authentication.getName());
        Suscripcion plan = suscripcionService.getById(idPlan);
        if (plan == null || !plan.isEstado()) {
            return "redirect:/cliente/suscripciones/";
        }
        model.addAttribute("plan", plan);
        model.addAttribute("nombreUsuario", u.getNombre());
        model.addAttribute("usuario", u);
        model.addAttribute("hoy", LocalDate.now().toString());
        return "cliente/suscripciones/confirmarSuscripcion";
    }

    @PostMapping("/cancelar")
    public String cancelar(RedirectAttributes flash, Authentication authentication) {
        Usuario u = usuarioServices.getByCorreo(authentication.getName());
       
        return "redirect:/cliente/suscripciones/";
    }
}