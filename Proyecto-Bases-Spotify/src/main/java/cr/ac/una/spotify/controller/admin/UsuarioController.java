package cr.ac.una.spotify.controller.admin;

import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.services.UsuarioServices;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioServices usuarioServices;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("title", "Gestión de Usuarios");
        model.addAttribute("usuarios", usuarioServices.getAll());
        model.addAttribute("activePage", "usuarios");
        return "administrador/usuario/usuarios";
    }

    @GetMapping("/add")
    public String add(Model model) {
        Usuario u = new Usuario();
        u.setFecha_registro(LocalDate.now());
        model.addAttribute("usuario", u);
        model.addAttribute("formTitle", "Nuevo Usuario");
        return "administrador/usuario/formUsuario";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Usuario usuarioNew, Model model) {
        boolean esNuevo = usuarioNew.getIdUsuario() == 0;
        String error = usuarioServices.validar(usuarioNew, esNuevo);

        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("usuario", usuarioNew);
            model.addAttribute("formTitle", esNuevo ? "Nuevo Usuario" : "Editar Usuario");
            return "administrador/usuario/formUsuario";
        }

        if (esNuevo) {
            usuarioServices.registrar(usuarioNew);
        } else {
            Usuario existente = usuarioServices.getById(usuarioNew.getIdUsuario());
            if (usuarioNew.getContrasena() == null || usuarioNew.getContrasena().isBlank()) {
                usuarioNew.setContrasena(existente.getContrasena());
            } else {
                usuarioNew.setContrasena(passwordEncoder.encode(usuarioNew.getContrasena()));
            }
            usuarioServices.save(usuarioNew);
        }

        return "redirect:/admin/usuarios/";
    }

    @GetMapping("/edit")
    public String edit(@RequestParam int id, Model model, RedirectAttributes redirectAttrs) {
        Usuario usuario = usuarioServices.getById(id);
        if (usuario == null) {
            redirectAttrs.addFlashAttribute("error", "El usuario no existe.");
            return "redirect:/admin/usuarios/";
        }

        String error = usuarioServices.validar(usuario, false);

        model.addAttribute("usuario", usuario);
        model.addAttribute("formTitle", "Editar Usuario");

        if (error != null) {
            model.addAttribute("error", error);
        }

        return "administrador/usuario/formUsuario";
    }

    @GetMapping("/delete")
    public String delete(@RequestParam int id, RedirectAttributes redirectAttrs) {
        String error = usuarioServices.validarEliminar(id);
        if (error != null) {
            redirectAttrs.addFlashAttribute("error", error);
            return "redirect:/admin/usuarios/";
        }
        usuarioServices.delete(id);
        redirectAttrs.addFlashAttribute("exitoso", "Usuario eliminado correctamente.");
        return "redirect:/admin/usuarios/";
    }
}
