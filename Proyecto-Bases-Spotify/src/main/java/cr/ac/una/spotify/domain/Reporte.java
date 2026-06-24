package cr.ac.una.spotify.domain;

public class Reporte {

    public static class UsuarioCancion {

        private int idUsuario;
        private String nombre;
        private long totalCanciones;

        public UsuarioCancion(int idUsuario, String nombre, long totalCanciones) {
            this.idUsuario = idUsuario;
            this.nombre = nombre;
            this.totalCanciones = totalCanciones;
        }

        public int getIdUsuario() {
            return idUsuario;
        }

        public String getNombre() {
            return nombre;
        }

        public long getTotalCanciones() {
            return totalCanciones;
        }
    }

    public static class PlaylistCancion {

        private int idPlaylist;
        private String nombre;
        private long totalCanciones;

        public PlaylistCancion(int idPlaylist, String nombre, long totalCanciones) {
            this.idPlaylist = idPlaylist;
            this.nombre = nombre;
            this.totalCanciones = totalCanciones;
        }

        public int getIdPlaylist() {
            return idPlaylist;
        }

        public String getNombre() {
            return nombre;
        }

        public long getTotalCanciones() {
            return totalCanciones;
        }
    }
}
