package lab7_rmusica_22541052;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

public class GestorArchivos {

    private static final String ARCHIVO = "lista.dat";

    public GestorArchivos() throws IOException {
        File f = new File(ARCHIVO);
        if (!f.exists()) f.createNewFile();
    }

    private void escribirCampo(RandomAccessFile raf, String texto, int longitud) throws IOException {
        char[] buffer = new char[longitud];
        if (texto != null) {
            char[] src = texto.toCharArray();
            System.arraycopy(src, 0, buffer, 0, Math.min(src.length, longitud));
        }
        for (char c : buffer) raf.writeChar(c);
    }

    private String leerCampo(RandomAccessFile raf, int longitud) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < longitud; i++) {
            char c = raf.readChar();
            if (c != '\0') sb.append(c);
        }
        return sb.toString().trim();
    }

    private void escribirRegistro(RandomAccessFile raf, Cancion c) throws IOException {
        escribirCampo(raf, c.getNombre(),      Cancion.LEN_NOMBRE);
        escribirCampo(raf, c.getArtista(),     Cancion.LEN_ARTISTA);
        escribirCampo(raf, c.getAlbum(),       Cancion.LEN_ALBUM);
        escribirCampo(raf, c.getDuracion(),    Cancion.LEN_DURACION);
        escribirCampo(raf, c.getRutaArchivo(), Cancion.LEN_RUTA);
        escribirCampo(raf, c.getRutaImagen(),  Cancion.LEN_IMAGEN);
        escribirCampo(raf, c.getGenero(),      Cancion.LEN_GENERO);
    }

    private Cancion leerRegistro(RandomAccessFile raf) throws IOException {
        String nombre = leerCampo(raf, Cancion.LEN_NOMBRE);
        String artista = leerCampo(raf, Cancion.LEN_ARTISTA);
        String album = leerCampo(raf, Cancion.LEN_ALBUM);
        String dur = leerCampo(raf, Cancion.LEN_DURACION);
        String ruta = leerCampo(raf, Cancion.LEN_RUTA);
        String imagen = leerCampo(raf, Cancion.LEN_IMAGEN);
        String genero = leerCampo(raf, Cancion.LEN_GENERO);
        return new Cancion(nombre, artista, album, dur, ruta, imagen, genero);
    }

    public void agregar(Cancion cancion) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(ARCHIVO, "rw")) {
            raf.seek(raf.length());
            escribirRegistro(raf, cancion);
        }
    }

    public List<Cancion> leerTodas() throws IOException {
        List<Cancion> lista = new ArrayList<>();
        File f = new File(ARCHIVO);
        if (!f.exists() || f.length() == 0) return lista;
        try (RandomAccessFile raf = new RandomAccessFile(ARCHIVO, "r")) {
            while (raf.getFilePointer() + Cancion.BYTES_REGISTRO <= raf.length()) {
                lista.add(leerRegistro(raf));
            }
        }
        return lista;
    }

    public Cancion leerPorIndice(int indice) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(ARCHIVO, "r")) {
            long pos = (long) indice * Cancion.BYTES_REGISTRO;
            if (pos + Cancion.BYTES_REGISTRO > raf.length()) return null;
            raf.seek(pos);
            return leerRegistro(raf);
        }
    }

    public void eliminar(int indice) throws IOException {
        List<Cancion> todas = leerTodas();
        if (indice < 0 || indice >= todas.size()) return;
        todas.remove(indice);
        try (RandomAccessFile raf = new RandomAccessFile(ARCHIVO, "rw")) {
            raf.setLength(0);
            for (Cancion c : todas) escribirRegistro(raf, c);
        }
    }

    public int contar() throws IOException {
        File f = new File(ARCHIVO);
        if (!f.exists()) return 0;
        return (int) (f.length() / Cancion.BYTES_REGISTRO);
    }
}