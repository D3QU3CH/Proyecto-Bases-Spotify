package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.Reporte;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class ReporteRepository {

    @PersistenceContext
    private EntityManager em;

    /**
     * Reporte 1 — Canciones reproducidas por cada usuario.
     * Muestra cuántas canciones ha reproducido cada usuario registrado,
     * ordenado de mayor a menor.
     * Tablas: Usuario → Usuario_Cancion
     */
    public List<Reporte.UsuarioCancion> cancionesPorUsuario() {
        String sql = """
                SELECT u.id_usuario,
                       u.nombre,
                       COUNT(uc.id_cancion) AS total
                FROM dbo.Usuario u
                INNER JOIN dbo.Usuario_Cancion uc ON u.id_usuario = uc.id_usuario
                GROUP BY u.id_usuario, u.nombre
                ORDER BY total DESC
                """;
        List<Object[]> rows = em.createNativeQuery(sql).getResultList();
        return rows.stream()
                .map(r -> new Reporte.UsuarioCancion(
                        ((Number) r[0]).intValue(),
                        (String) r[1],
                        ((Number) r[2]).longValue()))
                .collect(Collectors.toList());
    }

    /**
     * Reporte 2 — Canciones por playlist.
     * Muestra cuántas canciones tiene cada playlist,
     * ordenado de mayor a menor.
     * Tablas: Playlist → Usuario_Agrega_Cancion_Playlist
     */
    public List<Reporte.PlaylistCancion> cancionesPorPlaylist() {
        String sql = """
                SELECT p.id_playlist,
                       p.nombre,
                       COUNT(uacp.id_cancion) AS total
                FROM dbo.Playlist p
                INNER JOIN dbo.Usuario_Agrega_Cancion_Playlist uacp
                       ON p.id_playlist = uacp.id_playlist
                GROUP BY p.id_playlist, p.nombre
                ORDER BY total DESC
                """;
        List<Object[]> rows = em.createNativeQuery(sql).getResultList();
        return rows.stream()
                .map(r -> new Reporte.PlaylistCancion(
                        ((Number) r[0]).intValue(),
                        (String) r[1],
                        ((Number) r[2]).longValue()))
                .collect(Collectors.toList());
    }

    /**
     * Reporte 3 — Usuario con más reproducciones (TOP 1).
     * Devuelve únicamente el usuario que más canciones ha reproducido.
     * Se usa para mostrar la tarjeta destacada en el panel de reportes.
     * Tablas: Usuario → Usuario_Cancion
     */
    public Reporte.UsuarioCancion topUsuarioCanciones() {
        String sql = """
                SELECT TOP 1
                       u.id_usuario,
                       u.nombre,
                       COUNT(uc.id_cancion) AS total
                FROM dbo.Usuario u
                INNER JOIN dbo.Usuario_Cancion uc ON u.id_usuario = uc.id_usuario
                GROUP BY u.id_usuario, u.nombre
                ORDER BY COUNT(uc.id_cancion) DESC
                """;
        List<Object[]> rows = em.createNativeQuery(sql).getResultList();
        if (rows.isEmpty()) return null;
        Object[] r = rows.get(0);
        return new Reporte.UsuarioCancion(
                ((Number) r[0]).intValue(),
                (String) r[1],
                ((Number) r[2]).longValue());
    }

    /**
     * Reporte 4 — Playlist con más canciones (TOP 1).
     * Devuelve únicamente la playlist que más canciones tiene agregadas.
     * Se usa para mostrar la tarjeta destacada en el panel de reportes.
     * Tablas: Playlist → Usuario_Agrega_Cancion_Playlist
     */
    public Reporte.PlaylistCancion topPlaylistCanciones() {
        String sql = """
                SELECT TOP 1
                       p.id_playlist,
                       p.nombre,
                       COUNT(uacp.id_cancion) AS total
                FROM dbo.Playlist p
                INNER JOIN dbo.Usuario_Agrega_Cancion_Playlist uacp
                       ON p.id_playlist = uacp.id_playlist
                GROUP BY p.id_playlist, p.nombre
                ORDER BY COUNT(uacp.id_cancion) DESC
                """;
        List<Object[]> rows = em.createNativeQuery(sql).getResultList();
        if (rows.isEmpty()) return null;
        Object[] r = rows.get(0);
        return new Reporte.PlaylistCancion(
                ((Number) r[0]).intValue(),
                (String) r[1],
                ((Number) r[2]).longValue());
    }
}