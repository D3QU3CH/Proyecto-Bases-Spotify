package cr.ac.una.spotify.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "Canción")
public class Cancion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cancion")
    private Integer idCancion;

    private String titulo;

    private Double duracion;

    public Cancion() {
    }

    public Cancion(String titulo, Double duracion) {
        this.titulo = titulo;
        this.duracion = duracion;
    }

    public Integer getIdCancion() {
        return idCancion;
    }

    public void setIdCancion(Integer idCancion) {
        this.idCancion = idCancion;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Double getDuracion() {
        return duracion;
    }

    public void setDuracion(Double duracion) {
        this.duracion = duracion;
    }

    // ─── Utilitario: duración en formato mm:ss ────────────────────────────────
    public String getDuracionFormateada() {
        if (duracion == null) {
            return "0:00";
        }
        int mins = duracion.intValue() / 60;
        int segs = duracion.intValue() % 60;
        return String.format("%d:%02d", mins, segs);
    }
}
