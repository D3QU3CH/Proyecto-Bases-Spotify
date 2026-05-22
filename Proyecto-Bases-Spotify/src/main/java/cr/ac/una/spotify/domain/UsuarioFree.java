package cr.ac.una.spotify.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "UsuarioFree")
public class UsuarioFree {
    
    @Id
    @Column(name = "id_usuario")
    private int id; 
        
    @OneToOne
    @MapsId
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    private int cantidadDeSaltos;

    public UsuarioFree() {
    }
    
    public int getId() { return id; }
    
    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public int getCantidadDeSaltos() {
        return cantidadDeSaltos;
    }

    public void setCantidadDeSaltos(int cantidadDeSaltos) {
        this.cantidadDeSaltos = cantidadDeSaltos;
    }
}
