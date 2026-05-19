package cr.ac.una.spotify.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "UsuarioFree")
public class UsuarioFree extends Usuario {

    private int cantidadDeSaltos;

    public UsuarioFree() {
    }

    public UsuarioFree(String nombre, String correo, String contrasena,
            LocalDate fecha_registro, LocalDate fecha_nacimiento,
            String tipoUsuario, int cantidadDeSaltos) {
        super(nombre, correo, contrasena, fecha_registro, fecha_nacimiento, tipoUsuario);
        this.cantidadDeSaltos = cantidadDeSaltos;
    }

    public int getCantidadDeSaltos() {
        return cantidadDeSaltos;
    }

    public void setCantidadDeSaltos(int cantidadDeSaltos) {
        this.cantidadDeSaltos = cantidadDeSaltos;
    }

    @Override
    public String toString() {
        return "UsuarioFree{id=" + getIdUsuario() + ", nombre=" + getNombre()
                + ", saltos=" + cantidadDeSaltos + "}";
    }
}
