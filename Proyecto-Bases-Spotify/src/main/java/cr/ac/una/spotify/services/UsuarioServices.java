package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioFree;
import cr.ac.una.spotify.domain.UsuarioPremium;
import cr.ac.una.spotify.repository.UsuarioRepository;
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
        this.dao.save(item);
    }

    @Override
    public void delete(int id) {
        this.dao.deleteById(id);
    }

    @Override
    public List<Usuario> getAll() {
        return this.dao.findAll();
    }

    @Override
    public Usuario getById(int id) {
        return this.dao.findById(id).orElse(null);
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

    public List<Usuario> getAllExceptCurrentUser(String correo) {
        return dao.findByCorreoNot(correo);
    }
   
}