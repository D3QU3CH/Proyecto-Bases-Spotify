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
        var suscripcionActual = suscripcionService.obtenerSuscripcionActiva(u.getIdUsuario());
        var planesDisponibles = suscripcionService.listarPlantillas();

        // Excluir el plan del mismo tipo que ya tiene activo el usuario
        suscripcionActual.ifPresent(actual ->
                planesDisponibles.removeIf(p -> p.getTipo().equals(actual.getTipo()))
        );

        model.addAttribute("suscripcionActual", suscripcionActual.orElse(null));
        model.addAttribute("planes", planesDisponibles);
        model.addAttribute("nombreUsuario", u.getNombre());
        model.addAttribute("usuario", u);
        return "cliente/suscripciones/listSuscripciones";
    }

    @GetMapping("/confirmar")
    public String confirmar(@RequestParam int idPlan, Model model, Authentication authentication) {
        Usuario u = usuarioServices.getByCorreo(authentication.getName());
        Suscripcion plan = suscripcionService.obtenerPorId(idPlan);
        if (plan == null || !plan.isEsPlantilla()) {
            return "redirect:/cliente/suscripciones/";
        }
        model.addAttribute("plan", plan);
        model.addAttribute("nombreUsuario", u.getNombre());
        model.addAttribute("usuario", u);
        model.addAttribute("hoy", LocalDate.now().toString());
        return "cliente/suscripciones/confirmarSuscripcion";
    }

    @PostMapping("/contratar")
    public String contratar(@RequestParam int idPlan,
            @RequestParam String fechaInicio,
            RedirectAttributes flash,
            Authentication authentication) {
        Usuario u = usuarioServices.getByCorreo(authentication.getName());
        LocalDate fecha = LocalDate.parse(fechaInicio);
        String error = suscripcionService.contratar(idPlan, u.getIdUsuario(), fecha);
        if (error != null) {
            flash.addFlashAttribute("error", error);
        } else {
            flash.addFlashAttribute("exito", "¡Suscripción contratada correctamente!");
        }
        return "redirect:/cliente/suscripciones/";
    }

    @PostMapping("/cancelar")
    public String cancelar(RedirectAttributes flash, Authentication authentication) {
        Usuario u = usuarioServices.getByCorreo(authentication.getName());
        String error = suscripcionService.cancelar(u.getIdUsuario());
        if (error != null) {
            flash.addFlashAttribute("error", error);
        } else {
            flash.addFlashAttribute("exito", "Suscripción cancelada. Ahora estás en plan Free.");
        }
        return "redirect:/cliente/suscripciones/";
    }
}