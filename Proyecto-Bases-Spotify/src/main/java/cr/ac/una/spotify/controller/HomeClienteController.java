package cr.ac.una.spotify.controller;

import cr.ac.una.spotify.domain.Album;
import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.service.UsuarioCancionServices;
import cr.ac.una.spotify.services.AlbumService;
import cr.ac.una.spotify.services.ArtistaServices;
import cr.ac.una.spotify.services.CancionServices;
import cr.ac.una.spotify.services.DeezerService;
import cr.ac.una.spotify.services.UsuarioServices;
import jakarta.servlet.http.HttpServletResponse;
import java.security.Principal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/cliente")
public class HomeClienteController {

    private static final int LIMITE_DESTACADOS = 10;

    @Autowired
    private UsuarioServices usuarioServices;
    @Autowired
    private ArtistaServices artistaServices;
    @Autowired
    private CancionServices cancionServices;
    @Autowired
    private AlbumService albumService;

    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        Usuario usuario = usuarioServices.getByCorreo(authentication.getName());

        List<Artista> artistas = artistaServices.getAll().stream()
                .sorted(Comparator.comparing(Artista::getIdArtista).reversed())
                .limit(LIMITE_DESTACADOS)
                .collect(Collectors.toList());

        List<Cancion> canciones = cancionServices.getAll().stream()
                .sorted(Comparator.comparing(Cancion::getIdCancion).reversed())
                .limit(LIMITE_DESTACADOS)
                .collect(Collectors.toList());

        List<Cancion> topCanciones = cancionServices.getTopCanciones(8);

        List<Album> albumes = albumService.getAll().stream()
                .sorted(Comparator.comparing(Album::getIdAlbum).reversed())
                .limit(LIMITE_DESTACADOS)
                .collect(Collectors.toList());

        model.addAttribute("activePage", "home");
        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("usuario", usuario);
        model.addAttribute("artistas", artistas);
        model.addAttribute("canciones", canciones);
        model.addAttribute("topCanciones", topCanciones);
        model.addAttribute("albumes", albumes);
        return "cliente/home/index";
    }

    @GetMapping("/audio")
    @ResponseBody
    public ResponseEntity<byte[]> audio(@RequestParam String url,
            HttpServletResponse response) {
        try {
            java.net.URL audioUrl = new java.net.URL(url);
            byte[] bytes = audioUrl.openStream().readAllBytes();
            return ResponseEntity.ok()
                    .header("Content-Type", "audio/mpeg")
                    .header("Accept-Ranges", "bytes")
                    .body(bytes);
        } catch (Exception e) {
            return ResponseEntity.status(502).build();
        }
    }

}
