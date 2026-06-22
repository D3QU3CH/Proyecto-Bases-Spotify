package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Suscripcion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioFree;
import cr.ac.una.spotify.domain.UsuarioPremium;
import cr.ac.una.spotify.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServices implements CRUD<Usuario> {

    @Autowired
    private UsuarioRepository dao;

    @Autowired
    private UsuarioFreeServices usuarioFreeServices;

    @Autowired
    private UsuarioPremiumServices usuarioPremiumServices;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void save(Usuario item) {
        dao.save(item);
    }

    @Override
    public void delete(int id) {
        Usuario u = dao.findById(id).orElse(null);
        if (u != null) {
            dao.delete(u);
        }
    }

    @Override
    public List<Usuario> getAll() {
        return dao.findAll();
    }

    @Override
    public Usuario getById(int id) {
        return dao.findById(id).orElse(null);
    }

    public void registrar(Usuario usuario) {
        usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
        dao.save(usuario);
    }

    public Usuario getByCorreo(String correo) {
        return dao.findByCorreo(correo).orElse(null);
    }

    public String validar(Usuario u, boolean esNuevo) {

        if (u.getNombre() == null || u.getNombre().trim().length() < 2) {
            return "El nombre debe tener al menos 2 caracteres.";
        }

        if (u.getFecha_nacimiento() == null) {
            return "La fecha de nacimiento es obligatoria.";
        }
        if (u.getFecha_nacimiento().isAfter(LocalDate.now().minusYears(13))) {
            return "El usuario debe tener al menos 13 años.";
        }

        if (u.getCorreo() == null || !u.getCorreo().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return "El correo no tiene un formato válido.";
        }

        if (u.getTipoUsuario() == null || u.getTipoUsuario().trim().isEmpty()) {
            return "Debe seleccionar un tipo de usuario.";
        }

        // Correo duplicado
        if (esNuevo && dao.existsByCorreo(u.getCorreo())) {
            return "Ya existe un usuario con ese correo.";
        }
        if (!esNuevo) {
            Usuario existente = dao.findById(u.getIdUsuario()).orElse(null);
            if (existente != null && !existente.getCorreo().equals(u.getCorreo())
                    && dao.existsByCorreo(u.getCorreo())) {
                return "Ya existe un usuario con ese correo.";
            }
        }

        // Contraseña
        if (esNuevo) {
            if (u.getContrasena() == null || u.getContrasena().length() < 8) {
                return "La contraseña debe tener al menos 8 caracteres.";
            }
        } else {
            if (u.getContrasena() != null && !u.getContrasena().isBlank()
                    && u.getContrasena().length() < 8) {
                return "Si cambiás la contraseña debe tener al menos 8 caracteres.";
            }
        }

        return null;
    }

    public String validarEliminar(int id) {
        Usuario u = getById(id);
        if (u == null) {
            return "El usuario no existe.";
        }
        return null;
    }

    // getSuscripcionDeUsuario: ahora se consulta por el service, no por instanceof
    public Suscripcion getSuscripcion(int idUsuario) {
        UsuarioPremium up = usuarioPremiumServices.getById(idUsuario);
        return up != null ? up.getSuscripcion() : null;
    }

    // SIN @Transactional aquí
    public void cambiarTipo(Usuario datos, String contrasenaNueva,
            Integer idSuscripcion, SuscripcionService suscripcionService) {

        String tipoAnterior = datos.getTipoUsuario(); // viene del form
        // necesitás el tipo anterior, buscalo antes
        Usuario padre = dao.findById(datos.getIdUsuario()).orElse(null);
        String tipoViejo = padre.getTipoUsuario();
        String tipoNuevo = datos.getTipoUsuario();

        // 1. Eliminar hijo anterior (cada uno en su propia transacción)
        switch (tipoViejo) {
            case "FREE" ->
                usuarioFreeServices.delete(padre.getIdUsuario());

            case "PREMIUM" ->
                usuarioPremiumServices.delete(padre.getIdUsuario());
        }

        // 2. Actualizar padre (nueva transacción limpia)
        padre = dao.findById(datos.getIdUsuario()).orElse(null); // recargar
        padre.setNombre(datos.getNombre());
        padre.setCorreo(datos.getCorreo());
        padre.setFecha_nacimiento(datos.getFecha_nacimiento());
        padre.setFecha_registro(datos.getFecha_registro());
        padre.setContrasena(contrasenaNueva);
        padre.setTipoUsuario(tipoNuevo);
        dao.saveAndFlush(padre);

        // 3. Crear nuevo hijo
        switch (tipoNuevo) {
            case "FREE" ->
                usuarioFreeServices.agregar(padre.getIdUsuario());
            case "PREMIUM" ->
                usuarioPremiumServices.agregar(padre.getIdUsuario(),
                        suscripcionService.getById(idSuscripcion));
        }
    }
}
