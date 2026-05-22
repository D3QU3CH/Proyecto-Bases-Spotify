/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioFree;
import cr.ac.una.spotify.repository.UsuarioFreeRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioFreeServices implements CRUD<UsuarioFree> {

    @Autowired
    private UsuarioFreeRepository dao;

    @Override
    public void save(UsuarioFree item) {
        dao.save(item);
    }

    @Override
    @Transactional
    public void delete(int idUsuario) {
        dao.findByUsuario_IdUsuario(idUsuario).ifPresent(dao::delete);
    }

    @Override
    public List<UsuarioFree> getAll() {
        return dao.findAll();
    }

    @Override
    public UsuarioFree getById(int idUsuario) {
        return dao.findByUsuario_IdUsuario(idUsuario).orElse(null);
    }

    @Transactional
    public void agregar(Usuario usuario) {
        UsuarioFree f = new UsuarioFree();
        f.setUsuario(usuario);
        f.setCantidadDeSaltos(6);
        dao.save(f);
    }

    @Transactional
    public void eliminar(int idUsuario) {
        delete(idUsuario); // delega al método de la interfaz
    }
}