package cr.ac.una.spotify.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "Usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private int idUsuario;

    private String nombre;
    private String correo;
    private String contrasena;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha_nacimiento;

    @Column(name = "tipoUsuario")
    private String tipoUsuario;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha_registro;

    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL)
    private UsuarioFree usuarioFree;

    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL)
    private UsuarioPremium usuarioPremium;

    public Usuario() {
    }

    public Usuario(String nombre, String correo, String contrasena,
            LocalDate fecha_registro, LocalDate fecha_nacimiento, String tipoUsuario) {
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = contrasena;
        this.fecha_registro = fecha_registro;
        this.fecha_nacimiento = fecha_nacimiento;
        this.tipoUsuario = tipoUsuario;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public void setUsuarioFree(UsuarioFree usuarioFree) {
        this.usuarioFree = usuarioFree;
    }

    public void setUsuarioPremium(UsuarioPremium usuarioPremium) {
        this.usuarioPremium = usuarioPremium;
    }

    public LocalDate getFecha_registro() {
        return fecha_registro;
    }

    public void setFecha_registro(LocalDate fecha_registro) {
        this.fecha_registro = fecha_registro;
    }

    public LocalDate getFecha_nacimiento() {
        return fecha_nacimiento;
    }

    public void setFecha_nacimiento(LocalDate fecha_nacimiento) {
        this.fecha_nacimiento = fecha_nacimiento;
    }

    @Override
    public String toString() {
        return "Usuario{id=" + idUsuario + ", nombre=" + nombre
                + ", correo=" + correo + ", tipo=" + tipoUsuario + "}";
    }
}

