package cr.ac.una.spotify.services;

import java.util.List;

public interface CRUD<T> {

    void save(T item);

    void delete(int id);

    List<T> getAll();

    T getById(int id);
}
