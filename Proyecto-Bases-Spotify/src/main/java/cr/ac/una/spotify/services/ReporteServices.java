package cr.ac.una.spotify.services;

import cr.ac.una.spotify.repository.ReporteRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReporteServices {

    @Autowired
    private ReporteRepository reporteRepository;

    public List<Object[]> getCancionesPorUsuario() {
        return reporteRepository.cancionesPorUsuario();
    }

    public List<Object[]> getCancionesPorPlaylist() {
        return reporteRepository.cancionesPorPlaylist();
    }

    public Object[] getTopUsuario() {
        return reporteRepository.topUsuario();
    }

    public Object[] getTopPlaylist() {
        return reporteRepository.topPlaylist();
    }

    public List<Object[]> getPromedioDuracionPorAlbum() {
        return reporteRepository.promedioDuracionPorAlbum();
    }
}
