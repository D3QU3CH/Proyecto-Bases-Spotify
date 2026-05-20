package cr.ac.una.spotify.controller.admin;

import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.services.ArtistaServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/artistas")
public class ArtistaController {

    @Autowired
    private ArtistaServices artistaServices;

    // ─── READ: Listar todos ───────────────────────────────────────────────────
    // GET /admin/artistas/
    @GetMapping("/")
    public String listar(Model model) {
        model.addAttribute("artistas", artistaServices.getAll());
        model.addAttribute("activePage", "artistas");
        return "administrador/artistas/listArtista";
    }

    // ─── CREATE: Mostrar formulario ───────────────────────────────────────────
    // GET /admin/artistas/crear
    @GetMapping("/crear")
    public String mostrarCrear(Model model) {
        model.addAttribute("artista", new Artista());
        model.addAttribute("activePage", "artistas");
        return "administrador/artistas/formArtista";
    }

    // ─── CREATE: Guardar nuevo ────────────────────────────────────────────────
    // POST /admin/artistas/crear
    @PostMapping("/crear")
    public String crear(@ModelAttribute("artista") Artista artista,
                        RedirectAttributes redirectAttributes,
                        Model model) {

        String error = artistaServices.validar(artista, true);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("activePage", "artistas");
            return "administrador/artistas/formArtista";
        }

        artistaServices.save(artista);
        redirectAttributes.addFlashAttribute("mensaje", "Artista creado exitosamente.");
        return "redirect:/admin/artistas/";
    }

    // ─── UPDATE: Mostrar formulario con datos ─────────────────────────────────
    // GET /admin/artistas/editar/{id}
    @GetMapping("/editar/{id}")
    public String mostrarEditar(@PathVariable int id, Model model,
                                RedirectAttributes redirectAttributes) {

        Artista artista = artistaServices.getById(id);
        if (artista == null) {
            redirectAttributes.addFlashAttribute("error", "Artista no encontrado.");
            return "redirect:/admin/artistas/";
        }

        model.addAttribute("artista", artista);
        model.addAttribute("activePage", "artistas");
        return "administrador/artistas/formArtista";
    }

    // ─── UPDATE: Guardar cambios ──────────────────────────────────────────────
    // POST /admin/artistas/editar/{id}
    @PostMapping("/editar/{id}")
    public String editar(@PathVariable int id,
                         @ModelAttribute("artista") Artista artista,
                         RedirectAttributes redirectAttributes,
                         Model model) {

        artista.setIdArtista(id);

        String error = artistaServices.validar(artista, false);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("activePage", "artistas");
            return "administrador/artistas/formArtista";
        }

        artistaServices.save(artista);
        redirectAttributes.addFlashAttribute("mensaje", "Artista actualizado exitosamente.");
        return "redirect:/admin/artistas/";
    }

    // ─── DELETE: Eliminar artista ─────────────────────────────────────────────
    // POST /admin/artistas/eliminar/{id}
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id, RedirectAttributes redirectAttributes) {

        String error = artistaServices.validarEliminar(id);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:/admin/artistas/";
        }

        artistaServices.delete(id);
        redirectAttributes.addFlashAttribute("mensaje", "Artista eliminado exitosamente.");
        return "redirect:/admin/artistas/";
    }
}