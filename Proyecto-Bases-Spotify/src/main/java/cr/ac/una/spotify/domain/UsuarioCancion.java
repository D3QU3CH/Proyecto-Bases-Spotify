package cr.ac.una.spotify.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "Usuario_Cancion")
public class UsuarioCancion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "id_cancion")
    private Cancion cancion;

    @Column(name = "reproducciones")
    private Integer reproducciones = 0;

    public UsuarioCancion() {
    }

    public UsuarioCancion(Usuario usuario, Cancion cancion) {
        this.usuario = usuario;
        this.cancion = cancion;
        this.reproducciones = 1;
    }

    public Integer getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Cancion getCancion() {
        return cancion;
    }

    public void setCancion(Cancion cancion) {
        this.cancion = cancion;
    }

    public Integer getReproducciones() {
        return reproducciones;
    }

    public void setReproducciones(Integer reproducciones) {
        this.reproducciones = reproducciones;
    }

    public void incrementar() {
        this.reproducciones++;
    }
}
