package cr.ac.una.spotify.controller.admin;

import cr.ac.una.spotify.domain.Album;
import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.services.AlbumService;
import cr.ac.una.spotify.services.ArtistaServices;
import cr.ac.una.spotify.services.CancionServices;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/albums")
public class AlbumController {

    @Autowired
    private AlbumService albumService;
    @Autowired
    private ArtistaServices artistaServices;
    @Autowired
    private CancionServices cancionServices;

    @GetMapping("/")
    public String listar(Model model) {
        model.addAttribute("albums", albumService.getAll());
        model.addAttribute("activePage", "albums");
        return "administrador/albums/listAlbum";
    }

    @GetMapping("/crear")
    public String mostrarCrear(Model model) {
        model.addAttribute("album", new Album());
        model.addAttribute("artistasDisponibles", artistaServices.getAll());
        model.addAttribute("cancionesDisponibles", cancionServices.getAll());
        model.addAttribute("activePage", "albums");
        return "administrador/albums/formAlbum";
    }

    @PostMapping("/crear")
    public String crear(@ModelAttribute("album") Album album,
            @RequestParam(value = "artistaId", required = false) Integer artistaId,
            @RequestParam(value = "cancionIds", required = false) List<Integer> cancionIds,
            RedirectAttributes redirectAttributes,
            Model model) {

        // Set artista temporarily for validation
        if (artistaId != null) {
            Artista a = artistaServices.getById(artistaId);
            album.setArtista(a);
        }

        String error = albumService.validar(album, true);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("artistasDisponibles", artistaServices.getAll());
            model.addAttribute("cancionesDisponibles", cancionServices.getAll());
            model.addAttribute("activePage", "albums");
            return "administrador/albums/formAlbum";
        }

        albumService.saveConRelaciones(album, artistaId, cancionIds);
        redirectAttributes.addFlashAttribute("mensaje", "Álbum creado exitosamente.");
        return "redirect:/admin/albums/";
    }

    @GetMapping("/editar/{id}")
    public String mostrarEditar(@PathVariable int id, Model model,
            RedirectAttributes redirectAttributes) {
        Album album = albumService.getById(id);
        if (album == null) {
            redirectAttributes.addFlashAttribute("error", "Álbum no encontrado.");
            return "redirect:/admin/albums/";
        }

        // AGREGÁ ESTO TEMPORALMENTE
        System.out.println("Fecha: " + album.getFechaLanzamiento());
        System.out.println("Nombre: " + album.getNombre());
        System.out.println("Artista: " + album.getArtista());
        System.out.println("Canciones: " + album.getCanciones());

        model.addAttribute("album", album);
        model.addAttribute("artistasDisponibles", artistaServices.getAll());
        model.addAttribute("cancionesDisponibles", cancionServices.getAll());
        model.addAttribute("activePage", "albums");
        return "administrador/albums/formAlbum";
    }

    @PostMapping("/editar/{id}")
    public String editar(@PathVariable int id,
            @ModelAttribute("album") Album album,
            @RequestParam(value = "artistaId", required = false) Integer artistaId,
            @RequestParam(value = "cancionIds", required = false) List<Integer> cancionIds,
            RedirectAttributes redirectAttributes,
            Model model) {

        album.setIdAlbum(id);

        if (artistaId != null) {
            album.setArtista(artistaServices.getById(artistaId));
        }

        String error = albumService.validar(album, false);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("artistasDisponibles", artistaServices.getAll());
            model.addAttribute("cancionesDisponibles", cancionServices.getAll());
            model.addAttribute("activePage", "albums");
            return "administrador/albums/formAlbum";
        }

        albumService.saveConRelaciones(album, artistaId, cancionIds);
        redirectAttributes.addFlashAttribute("mensaje", "Álbum actualizado exitosamente.");
        return "redirect:/admin/albums/";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable int id, RedirectAttributes redirectAttributes) {
        String error = albumService.validarEliminar(id);
        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:/admin/albums/";
        }
        albumService.delete(id);
        redirectAttributes.addFlashAttribute("mensaje", "Álbum eliminado exitosamente.");
        return "redirect:/admin/albums/";
    }
}
