package lab7_rmusica_22541052;

public class Cancion {

    public static int LEN_NOMBRE = 100;
    public static int LEN_ARTISTA = 80;
    public static int LEN_ALBUM = 100;
    public static int LEN_DURACION = 10;
    public static int LEN_RUTA = 300;
    public static int LEN_IMAGEN = 300;
    public static int LEN_GENERO = 50;

    public static int BYTES_REGISTRO =
            (LEN_NOMBRE + LEN_ARTISTA + LEN_ALBUM + LEN_DURACION +
             LEN_RUTA + LEN_IMAGEN + LEN_GENERO) * 2;

    private String nombre;
    private String artista;
    private String album;
    private String duracion;
    private String rutaArchivo;
    private String rutaImagen;
    private String genero;

    public Cancion(String nombre, String artista, String album, String duracion,
            String rutaArchivo, String rutaImagen, String genero){
        this.nombre = nombre;
        this.artista = artista;
        this.album = album;
        this.duracion = duracion;
        this.rutaArchivo = rutaArchivo;
        this.rutaImagen = rutaImagen;
        this.genero = genero;
    }

    public String getNombre(){ 
        return nombre;
    }
    
    public String getArtista(){ 
        return artista; 
    }
    
    public String getAlbum(){ 
        return album; 
    }
    
    public String getDuracion(){
        return duracion; 
    }
    public String getRutaArchivo(){
        return rutaArchivo; 
    }
    public String getRutaImagen(){
        return rutaImagen; 
    }
    
    public String getGenero(){ 
        return genero; 
    }
    
    public void setGenero(String v){ 
        genero = v; 
    }
    
    @Override
    public String toString() {
        return nombre + " — " + artista;
    }
}