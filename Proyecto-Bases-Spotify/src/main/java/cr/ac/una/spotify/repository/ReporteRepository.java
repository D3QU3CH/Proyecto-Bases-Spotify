package cr.ac.una.spotify.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class ReporteRepository {

    @PersistenceContext
    private EntityManager em;

    // Reporte 1 — Canciones reproducidas por cada usuario
    public List<Object[]> cancionesPorUsuario() {
        return em.createNativeQuery("""
                SELECT u.nombre, COUNT(uc.id_cancion) AS total
                FROM dbo.Usuario u
                INNER JOIN dbo.Usuario_Cancion uc ON u.id_usuario = uc.id_usuario
                GROUP BY u.id_usuario, u.nombre
                ORDER BY total DESC
                """).getResultList();
    }

    // Reporte 2 — Canciones por playlist
    public List<Object[]> cancionesPorPlaylist() {
        return em.createNativeQuery("""
                SELECT p.nombre, COUNT(uacp.id_cancion) AS total
                FROM dbo.Playlist p
                INNER JOIN dbo.Usuario_Agrega_Cancion_Playlist uacp ON p.id_playlist = uacp.id_playlist
                GROUP BY p.id_playlist, p.nombre
                ORDER BY total DESC
                """).getResultList();
    }

    // Reporte 3 — Usuario con más reproducciones (TOP 1)
    public Object[] topUsuario() {
        List<Object[]> rows = em.createNativeQuery("""
                SELECT TOP 1 u.nombre, COUNT(uc.id_cancion) AS total
                FROM dbo.Usuario u
                INNER JOIN dbo.Usuario_Cancion uc ON u.id_usuario = uc.id_usuario
                GROUP BY u.id_usuario, u.nombre
                ORDER BY total DESC
                """).getResultList();
        return rows.isEmpty() ? null : rows.get(0);
    }

    // Reporte 4 — Playlist con más canciones (TOP 1)
    public Object[] topPlaylist() {
        List<Object[]> rows = em.createNativeQuery("""
                SELECT TOP 1 p.nombre, COUNT(uacp.id_cancion) AS total
                FROM dbo.Playlist p
                INNER JOIN dbo.Usuario_Agrega_Cancion_Playlist uacp ON p.id_playlist = uacp.id_playlist
                GROUP BY p.id_playlist, p.nombre
                ORDER BY total DESC
                """).getResultList();
        return rows.isEmpty() ? null : rows.get(0);
    }

    // Reporte 5 — Promedio de duración de canciones por álbum
    public List<Object[]> promedioDuracionPorAlbum() {
        return em.createNativeQuery("""
            SELECT a.nombre, CAST(AVG(c.duracion) AS DECIMAL(10,2)) AS promedio, a.portada_url
            FROM dbo.Album a
            INNER JOIN dbo.cancion_album ca ON a.id_album = ca.id_album
            INNER JOIN dbo.Cancion c ON ca.id_cancion = c.id_cancion
            GROUP BY a.id_album, a.nombre, a.portada_url
            ORDER BY promedio DESC
            """).getResultList();
    }
}
