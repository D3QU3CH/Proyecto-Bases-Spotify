package cr.ac.una.spotify.services;

import cr.ac.una.spotify.domain.Artista;
import cr.ac.una.spotify.domain.Cancion;
import cr.ac.una.spotify.repository.ArtistaRepository;
import cr.ac.una.spotify.repository.CancionRepository;
import cr.ac.una.spotify.repository.GeneroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CancionServices implements CRUD<Cancion> {

    @Autowired
    private CancionRepository dao;

    @Autowired
    private ArtistaRepository artistaRepository;

    @Autowired
    private GeneroRepository generoRepository;

    @Override
    public void save(Cancion item) {
        dao.save(item);
    }

    @Override
    public void delete(int id) {
        dao.deleteById(id);
    }

    @Override
    public List<Cancion> getAll() {
        return dao.findAll();
    }

    @Override
    public Cancion getById(int id) {
        return dao.findById(id).orElse(null);
    }

    public void saveConRelaciones(Cancion cancion,
            List<Integer> artistaIds,
            List<Integer> generoIds) {

        List<Artista> artistas = new java.util.ArrayList<>();
        if (artistaIds != null && !artistaIds.isEmpty()) {
            artistas = artistaRepository.findAllById(artistaIds);
            cancion.setArtistas(artistas);
        } else {
            cancion.setArtistas(new java.util.ArrayList<>());
        }

        if (generoIds != null && !generoIds.isEmpty()) {
            cancion.setGeneros(generoRepository.findAllById(generoIds));
        } else {
            cancion.setGeneros(new java.util.ArrayList<>());
        }

        dao.save(cancion);

        // Si hay 2 o más artistas, registrar colaboraciones entre todos los pares
        if (artistas.size() >= 2) {
            registrarColaboraciones(artistas);
        }
    }

    private void registrarColaboraciones(List<Artista> artistas) {
        // Genera todos los pares posibles: A colabora con B y B colabora con A
        for (int i = 0; i < artistas.size(); i++) {
            for (int j = 0; j < artistas.size(); j++) {
                if (i != j) {
                    Artista artista = artistas.get(i);
                    Artista colaborador = artistas.get(j);

                    // Solo agregar si no existe ya esa colaboración
                    if (artista.getColaboradores() == null) {
                        artista.setColaboradores(new java.util.ArrayList<>());
                    }
                    if (!artista.getColaboradores().contains(colaborador)) {
                        artista.getColaboradores().add(colaborador);
                        artistaRepository.save(artista);
                    }
                }
            }
        }
    }

    public String validar(Cancion cancion, boolean esNuevo) {

        if (cancion.getTitulo() == null || cancion.getTitulo().trim().isEmpty()) {
            return "El título de la canción es obligatorio.";
        }

        if (cancion.getDuracion() == null || cancion.getDuracion() <= 0) {
            return "La duración debe ser mayor a 0 segundos.";
        }

        if (cancion.getDuracion() > 7200) {
            return "La duración no puede superar las 2 horas (7200 segundos).";
        }

        return null;
    }

    public String validarEliminar(int id) {
        if (getById(id) == null) {
            return "La canción no existe.";
        }
        return null;
    }
}
