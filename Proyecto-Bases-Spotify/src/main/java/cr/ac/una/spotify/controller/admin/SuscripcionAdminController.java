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

    // ─── READ: Listar todas ───────────────────────────────────────────────────
    @GetMapping({"", "/"})
    public String lista(Model model, Authentication authentication) {
        model.addAttribute("suscripciones", suscripcionService.getAll());
        model.addAttribute("activePage", "suscripciones");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/suscripciones/listSuscripciones";
    }

    // ─── CREATE: Mostrar formulario ───────────────────────────────────────────
    @GetMapping("/nuevo")
    public String nuevo(Model model, Authentication authentication) {
        model.addAttribute("suscripcion", new Suscripcion());
        model.addAttribute("modoEdicion", false);
        model.addAttribute("activePage", "suscripciones");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/suscripciones/formSuscripcion";
    }

    // ─── CREATE: Guardar nueva ────────────────────────────────────────────────
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("suscripcion") Suscripcion suscripcion,
            RedirectAttributes flash,
            Model model,
            Authentication authentication) {
        String error = suscripcionService.validar(suscripcion, true);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("modoEdicion", false);
            model.addAttribute("activePage", "suscripciones");
            model.addAttribute("nombreUsuario", authentication.getName());
            return "administrador/suscripciones/formSuscripcion";
        }
        suscripcion.setEstado(true);
        suscripcionService.save(suscripcion);
        flash.addFlashAttribute("exito", "Suscripción creada correctamente.");
        return "redirect:/admin/suscripciones/";
    }

    // ─── UPDATE: Mostrar formulario con datos ─────────────────────────────────
    @GetMapping("/editar")
    public String editar(@RequestParam int id, Model model,
            Authentication authentication,
            RedirectAttributes flash) {
        Suscripcion suscripcion = suscripcionService.getById(id);
        if (suscripcion == null) {
            flash.addFlashAttribute("error", "Suscripción no encontrada.");
            return "redirect:/admin/suscripciones/";
        }
        model.addAttribute("suscripcion", suscripcion);
        model.addAttribute("modoEdicion", true);
        model.addAttribute("activePage", "suscripciones");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/suscripciones/formSuscripcion";
    }

    // ─── UPDATE: Guardar cambios ──────────────────────────────────────────────
    @PostMapping("/actualizar")
    public String actualizar(@RequestParam int id,
            @ModelAttribute("suscripcion") Suscripcion suscripcion,
            RedirectAttributes flash,
            Model model,
            Authentication authentication) {

        String error = suscripcionService.validar(suscripcion, false);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("modoEdicion", true);
            model.addAttribute("activePage", "suscripciones");
            model.addAttribute("nombreUsuario", authentication.getName());
            return "administrador/suscripciones/formSuscripcion";
        }

        Suscripcion existente = suscripcionService.getById(id);
        existente.setNombre(suscripcion.getNombre());
        existente.setPrecio(suscripcion.getPrecio());
        existente.setDuracionMeses(suscripcion.getDuracionMeses());
        suscripcionService.save(existente);

        // Recalcular fechaFin de todos los usuarios premium con esta suscripcion
        suscripcionService.recalcularFechasUsuariosPremium(id, suscripcion.getDuracionMeses());

        flash.addFlashAttribute("exito", "Suscripción actualizada correctamente.");
        return "redirect:/admin/suscripciones/";
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────
    @GetMapping("/eliminar")
    public String eliminar(@RequestParam int id, RedirectAttributes flash) {
        String error = suscripcionService.validarEliminar(id);
        if (error != null) {
            flash.addFlashAttribute("error", error);
        } else {
            suscripcionService.delete(id);
            flash.addFlashAttribute("exito", "Suscripción eliminada correctamente.");
        }
        return "redirect:/admin/suscripciones/";
    }

    // ─── TOGGLE: Activar / Desactivar ────────────────────────────────────────
    @GetMapping("/toggle")
    public String toggle(@RequestParam int id, RedirectAttributes flash) {
        String error = suscripcionService.toggleEstado(id);
        if (error != null) {
            flash.addFlashAttribute("error", error);
        } else {
            flash.addFlashAttribute("exito", "Estado de la suscripción actualizado.");
        }
        return "redirect:/admin/suscripciones/";
    }
}
