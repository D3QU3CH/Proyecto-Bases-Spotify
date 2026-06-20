            package cr.ac.una.spotify.controller.admin;

            import cr.ac.una.spotify.domain.Suscripcion;
            import cr.ac.una.spotify.domain.Usuario;
            import cr.ac.una.spotify.services.SuscripcionService;
            import cr.ac.una.spotify.services.UsuarioFreeServices;
            import cr.ac.una.spotify.services.UsuarioPremiumServices;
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
                private UsuarioFreeServices usuarioFreeServices;

                @Autowired
                private UsuarioPremiumServices usuarioPremiumServices;

                @Autowired
                private SuscripcionService suscripcionService;

                @Autowired
                private PasswordEncoder passwordEncoder;

                // ── Index ─────────────────────────────────────────────────────────────────
                @GetMapping("/")
                public String index(Model model) {
                    model.addAttribute("title", "Gestión de Usuarios");
                    model.addAttribute("usuarios", usuarioServices.getAll());
                    model.addAttribute("activePage", "usuarios");
                    return "administrador/usuario/usuarios";
                }

                // ── Add ───────────────────────────────────────────────────────────────────
                @GetMapping("/add")
                public String add(Model model) {
                    Usuario u = new Usuario();
                    u.setFecha_registro(LocalDate.now());
                    model.addAttribute("usuario", u);
                    model.addAttribute("plantillas", suscripcionService.getAll());
                    model.addAttribute("formTitle", "Nuevo Usuario");
                    return "administrador/usuario/formUsuario";
                }

                // ── Edit ──────────────────────────────────────────────────────────────────
                @GetMapping("/edit")
                public String edit(@RequestParam int id, Model model, RedirectAttributes redirectAttrs) {
                    Usuario usuario = usuarioServices.getById(id);
                    if (usuario == null) {
                        redirectAttrs.addFlashAttribute("error", "El usuario no existe.");
                        return "redirect:/admin/usuarios/";
                    }

                    Integer suscripcionSeleccionada = null;
                    if ("PREMIUM".equals(usuario.getTipoUsuario())) {
                        Suscripcion s = usuarioServices.getSuscripcion(id);
                        if (s != null) {
                            suscripcionSeleccionada = s.getId();
                        }
                    }

                    model.addAttribute("usuario", usuario);
                    model.addAttribute("plantillas", suscripcionService.getAll());
                    model.addAttribute("suscripcionSeleccionada", suscripcionSeleccionada);
                    model.addAttribute("formTitle", "Editar Usuario");
                    return "administrador/usuario/formUsuario";
                }

                // ── Save ──────────────────────────────────────────────────────────────────
                @PostMapping("/save")
                public String save(@ModelAttribute Usuario usuarioNew,
                        @RequestParam(required = false) Integer idPlantilla,
                        Model model,
                        RedirectAttributes redirectAttrs) {

                    boolean esNuevo = usuarioNew.getIdUsuario() == 0;
                    String error = usuarioServices.validar(usuarioNew, esNuevo);

                    if (error == null && "PREMIUM".equals(usuarioNew.getTipoUsuario()) && idPlantilla == null) {
                        error = "Debés seleccionar un plan de suscripción.";
                    }

                    if (error != null) {
                        model.addAttribute("error", error);
                        model.addAttribute("usuario", usuarioNew);
                        model.addAttribute("plantillas", suscripcionService.getAll());
                        model.addAttribute("formTitle", esNuevo ? "Nuevo Usuario" : "Editar Usuario");
                        return "administrador/usuario/formUsuario";
                    }

                    if (esNuevo) {
                        crearUsuarioSegunTipo(usuarioNew, idPlantilla);
                    } else {
                        editarUsuarioSegunTipo(usuarioNew, idPlantilla);
                    }

                    redirectAttrs.addFlashAttribute("exitoso", "Usuario guardado correctamente.");
                    return "redirect:/admin/usuarios/";
                }

                // ── Delete ────────────────────────────────────────────────────────────────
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

                // ── Helpers ───────────────────────────────────────────────────────────────
                private void crearUsuarioSegunTipo(Usuario datos, Integer idPlantilla) {
                    // 1. Guardar padre primero para generar el id
                    usuarioServices.registrar(datos);

                    // 2. Crear fila hija según tipo
                    switch (datos.getTipoUsuario()) {
                        case "FREE" ->
                            usuarioFreeServices.agregar(datos);

                        case "PREMIUM" -> {
                            Suscripcion s = suscripcionService.getById(idPlantilla);
                            usuarioPremiumServices.agregar(datos, s);
                        }
                        // ADMIN: no tiene tabla hija
                    }
                }

                private void editarUsuarioSegunTipo(Usuario datos, Integer idPlantilla) {
                    Usuario existente = usuarioServices.getById(datos.getIdUsuario());
                    String tipoAnterior = existente.getTipoUsuario();
                    String tipoNuevo = datos.getTipoUsuario();

                    String contrasenaNueva = (datos.getContrasena() == null || datos.getContrasena().isBlank())
                            ? existente.getContrasena()
                            : passwordEncoder.encode(datos.getContrasena());

                    if (tipoAnterior.equals(tipoNuevo)) {
                        existente.setNombre(datos.getNombre());
                        existente.setCorreo(datos.getCorreo());
                        existente.setFecha_nacimiento(datos.getFecha_nacimiento());
                        existente.setFecha_registro(datos.getFecha_registro());
                        existente.setContrasena(contrasenaNueva);

                        if ("PREMIUM".equals(tipoNuevo) && idPlantilla != null) {
                            var up = usuarioPremiumServices.getById(existente.getIdUsuario());
                            if (up != null) {
                                Suscripcion nuevaSuscripcion = suscripcionService.getById(idPlantilla);
                                up.setSuscripcion(nuevaSuscripcion);

                                LocalDate inicio = LocalDate.now();
                                up.setFechaInicio(inicio);
                                up.setFechaFin(inicio.plusMonths(nuevaSuscripcion.getDuracionMeses()));

                                usuarioPremiumServices.save(up);
                            }
                        }

                        usuarioServices.save(existente);
                        return;
                    }

                    usuarioServices.cambiarTipo(datos, contrasenaNueva, idPlantilla, suscripcionService);
                }
            }
