package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioServices implements CRUD<Usuario> {

    @Autowired
    private UsuarioRepository dao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void save(Usuario item) {
        dao.save(item);
    }

    @Override
    public void delete(int id) {
        dao.deleteById(id);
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
        if (dao.existsByCorreo(usuario.getCorreo())) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }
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
}
