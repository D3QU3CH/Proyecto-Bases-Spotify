package cr.ac.una.spotify.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "cancion")
public class Cancion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cancion")
    private Integer idCancion;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "duracion", nullable = false)
    private Double duracion;   // en segundos

    // ─── Constructores ────────────────────────────────────────────────────────
    public Cancion() {}

    public Cancion(String titulo, Double duracion) {
        this.titulo   = titulo;
        this.duracion = duracion;
    }

    // ─── Getters y Setters ────────────────────────────────────────────────────
    public Integer getIdCancion()               { return idCancion; }
    public void setIdCancion(Integer idCancion) { this.idCancion = idCancion; }

    public String getTitulo()                   { return titulo; }
    public void setTitulo(String titulo)        { this.titulo = titulo; }

    public Double getDuracion()                 { return duracion; }
    public void setDuracion(Double duracion)    { this.duracion = duracion; }

    // ─── Utilitario: duración en formato mm:ss ────────────────────────────────
    public String getDuracionFormateada() {
        if (duracion == null) return "0:00";
        int mins = duracion.intValue() / 60;
        int segs = duracion.intValue() % 60;
        return String.format("%d:%02d", mins, segs);
    }
}