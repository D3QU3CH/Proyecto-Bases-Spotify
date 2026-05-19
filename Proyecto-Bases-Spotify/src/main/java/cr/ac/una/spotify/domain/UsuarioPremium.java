package cr.ac.una.spotify.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "UsuarioPremium")
public class UsuarioPremium extends Usuario {

    private String tipoDePremium;

    public UsuarioPremium() {
    }

    public UsuarioPremium(String nombre, String correo, String contrasena,
            LocalDate fecha_registro, LocalDate fecha_nacimiento,
            String tipoUsuario, String tipoDePremium) {
        super(nombre, correo, contrasena, fecha_registro, fecha_nacimiento, tipoUsuario);
        this.tipoDePremium = tipoDePremium;
    }

    public String getTipoDePremium() {
        return tipoDePremium;
    }

    public void setTipoDePremium(String tipoDePremium) {
        this.tipoDePremium = tipoDePremium;
    }

    @Override
    public String toString() {
        return "UsuarioPremium{id=" + getIdUsuario() + ", nombre=" + getNombre()
                + ", tipo=" + tipoDePremium + "}";
    }
}
