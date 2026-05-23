package cr.ac.una.spotify.controller.admin;

import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.services.ArtistaServices;
import cr.ac.una.spotify.services.CancionServices;
import cr.ac.una.spotify.services.GeneroService;
import java.util.List;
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

    @GetMapping("/")
    public String listar(Model model) {
        model.addAttribute("canciones", cancionServices.getAll());
        model.addAttribute("activePage", "canciones");
        return "administrador/canciones/listCancion";
    }

    @Autowired
    private ArtistaServices artistaServices;

    @Autowired
    private GeneroService generoService;

    @GetMapping("/crear")
    public String mostrarCrear(Model model) {
        model.addAttribute("cancion", new Cancion());
        model.addAttribute("artistasDisponibles", artistaServices.getAll());
        model.addAttribute("generosDisponibles", generoService.getAll());
        model.addAttribute("activePage", "canciones");
        return "administrador/canciones/formCancion";
    }

    @PostMapping("/crear")
    public String crear(@ModelAttribute("cancion") Cancion cancion,
            @RequestParam(value = "artistaIds", required = false) List<Integer> artistaIds,
            @RequestParam(value = "generoIds", required = false) List<Integer> generoIds,
            RedirectAttributes redirectAttributes,
            Model model) {
        String error = cancionServices.validar(cancion, true);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("artistasDisponibles", artistaServices.getAll());
            model.addAttribute("generosDisponibles", generoService.getAll());
            model.addAttribute("activePage", "canciones");
            return "administrador/canciones/formCancion";
        }
        cancionServices.saveConRelaciones(cancion, artistaIds, generoIds);
        redirectAttributes.addFlashAttribute("mensaje", "Canción creada exitosamente.");
        return "redirect:/admin/canciones/";
    }

    @GetMapping("/editar/{id}")
    public String mostrarEditar(@PathVariable int id, Model model,
            RedirectAttributes redirectAttributes) {
        Cancion cancion = cancionServices.getById(id);
        if (cancion == null) {
            redirectAttributes.addFlashAttribute("error", "Canción no encontrada.");
            return "redirect:/admin/canciones/";
        }
        model.addAttribute("cancion", cancion);
        model.addAttribute("artistasDisponibles", artistaServices.getAll());
        model.addAttribute("generosDisponibles", generoService.getAll());
        model.addAttribute("activePage", "canciones");
        return "administrador/canciones/formCancion";
    }

    @PostMapping("/editar/{id}")
    public String editar(@PathVariable int id,
            @ModelAttribute("cancion") Cancion cancion,
            @RequestParam(value = "artistaIds", required = false) List<Integer> artistaIds,
            @RequestParam(value = "generoIds", required = false) List<Integer> generoIds,
            RedirectAttributes redirectAttributes,
            Model model) {
        cancion.setIdCancion(id);
        String error = cancionServices.validar(cancion, false);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("artistasDisponibles", artistaServices.getAll());
            model.addAttribute("generosDisponibles", generoService.getAll());
            model.addAttribute("activePage", "canciones");
            return "administrador/canciones/formCancion";
        }
        cancionServices.saveConRelaciones(cancion, artistaIds, generoIds);
        redirectAttributes.addFlashAttribute("mensaje", "Canción actualizada exitosamente.");
        return "redirect:/admin/canciones/";
    }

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
