package cr.ac.una.spotify.controller.admin;

import cr.ac.una.spotify.domain.Genero;
import cr.ac.una.spotify.services.GeneroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/generos")
public class GeneroController {

    @Autowired
    private GeneroService generoService;

    @GetMapping({"", "/"})
    public String lista(Model model, Authentication authentication) {
        model.addAttribute("generos",  generoService.listarTodos());
        model.addAttribute("activePage", "generos");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/generos/listGeneros";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model, Authentication authentication) {
        model.addAttribute("genero",     new Genero());
        model.addAttribute("modoEdicion", false);
        model.addAttribute("activePage", "generos");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/generos/formGeneros";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Genero genero,
                          Model model,
                          RedirectAttributes flash,
                          Authentication authentication) {
        String error = generoService.crear(genero);
        if (error != null) {
            model.addAttribute("error",      error);
            model.addAttribute("genero",     genero);
            model.addAttribute("modoEdicion", false);
            model.addAttribute("activePage", "generos");
            model.addAttribute("nombreUsuario", authentication.getName());
            return "administrador/generos/formGeneros";
        }
        flash.addFlashAttribute("exito", "Género registrado correctamente.");
        return "redirect:/admin/generos/";
    }

    @GetMapping("/editar")
    public String editar(@RequestParam int id,
                         Model model,
                         RedirectAttributes flash,
                         Authentication authentication) {
        Genero g = generoService.obtenerPorId(id);
        if (g == null) {
            flash.addFlashAttribute("error", "Género no encontrado.");
            return "redirect:/admin/generos/";
        }
        model.addAttribute("genero",     g);
        model.addAttribute("modoEdicion", true);
        model.addAttribute("activePage", "generos");
        model.addAttribute("nombreUsuario", authentication.getName());
        return "administrador/generos/formGeneros";
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam int id,
                             @ModelAttribute Genero genero,
                             Model model,
                             RedirectAttributes flash,
                             Authentication authentication) {
        String error = generoService.actualizar(id, genero);
        if (error != null) {
            model.addAttribute("error",      error);
            model.addAttribute("genero",     genero);
            model.addAttribute("modoEdicion", true);
            model.addAttribute("activePage", "generos");
            model.addAttribute("nombreUsuario", authentication.getName());
            return "administrador/generos/formGeneros";
        }
        flash.addFlashAttribute("exito", "Género actualizado correctamente.");
        return "redirect:/admin/generos/";
    }

    @GetMapping("/eliminar")
    public String eliminar(@RequestParam int id,
                           RedirectAttributes flash) {
        String error = generoService.eliminar(id);
        if (error != null) flash.addFlashAttribute("error", error);
        else flash.addFlashAttribute("exito", "Género eliminado correctamente.");
        return "redirect:/admin/generos/";
    }
}