package cr.ac.una.spotify.controller.cliente;

import cr.ac.una.spotify.domain.Suscripcion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioPremium;
import cr.ac.una.spotify.services.SuscripcionService;
import cr.ac.una.spotify.services.UsuarioFreeServices;
import cr.ac.una.spotify.services.UsuarioPremiumServices;
import cr.ac.una.spotify.services.UsuarioServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Controller
@RequestMapping("/cliente/suscripciones")
public class SuscripcionClienteController {

    @Autowired
    private SuscripcionService suscripcionService;
    @Autowired
    private UsuarioServices usuarioServices;
    @Autowired
    private UsuarioPremiumServices usuarioPremiumServices;
    @Autowired
    private UsuarioFreeServices usuarioFreeServices;

    @GetMapping({"", "/"})
    public String miSuscripcion(Model model, Authentication authentication) {
        Usuario u = usuarioServices.getByCorreo(authentication.getName());

        UsuarioPremium up = null;
        if ("PREMIUM".equals(u.getTipoUsuario())) {
            up = usuarioPremiumServices.getById(u.getIdUsuario());
        }
        model.addAttribute("suscripcionActual", up);

        List<Suscripcion> planes = suscripcionService.getAll()
                .stream().filter(Suscripcion::isEstado).collect(java.util.stream.Collectors.toList());
        model.addAttribute("planes", planes);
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

    @PostMapping("/contratar")
    public String contratar(@RequestParam int idPlan,
            @RequestParam String fechaInicio,
            RedirectAttributes flash,
            Authentication authentication) {

        Usuario u = usuarioServices.getByCorreo(authentication.getName());
        Suscripcion plan = suscripcionService.getById(idPlan);

        if (plan == null || !plan.isEstado()) {
            flash.addFlashAttribute("error", "Plan no disponible.");
            return "redirect:/cliente/suscripciones/";
        }

        int idUsuario = u.getIdUsuario();

        // 1. Eliminar hijo anterior
        if ("FREE".equals(u.getTipoUsuario())) {
            usuarioFreeServices.delete(idUsuario);
        } else if ("PREMIUM".equals(u.getTipoUsuario())) {
            usuarioPremiumServices.delete(idUsuario);
        }

        // 2. Actualizar tipoUsuario
        u = usuarioServices.getById(idUsuario);
        u.setTipoUsuario("PREMIUM");
        usuarioServices.save(u);

        // 3. Crear Premium (REQUIRES_NEW lo aísla)
        usuarioPremiumServices.agregar(idUsuario, plan);

        flash.addFlashAttribute("exito", "¡Suscripción contratada exitosamente!");
        return "redirect:/cliente/suscripciones/";
    }

    @PostMapping("/cancelar")
    public String cancelar(RedirectAttributes flash, Authentication authentication) {
        Usuario u = usuarioServices.getByCorreo(authentication.getName());
        int idUsuario = u.getIdUsuario();

        // Eliminar premium
        usuarioPremiumServices.delete(idUsuario);

        // Recargar usuario limpio y cambiar a FREE
        u = usuarioServices.getById(idUsuario);
        u.setTipoUsuario("FREE");
        usuarioServices.save(u);

        // Crear fila FREE
        usuarioFreeServices.agregar(idUsuario);

        flash.addFlashAttribute("exito", "Suscripción cancelada. Ahora sos usuario Free.");
        return "redirect:/cliente/suscripciones/";
    }
}
