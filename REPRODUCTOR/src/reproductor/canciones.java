package reproductor;


public class canciones {
    private String titulo;
    private String rutacancion;

    public canciones(String titulo, String ruta) {
        this.titulo = titulo;
        this.rutacancion = ruta;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getRuta() {
        return rutacancion;
    }
}
