package cr.ac.una.spotify.controller;

import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioFree;
import cr.ac.una.spotify.domain.UsuarioPremium;
import cr.ac.una.spotify.services.UsuarioServices;
import java.time.LocalDate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioServices usuarioService;

    public AuthController(UsuarioServices usuarioService) {
        this.usuarioService = usuarioService;
    }

    // ── Login ─────────────────────────────────────────────────────────────────
    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Authentication auth, Model model) {

        // Si ya está logueado, redirigir directo
        if (auth != null && auth.isAuthenticated()) {
            return redirigirPorRol(auth);
        }

        if (error  != null) model.addAttribute("error",  "Correo o contraseña incorrectos.");
        if (logout != null) model.addAttribute("logout", "Sesión cerrada correctamente.");

        return "auth/login";
    }

    // ── Registro (formulario) ─────────────────────────────────────────────────
    @GetMapping("/registro")
    public String registroForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "auth/registro";
    }

    // ── Registro (guardar) ────────────────────────────────────────────────────
    @PostMapping("/registro")
    public String registrar(@RequestParam String nombre,
                            @RequestParam String correo,
                            @RequestParam String contrasena,
                            @RequestParam String fecha_nacimiento,
                            @RequestParam String tipoUsuario,
                            @RequestParam(required = false, defaultValue = "0") int cantidadDeSaltos,
                            @RequestParam(required = false) String tipoDePremium,
                            RedirectAttributes flash) {
        try {
            LocalDate nacimiento = LocalDate.parse(fecha_nacimiento);

            if ("FREE".equalsIgnoreCase(tipoUsuario)) {
                UsuarioFree u = new UsuarioFree(nombre, correo, contrasena,
                        LocalDate.now(), nacimiento, "FREE", cantidadDeSaltos);
                usuarioService.registrar(u);

            } else if ("PREMIUM".equalsIgnoreCase(tipoUsuario)) {
                UsuarioPremium u = new UsuarioPremium(nombre, correo, contrasena,
                        LocalDate.now(), nacimiento, "PREMIUM", tipoDePremium);
                usuarioService.registrar(u);

            } else {
                throw new IllegalArgumentException("Tipo de usuario inválido.");
            }

            flash.addFlashAttribute("exitoso", "Cuenta creada. Ya podés iniciar sesión.");
            return "redirect:/auth/login";

        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/auth/registro";
        }
    }

    // ── Punto de entrada post-login ───────────────────────────────────────────
    @GetMapping("/")
    public String root(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return "redirect:/auth/login";
        return redirigirPorRol(auth);
    }

    // ── Helper: redirige según tipoUsuario en la BD ───────────────────────────
    private String redirigirPorRol(Authentication auth) {
        Usuario u = usuarioService.getByCorreo(auth.getName());
        if (u != null && "ADMIN".equals(u.getTipoUsuario())) return "redirect:/admin/home";
        return "redirect:/cliente/home";
    }
}