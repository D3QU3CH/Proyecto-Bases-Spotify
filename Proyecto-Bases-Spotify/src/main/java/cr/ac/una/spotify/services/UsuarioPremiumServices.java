/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Suscripcion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioPremium;
import cr.ac.una.spotify.repository.UsuarioPremiumRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioPremiumServices implements CRUD<UsuarioPremium> {

    @Autowired
    private UsuarioPremiumRepository dao;

    @Override
    public void save(UsuarioPremium item) {
        dao.save(item);
    }

    @Override
    @Transactional
    public void delete(int idUsuario) {
        dao.findByUsuario_IdUsuario(idUsuario).ifPresent(dao::delete);
    }

    @Override
    public List<UsuarioPremium> getAll() {
        return dao.findAll();
    }

    @Override
    public UsuarioPremium getById(int idUsuario) {
        return dao.findByUsuario_IdUsuario(idUsuario).orElse(null);
    }

    @Transactional
    public void agregar(Usuario usuario, Suscripcion suscripcion) {
        UsuarioPremium p = new UsuarioPremium();
        p.setUsuario(usuario);
        p.setSuscripcion(suscripcion);
        dao.save(p);
    }

    @Transactional
    public void eliminar(int idUsuario) {
        delete(idUsuario);
    }
}
