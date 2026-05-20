package cr.ac.una.spotify.controller.admin;

import cr.ac.una.spotify.domain.Suscripcion;
import cr.ac.una.spotify.services.SuscripcionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/suscripciones")
public class SuscripcionAdminController {

    @Autowired
    private SuscripcionService suscripcionService;

    @GetMapping({"", "/"})
    public String lista(@RequestParam(required = false) String tipo,
            Model model, Authentication authentication) {
        var suscripciones = (tipo != null && !tipo.isBlank())
                ? suscripcionService.listarPorTipo(tipo)
                : suscripcionService.listarTodas();

        long totalPremium = suscripciones.stream().filter(s -> "PREMIUM".equals(s.getTipo())).count();
        long totalFree = suscripciones.stream().filter(s -> "FREE".equals(s.getTipo())).count();
        long totalActivas = suscripciones.stream().filter(Suscripcion::isActiva).count();

        model.addAttribute("planes", suscripcionService.listarPlantillas());
        model.addAttribute("suscripciones", suscripciones);
        model.addAttribute("tipoFiltro", tipo != null ? tipo : "");
        model.addAttribute("totalPremium", totalPremium);
        model.addAttribute("totalFree", totalFree);
        model.addAttribute("totalActivas", totalActivas);
        model.addAttribute("totalRegistros", suscripciones.size());
        model.addAttribute("activePage", "suscripciones");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/suscripciones/listSuscripciones";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model, Authentication authentication) {
        model.addAttribute("plan", new Suscripcion());
        model.addAttribute("modoEdicion", false);
        model.addAttribute("activePage", "suscripciones");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/suscripciones/formPlan";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Suscripcion plan,
            RedirectAttributes flash) {
        String error = suscripcionService.crearPlantilla(plan);
        if (error != null) {
            flash.addFlashAttribute("error", error);
            return "redirect:/admin/suscripciones/nuevo";
        }
        flash.addFlashAttribute("exito", "Plan creado correctamente.");
        return "redirect:/admin/suscripciones/";
    }

    @GetMapping("/editar")
    public String editar(@RequestParam int id, Model model, Authentication authentication) {
        Suscripcion plan = suscripcionService.obtenerPorId(id);
        if (plan == null || !plan.isEsPlantilla()) {
            return "redirect:/admin/suscripciones/";
        }
        model.addAttribute("plan", plan);
        model.addAttribute("modoEdicion", true);
        model.addAttribute("activePage", "suscripciones");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/suscripciones/formPlan";
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam int id,
            @ModelAttribute Suscripcion plan,
            RedirectAttributes flash) {
        String error = suscripcionService.actualizarPlantilla(id, plan);
        if (error != null) {
            flash.addFlashAttribute("error", error);
        } else {
            flash.addFlashAttribute("exito", "Plan actualizado correctamente.");
        }
        return "redirect:/admin/suscripciones/";
    }

    @GetMapping("/eliminar")
    public String eliminar(@RequestParam int id, RedirectAttributes flash) {
        String error = suscripcionService.eliminarPlantilla(id);
        if (error != null) {
            flash.addFlashAttribute("error", error);
        } else {
            flash.addFlashAttribute("exito", "Plan eliminado correctamente.");
        }
        return "redirect:/admin/suscripciones/";
    }
}
