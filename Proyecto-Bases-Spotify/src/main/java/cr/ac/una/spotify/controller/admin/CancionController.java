package cr.ac.una.spotify.controller.admin;

import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.services.CancionServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/canciones")
public class CancionController {

    @Autowired
    private CancionServices cancionServices;

    // ─── READ: Listar todas ───────────────────────────────────────────────────
    @GetMapping("/")
    public String listar(Model model) {
        model.addAttribute("canciones", cancionServices.getAll());
        model.addAttribute("activePage", "canciones");
        return "administrador/canciones/listCancion";
    }

    // ─── CREATE: Mostrar formulario ───────────────────────────────────────────
    @GetMapping("/crear")
    public String mostrarCrear(Model model) {
        model.addAttribute("cancion", new Cancion());
        model.addAttribute("activePage", "canciones");
        return "administrador/canciones/formCancion";
    }

    // ─── CREATE: Guardar nueva ────────────────────────────────────────────────
    @PostMapping("/crear")
    public String crear(@ModelAttribute("cancion") Cancion cancion,
                        RedirectAttributes redirectAttributes,
                        Model model) {

        String error = cancionServices.validar(cancion, true);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("activePage", "canciones");
            return "administrador/canciones/formCancion";
        }

        cancionServices.save(cancion);
        redirectAttributes.addFlashAttribute("mensaje", "Canción creada exitosamente.");
        return "redirect:/admin/canciones/";
    }

    // ─── UPDATE: Mostrar formulario con datos ─────────────────────────────────
    @GetMapping("/editar/{id}")
    public String mostrarEditar(@PathVariable int id, Model model,
                                RedirectAttributes redirectAttributes) {

        Cancion cancion = cancionServices.getById(id);
        if (cancion == null) {
            redirectAttributes.addFlashAttribute("error", "Canción no encontrada.");
            return "redirect:/admin/canciones/";
        }

        model.addAttribute("cancion", cancion);
        model.addAttribute("activePage", "canciones");
        return "administrador/canciones/formCancion";
    }

    // ─── UPDATE: Guardar cambios ──────────────────────────────────────────────
    @PostMapping("/editar/{id}")
    public String editar(@PathVariable int id,
                         @ModelAttribute("cancion") Cancion cancion,
                         RedirectAttributes redirectAttributes,
                         Model model) {

        cancion.setIdCancion(id);

        String error = cancionServices.validar(cancion, false);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("activePage", "canciones");
            return "administrador/canciones/formCancion";
        }

        cancionServices.save(cancion);
        redirectAttributes.addFlashAttribute("mensaje", "Canción actualizada exitosamente.");
        return "redirect:/admin/canciones/";
    }

    // ─── DELETE: Eliminar canción ─────────────────────────────────────────────
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id, RedirectAttributes redirectAttributes) {

        String error = cancionServices.validarEliminar(id);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:/admin/canciones/";
        }

        cancionServices.delete(id);
        redirectAttributes.addFlashAttribute("mensaje", "Canción eliminada exitosamente.");
        return "redirect:/admin/canciones/";
    }
}