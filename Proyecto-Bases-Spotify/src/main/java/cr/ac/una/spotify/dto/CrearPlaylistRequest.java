package cr.ac.una.spotify.dto;

import java.util.List;

public class CrearPlaylistRequest {

    private String nombre;
    private List<CancionSeleccionadaDTO> canciones;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<CancionSeleccionadaDTO> getCanciones() {
        return canciones;
    }

    public void setCanciones(List<CancionSeleccionadaDTO> canciones) {
        this.canciones = canciones;
    }
}