package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Reporte;
import cr.ac.una.spotify.repository.ReporteRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReporteServices {

    @Autowired
    private ReporteRepository reporteRepository;

    public List<Reporte.UsuarioCancion> getCancionesPorUsuario() {
        return reporteRepository.cancionesPorUsuario();
    }

    public List<Reporte.PlaylistCancion> getCancionesPorPlaylist() {
        return reporteRepository.cancionesPorPlaylist();
    }

    public Reporte.UsuarioCancion getTopUsuarioCanciones() {
        return reporteRepository.topUsuarioCanciones();
    }

    public Reporte.PlaylistCancion getTopPlaylistCanciones() {
        return reporteRepository.topPlaylistCanciones();
    }
}