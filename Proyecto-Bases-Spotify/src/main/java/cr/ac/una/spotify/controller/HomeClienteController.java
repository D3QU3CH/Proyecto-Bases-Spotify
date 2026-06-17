package cr.ac.una.spotify.controller;

import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.services.ArtistaServices;
import cr.ac.una.spotify.services.CancionServices;
import cr.ac.una.spotify.services.UsuarioServices;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente")
public class HomeClienteController {

    private static final int LIMITE_DESTACADOS = 10;

    @Autowired
    private UsuarioServices usuarioServices;

    // Solo se LEE de estos services (getAll()) para alimentar la vista de inicio.
    // No se toca ArtistaController/CancionController ni sus services.
    @Autowired
    private ArtistaServices artistaServices;

    @Autowired
    private CancionServices cancionServices;

    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());

        List<Artista> artistas = artistaServices.getAll().stream()
                .sorted(Comparator.comparing(Artista::getIdArtista).reversed())
                .limit(LIMITE_DESTACADOS)
                .collect(Collectors.toList());

        List<CancionVista> canciones = cancionServices.getAll().stream()
                .sorted(Comparator.comparing(Cancion::getIdCancion).reversed())
                .limit(LIMITE_DESTACADOS)
                .map(this::aVista)
                .collect(Collectors.toList());

        model.addAttribute("activePage", "home");
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("usuario", usuario);
        model.addAttribute("saludo", saludoSegunHora());
        model.addAttribute("artistas", artistas);
        model.addAttribute("canciones", canciones);

        return "cliente/home/index";
    }

    private CancionVista aVista(Cancion cancion) {
        String artistasTexto = (cancion.getArtistas() == null || cancion.getArtistas().isEmpty())
                ? "Artista desconocido"
                : cancion.getArtistas().stream()
                        .map(Artista::getNombre)
                        .collect(Collectors.joining(", "));

        return new CancionVista(
                cancion.getIdCancion(),
                cancion.getTitulo(),
                cancion.getDuracionFormateada(),
                artistasTexto
        );
    }

    private String saludoSegunHora() {
        int hora = LocalTime.now().getHour();
        if (hora < 12) {
            return "Buenos días";
        } else if (hora < 19) {
            return "Buenas tardes";
        }
        return "Buenas noches";
    }

    /**
     * DTO liviano solo para la vista de inicio: evita tener que navegar
     * listas anidadas (cancion.artistas) directamente desde Thymeleaf.
     */
    public static class CancionVista {

        private final Integer idCancion;
        private final String titulo;
        private final String duracion;
        private final String artistas;

        public CancionVista(Integer idCancion, String titulo, String duracion, String artistas) {
            this.idCancion = idCancion;
            this.titulo = titulo;
            this.duracion = duracion;
            this.artistas = artistas;
        }

        public Integer getIdCancion() {
            return idCancion;
        }

        public String getTitulo() {
            return titulo;
        }

        public String getDuracion() {
            return duracion;
        }

        public String getArtistas() {
            return artistas;
        }
    }
}