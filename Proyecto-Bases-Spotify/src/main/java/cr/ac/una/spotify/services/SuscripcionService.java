package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Suscripcion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.repository.SuscripcionRepository;
import cr.ac.una.spotify.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class SuscripcionService {

    @Autowired
    private SuscripcionRepository suscripcionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<Suscripcion> listarPlantillas() {
        return suscripcionRepository.findByEsPlantillaTrueOrderByNombreAsc();
    }

    @Transactional
    public String crearPlantilla(Suscripcion s) {
        String err = validarPlantilla(s);
        if (err != null) {
            return err;
        }
        s.setEsPlantilla(true);
        s.setUsuario(null);
        s.setFechaInicio(null);
        s.setFechaFin(null);
        suscripcionRepository.save(s);
        return null;
    }

    @Transactional
    public String actualizarPlantilla(int id, Suscripcion datos) {
        Suscripcion existente = suscripcionRepository.findById(id).orElse(null);
        if (existente == null || !existente.isEsPlantilla()) {
            return "Plan no encontrado.";
        }
        String err = validarPlantilla(datos);
        if (err != null) {
            return err;
        }
        existente.setNombre(datos.getNombre().trim());
        existente.setTipo(datos.getTipo());
        existente.setPrecio(datos.getPrecio());
        existente.setCantidad(datos.getCantidad());
        suscripcionRepository.save(existente);
        return null;
    }

    @Transactional
    public String eliminarPlantilla(int id) {
        Suscripcion s = suscripcionRepository.findById(id).orElse(null);
        if (s == null || !s.isEsPlantilla()) {
            return "Plan no encontrado.";
        }
        suscripcionRepository.deleteById(id);
        return null;
    }

    public Optional<Suscripcion> obtenerSuscripcionActiva(int idUsuario) {
        return suscripcionRepository.findByUsuario_IdUsuarioAndEsPlantillaFalse(idUsuario);
    }

    @Transactional
    public String contratar(int idPlantilla, int idUsuario, LocalDate fechaInicio) {
        Suscripcion plantilla = suscripcionRepository.findById(idPlantilla).orElse(null);
        if (plantilla == null || !plantilla.isEsPlantilla()) {
            return "Plan no encontrado.";
        }

        Usuario usuario = usuarioRepository.findById(idUsuario).orElse(null);
        if (usuario == null) {
            return "Usuario no encontrado.";
        }

        suscripcionRepository.findByUsuario_IdUsuarioAndEsPlantillaFalse(idUsuario)
                .ifPresent(suscripcionRepository::delete);

        Suscripcion nueva = new Suscripcion();
        nueva.setNombre(plantilla.getNombre());
        nueva.setTipo(plantilla.getTipo());
        nueva.setPrecio(plantilla.getPrecio());
        nueva.setCantidad(plantilla.getCantidad());
        nueva.setFechaInicio(fechaInicio != null ? fechaInicio : LocalDate.now());
        nueva.setFechaFin(nueva.getFechaInicio().plusMonths(plantilla.getCantidad()));
        nueva.setEsPlantilla(false);
        nueva.setUsuario(usuario);

        usuario.setTipoUsuario(plantilla.getTipo());
        usuarioRepository.save(usuario);

        suscripcionRepository.save(nueva);
        return null;
    }

    @Transactional
    public String cancelar(int idUsuario) {
        Suscripcion s = suscripcionRepository
                .findByUsuario_IdUsuarioAndEsPlantillaFalse(idUsuario).orElse(null);
        if (s == null) {
            return "No tenés una suscripción activa.";
        }

        Usuario usuario = usuarioRepository.findById(idUsuario).orElse(null);
        if (usuario != null) {
            usuario.setTipoUsuario("FREE");
            usuarioRepository.save(usuario);
        }

        suscripcionRepository.delete(s);
        return null;
    }

    public List<Suscripcion> listarTodas() {
        return suscripcionRepository.findByEsPlantillaFalseOrderByFechaInicioDesc();
    }

    public List<Suscripcion> listarPorTipo(String tipo) {
        return suscripcionRepository.findByTipoAndEsPlantillaFalseOrderByFechaInicioDesc(tipo);
    }

    public Suscripcion obtenerPorId(int id) {
        return suscripcionRepository.findById(id).orElse(null);
    }

    private String validarPlantilla(Suscripcion s) {
        if (s.getNombre() == null || s.getNombre().isBlank()) {
            return "El nombre es obligatorio.";
        }
        if (s.getTipo() == null || s.getTipo().isBlank()) {
            return "El tipo es obligatorio.";
        }
        if (s.getPrecio() == null || s.getPrecio().signum() < 0) {
            return "El precio debe ser mayor o igual a 0.";
        }
        if (s.getCantidad() <= 0) {
            return "La duración debe ser mayor a 0 meses.";
        }
        return null;
    }
}
