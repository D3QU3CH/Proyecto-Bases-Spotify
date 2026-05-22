package cr.ac.una.spotify.controller;

import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioFree;
import cr.ac.una.spotify.services.UsuarioFreeServices;
import cr.ac.una.spotify.services.UsuarioServices;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioServices usuarioService;

    @Autowired
    private UsuarioFreeServices usuarioFreeServices;

    public AuthController(UsuarioServices usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            Authentication auth, Model model) {
        if (auth != null && auth.isAuthenticated()) {
            return redirigirPorRol(auth);
        }
        if (error != null) {
            model.addAttribute("error", "Correo o contraseña incorrectos.");
        }
        if (logout != null) {
            model.addAttribute("logout", "Sesión cerrada correctamente.");
        }
        return "auth/login";
    }

    @GetMapping("/registro")
    public String registroForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "auth/registro";
    }

    @PostMapping("/registro")
    public String registrar(@RequestParam String nombre,
            @RequestParam String correo,
            @RequestParam String contrasena,
            @RequestParam String fecha_nacimiento,
            Model model) {

        // Construir Usuario padre con los datos del formulario
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setContrasena(contrasena);
        u.setTipoUsuario("FREE");
        u.setFecha_registro(LocalDate.now());

        try {
            u.setFecha_nacimiento(LocalDate.parse(fecha_nacimiento));
        } catch (Exception e) {
            model.addAttribute("error", "La fecha de nacimiento no tiene un formato válido.");
            model.addAttribute("usuario", u);
            return "auth/registro";
        }

        // Validar
        String error = usuarioService.validar(u, true);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("usuario", u);
            return "auth/registro";
        }

        // Guardar padre y luego la fila hija FREE
        usuarioService.registrar(u);
        usuarioFreeServices.agregar(u);

        model.addAttribute("exitoso", "Cuenta creada. Ya podés iniciar sesión.");
        return "auth/login";
    }

    @GetMapping("/")
    public String root(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/auth/login";
        }
        return redirigirPorRol(auth);
    }

    private String redirigirPorRol(Authentication auth) {
        Usuario u = usuarioService.getByCorreo(auth.getName());
        if (u != null && "ADMIN".equals(u.getTipoUsuario())) {
            return "redirect:/admin/home";
        }
        return "redirect:/cliente/home";
    }
}