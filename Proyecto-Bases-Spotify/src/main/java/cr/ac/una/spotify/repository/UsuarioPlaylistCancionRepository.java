package cr.ac.una.spotify.repository;

import cr.ac.una.spotify.domain.UsuarioPlaylistCancion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface UsuarioPlaylistCancionRepository extends JpaRepository<UsuarioPlaylistCancion, Integer> {

    List<UsuarioPlaylistCancion> findByPlaylist_IdPlaylistOrderByIdAsc(int idPlaylist);

    List<UsuarioPlaylistCancion> findByPlaylist_IdPlaylistAndCancionIsNotNullOrderByIdAsc(int idPlaylist);

    Optional<UsuarioPlaylistCancion> findFirstByPlaylist_IdPlaylistAndCancionIsNotNullOrderByIdAsc(int idPlaylist);

    boolean existsByPlaylist_IdPlaylistAndCancion_IdCancion(int idPlaylist, int idCancion);

    @Modifying
    @Transactional
    @Query("DELETE FROM UsuarioPlaylistCancion u WHERE u.playlist.idPlaylist = :idPlaylist AND u.cancion.idCancion = :idCancion")
    void deleteByPlaylist_IdPlaylistAndCancion_IdCancion(@Param("idPlaylist") int idPlaylist, @Param("idCancion") int idCancion);
}