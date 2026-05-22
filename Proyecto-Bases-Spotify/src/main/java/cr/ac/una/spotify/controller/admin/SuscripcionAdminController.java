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

        model.addAttribute("suscripciones", suscripcionService.getAll());
        model.addAttribute("tipoFiltro", tipo != null ? tipo : "");
        model.addAttribute("activePage", "suscripciones");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/suscripciones/listSuscripciones";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model, Authentication authentication) {
        model.addAttribute("suscripcion", new Suscripcion());
        model.addAttribute("modoEdicion", false);
        model.addAttribute("activePage", "suscripciones");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/suscripciones/formSuscripcion";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Suscripcion suscripcion, RedirectAttributes flash) {
        String error = suscripcionService.crearSuscripcion(suscripcion);
        if (error != null) {
            flash.addFlashAttribute("error", error);
            return "redirect:/admin/suscripciones/nuevo";
        }
        flash.addFlashAttribute("exito", "Suscripcion creada correctamente.");
        return "redirect:/admin/suscripciones/";
    }

    @GetMapping("/editar")
    public String editar(@RequestParam int id, Model model, Authentication authentication) {
        Suscripcion suscripcion = suscripcionService.getById(id);
        if (suscripcion == null || !suscripcion.isEstado()) {
            return "redirect:/admin/suscripciones/";
        }
        model.addAttribute("suscripcion", suscripcion);
        model.addAttribute("modoEdicion", true);
        model.addAttribute("activePage", "suscripciones");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/suscripciones/formSuscripcion";
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam int id,
            @ModelAttribute Suscripcion suscripcion,
            RedirectAttributes flash) {
        String error = suscripcionService.actualizarSuscripcion(id, suscripcion);
        if (error != null) {
            flash.addFlashAttribute("error", error);
        } else {
            flash.addFlashAttribute("exito", "Suscripcion actualizada correctamente.");
        }
        return "redirect:/admin/suscripciones/";
    }

    @GetMapping("/eliminar")
    public String eliminar(@RequestParam int id, RedirectAttributes flash) {
        String error = suscripcionService.eliminarSuscripcion(id);
        if (error != null) {
            flash.addFlashAttribute("error", error);
        } else {
            flash.addFlashAttribute("exito", "Suscripcion eliminada correctamente.");
        }
        return "redirect:/admin/suscripciones/";
    }
}