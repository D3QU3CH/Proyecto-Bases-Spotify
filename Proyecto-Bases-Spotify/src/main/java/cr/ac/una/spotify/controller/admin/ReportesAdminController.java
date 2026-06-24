package cr.ac.una.spotify.controller.admin;

import cr.ac.una.spotify.services.ReporteServices;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/reportes")
public class ReportesAdminController {

    @Autowired
    private ReporteServices reporteServices;

    @GetMapping("/")
    public String verReportes(Model model) {
        model.addAttribute("activePage", "reportes");
        model.addAttribute("cancionesPorUsuario", reporteServices.getCancionesPorUsuario());
        model.addAttribute("cancionesPorPlaylist", reporteServices.getCancionesPorPlaylist());
        model.addAttribute("topUsuario", reporteServices.getTopUsuarioCanciones());
        model.addAttribute("topPlaylist", reporteServices.getTopPlaylistCanciones());
        return "administrador/reportes/reportesAdmin";
    }
}