package lab7_rmusica_22541052;

import com.mpatric.mp3agic.ID3v1;
import com.mpatric.mp3agic.ID3v2;
import com.mpatric.mp3agic.Mp3File;
import javazoom.jl.player.Player;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

public class VentanaPrincipal extends JFrame {

    private GestorArchivos gestor;

    private DefaultTableModel modeloTabla;
    private JTable tabla;

    private JLabel lblImagen = new JLabel();
    private JLabel lblNombre = new JLabel("Sin cancion");
    private JLabel lblArtista = new JLabel("");
    private JLabel lblAlbum = new JLabel("");
    private JLabel lblDuracion = new JLabel("");
    private JLabel lblGenero = new JLabel("");

    private Player player;
    private Thread hiloReproduccion;
    private boolean pausado = false;
    private FileInputStream streamPausa;
    private long bytesReproducidos = 0;
    private int indiceActual = -1;

    public VentanaPrincipal() {
        try {
            gestor = new GestorArchivos();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al iniciar: " + e.getMessage());
            System.exit(1);
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        construirUI();
        recargarTabla();

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { detener(); }
        });
    }

    private void construirUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        root.setBackground(new Color(30, 30, 30));

        JPanel panelIzq = new JPanel(new BorderLayout(0, 8));
        panelIzq.setBackground(new Color(30, 30, 30));
        panelIzq.setPreferredSize(new Dimension(520, 0));

        JLabel tituloLista = new JLabel("Lista de Reproduccion");
        tituloLista.setForeground(Color.WHITE);
        tituloLista.setFont(new Font("Segoe UI", Font.BOLD, 13));

        String[] columnas = {"Nombre", "Artista", "Album", "Genero", "Duracion"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setBackground(new Color(45, 45, 45));
        tabla.setForeground(Color.WHITE);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setRowHeight(28);
        tabla.setSelectionBackground(new Color(29, 185, 84));
        tabla.setSelectionForeground(Color.BLACK);
        tabla.setGridColor(new Color(60, 60, 60));
        tabla.setShowVerticalLines(true);
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabla.getColumnModel().getColumn(0).setPreferredWidth(140);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(60);

        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(JLabel.CENTER);
        centrado.setBackground(new Color(45, 45, 45));
        centrado.setForeground(Color.WHITE);
        for (int i = 2; i <= 4; i++) tabla.getColumnModel().getColumn(i).setCellRenderer(centrado);

        JTableHeader header = tabla.getTableHeader();
        header.setBackground(new Color(20, 20, 20));
        header.setForeground(new Color(29, 185, 84));
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setReorderingAllowed(false);

        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) play();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)));
        scroll.getViewport().setBackground(new Color(45, 45, 45));

        JButton btnAgregar  = boton("+ Agregar",  new Color(29, 185, 84), Color.BLACK);
        JButton btnEliminar = boton("— Eliminar", new Color(200, 50, 50),  Color.WHITE);
        btnAgregar.addActionListener(e  -> agregarCancion());
        btnEliminar.addActionListener(e -> eliminarCancion());

        JPanel panelBotonesLista = new JPanel(new GridLayout(1, 2, 6, 0));
        panelBotonesLista.setBackground(new Color(30, 30, 30));
        panelBotonesLista.add(btnAgregar);
        panelBotonesLista.add(btnEliminar);

        panelIzq.add(tituloLista,       BorderLayout.NORTH);
        panelIzq.add(scroll,            BorderLayout.CENTER);
        panelIzq.add(panelBotonesLista, BorderLayout.SOUTH);

        JPanel panelDer = new JPanel(new BorderLayout(0, 12));
        panelDer.setBackground(new Color(30, 30, 30));
        panelDer.setPreferredSize(new Dimension(320, 0));

        lblImagen.setPreferredSize(new Dimension(200, 200));
        lblImagen.setHorizontalAlignment(JLabel.CENTER);
        lblImagen.setBackground(new Color(50, 50, 50));
        lblImagen.setOpaque(true);
        lblImagen.setText("♪");
        lblImagen.setFont(new Font("Segoe UI", Font.PLAIN, 60));
        lblImagen.setForeground(new Color(100, 100, 100));

        JPanel panelImagen = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelImagen.setBackground(new Color(30, 30, 30));
        panelImagen.add(lblImagen);

        lblNombre.setForeground(Color.WHITE);
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblNombre.setHorizontalAlignment(JLabel.CENTER);

        lblArtista.setForeground(new Color(180, 180, 180));
        lblArtista.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblArtista.setHorizontalAlignment(JLabel.CENTER);

        lblAlbum.setForeground(new Color(150, 150, 200));
        lblAlbum.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblAlbum.setHorizontalAlignment(JLabel.CENTER);

        lblDuracion.setForeground(new Color(150, 150, 150));
        lblDuracion.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDuracion.setHorizontalAlignment(JLabel.CENTER);

        lblGenero.setForeground(new Color(29, 185, 84));
        lblGenero.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblGenero.setHorizontalAlignment(JLabel.CENTER);

        JPanel panelInfo = new JPanel(new GridLayout(5, 1, 0, 2));
        panelInfo.setBackground(new Color(30, 30, 30));
        panelInfo.add(lblNombre);
        panelInfo.add(lblArtista);
        panelInfo.add(lblAlbum);
        panelInfo.add(lblDuracion);
        panelInfo.add(lblGenero);

        JButton btnPlay  = boton("Play",  new Color(29, 185, 84), Color.BLACK);
        JButton btnPause = boton("Pausa", new Color(230, 180, 0),  Color.BLACK);
        JButton btnStop  = boton("Stop",  new Color(200, 50, 50),  Color.WHITE);
        btnPlay.addActionListener(e  -> play());
        btnPause.addActionListener(e -> pausa());
        btnStop.addActionListener(e  -> detener());

        JPanel panelControles = new JPanel(new GridLayout(1, 3, 8, 0));
        panelControles.setBackground(new Color(30, 30, 30));
        panelControles.add(btnPlay);
        panelControles.add(btnPause);
        panelControles.add(btnStop);

        panelDer.add(panelImagen,BorderLayout.NORTH);
        panelDer.add(panelInfo,BorderLayout.CENTER);
        panelDer.add(panelControles,BorderLayout.SOUTH);

        root.add(panelIzq, BorderLayout.WEST);
        root.add(panelDer, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JButton boton(String texto, Color fondo, Color letra) {
        JButton b = new JButton(texto);
        b.setBackground(fondo);
        b.setForeground(letra);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void agregarCancion() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("MP3", "mp3"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File archivo = fc.getSelectedFile();

        String nombreDef   = archivo.getName().replaceAll("\\.mp3$", "");
        String artistaDef  = "";
        String albumDef    = "";
        String duracionDef = "0:00";
        String[] rutaImagenRef = {""};

        try {
            Mp3File mp3 = new Mp3File(archivo.getAbsolutePath());
            long seg = mp3.getLengthInSeconds();
            duracionDef = String.format("%d:%02d", seg / 60, seg % 60);

            if (mp3.hasId3v2Tag()) {
                ID3v2 tag = mp3.getId3v2Tag();
                if (tag.getTitle()  != null && !tag.getTitle().isEmpty())  nombreDef  = tag.getTitle();
                if (tag.getArtist() != null && !tag.getArtist().isEmpty()) artistaDef = tag.getArtist();
                if (tag.getAlbum()  != null && !tag.getAlbum().isEmpty())  albumDef   = tag.getAlbum();
                byte[] imgBytes = tag.getAlbumImage();
                if (imgBytes != null) {
                    File imgTemp = new File("cover_temp.png");
                    java.nio.file.Files.write(imgTemp.toPath(), imgBytes);
                    rutaImagenRef[0] = imgTemp.getAbsolutePath();
                }
            } else if (mp3.hasId3v1Tag()) {
                ID3v1 tag = mp3.getId3v1Tag();
                if (tag.getTitle()  != null && !tag.getTitle().isEmpty())  nombreDef  = tag.getTitle();
                if (tag.getArtist() != null && !tag.getArtist().isEmpty()) artistaDef = tag.getArtist();
                if (tag.getAlbum()  != null && !tag.getAlbum().isEmpty())  albumDef   = tag.getAlbum();
            }
        } catch (Exception ex) { }

        JDialog dialogo = new JDialog(this, "Agregar Cancion", true);
        dialogo.setSize(420, 460);
        dialogo.setLocationRelativeTo(this);
        dialogo.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(40, 40, 40));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        dialogo.setContentPane(panel);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;


        JTextField txtNombre  = campoTexto(nombreDef);
        JTextField txtArtista = campoTexto(artistaDef);
        JTextField txtAlbum   = campoTexto(albumDef);

        JLabel lblDurFija = new JLabel(duracionDef);
        lblDurFija.setForeground(new Color(150, 150, 150));
        lblDurFija.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDurFija.setBackground(new Color(38, 38, 38));
        lblDurFija.setOpaque(true);
        lblDurFija.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 80)),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));

        String[] generos = {"Pop", "Rock", "Jazz", "Clasica", "Hip-Hop", "Electronica", "Reggaeton", "Blues", "Country", "Otro"};
        JComboBox<String> cmbGenero = new JComboBox<>(generos);
        cmbGenero.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbGenero.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setBackground(isSelected ? new Color(29, 185, 84) : Color.WHITE);
                lbl.setForeground(Color.BLACK);
                return lbl;
            }
        });

        JLabel lblPreview = new JLabel();
        lblPreview.setPreferredSize(new Dimension(80, 80));
        lblPreview.setMinimumSize(new Dimension(80, 80));
        lblPreview.setBackground(new Color(60, 60, 60));
        lblPreview.setOpaque(true);
        lblPreview.setHorizontalAlignment(JLabel.CENTER);
        lblPreview.setForeground(new Color(100, 100, 100));
        lblPreview.setFont(new Font("Segoe UI", Font.PLAIN, 28));

        if (!rutaImagenRef[0].isEmpty()) {
            try {
                BufferedImage img = ImageIO.read(new File(rutaImagenRef[0]));
                if (img != null) {
                    lblPreview.setIcon(new ImageIcon(img.getScaledInstance(80, 80, Image.SCALE_SMOOTH)));
                    lblPreview.setText("");
                }
            } catch (IOException ex) { }
        }

        JButton btnImagen = boton("Seleccionar imagen", new Color(70, 70, 70), Color.WHITE);
        btnImagen.addActionListener(e -> {
            JFileChooser fcImg = new JFileChooser();
            fcImg.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imágenes", "png","jpg","jpeg","gif"));
            if (fcImg.showOpenDialog(dialogo) == JFileChooser.APPROVE_OPTION) {
                rutaImagenRef[0] = fcImg.getSelectedFile().getAbsolutePath();
                try {
                    BufferedImage img = ImageIO.read(new File(rutaImagenRef[0]));
                    if (img != null) {
                        lblPreview.setIcon(new ImageIcon(img.getScaledInstance(80, 80, Image.SCALE_SMOOTH)));
                        lblPreview.setText("");
                    }
                } catch (IOException ex) { }
            }
        });

        int row = 0;
        agregarFila(panel, gc, row++, "Nombre:",   txtNombre);
        agregarFila(panel, gc, row++, "Artista:",  txtArtista);
        agregarFila(panel, gc, row++, "Album:",    txtAlbum);
        agregarFila(panel, gc, row++, "Duracion:", lblDurFija);
        agregarFila(panel, gc, row++, "Genero:",   cmbGenero);

        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        JLabel lbl = etiqueta("Imagen:");
        panel.add(lbl, gc);

        JPanel panelImg = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelImg.setBackground(new Color(40, 40, 40));
        panelImg.add(lblPreview);
        panelImg.add(btnImagen);
        gc.gridx = 1; gc.weightx = 1;
        panel.add(panelImg, gc);
        row++;

        JButton btnGuardar  = boton("Guardar",   new Color(29, 185, 84), Color.BLACK);
        JButton btnCancelar = boton("Cancelar",  new Color(200, 50, 50),  Color.WHITE);

        final String rutaArchivo = archivo.getAbsolutePath();
        btnGuardar.addActionListener(e -> {
            String nombre  = txtNombre.getText().trim();
            String artista = txtArtista.getText().trim();
            String album   = txtAlbum.getText().trim();
            String dur     = lblDurFija.getText().trim();
            String genero  = (String) cmbGenero.getSelectedItem();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(dialogo, "El nombre no puede estar vacio.");
                return;
            }
            try {
                gestor.agregar(new Cancion(nombre, artista, album, dur, rutaArchivo, rutaImagenRef[0], genero));
                recargarTabla();
                dialogo.dispose();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(dialogo, "Error al guardar: " + ex.getMessage());
            }
        });
        btnCancelar.addActionListener(e -> dialogo.dispose());

        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        gc.insets = new Insets(14, 6, 6, 6);
        JPanel panelBtns = new JPanel(new GridLayout(1, 2, 10, 0));
        panelBtns.setBackground(new Color(40, 40, 40));
        panelBtns.add(btnGuardar);
        panelBtns.add(btnCancelar);
        panel.add(panelBtns, gc);

        dialogo.setVisible(true);
    }

    private void agregarFila(JPanel panel, GridBagConstraints gc, int row, String labelTxt, JComponent comp) {
        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        gc.insets = new Insets(6, 6, 6, 6);
        panel.add(etiqueta(labelTxt), gc);
        gc.gridx = 1; gc.weightx = 1;
        panel.add(comp, gc);
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(new Color(180, 180, 180));
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return l;
    }

    private JTextField campoTexto(String valor) {
        JTextField tf = new JTextField(valor);
        tf.setBackground(new Color(55, 55, 55));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 80)),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        return tf;
    }

    private void eliminarCancion() {
        int idx = tabla.getSelectedRow();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una canción primero.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar esta cancion?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (idx == indiceActual) {
            detener();
            limpiarInfo();
        } else if (idx < indiceActual) {
            indiceActual--;
        }

        try {
            gestor.eliminar(idx);
            recargarTabla();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage());
        }
    }

    private void play() {
        int idx = tabla.getSelectedRow();
        if (idx < 0) {
            if (indiceActual >= 0) idx = indiceActual;
            else { JOptionPane.showMessageDialog(this, "Selecciona una cancion."); return; }
        }

        if (pausado && idx == indiceActual) {
            pausado = false;
            continuarDesdeBytes();
            return;
        }

        detener();
        indiceActual = idx;

        try {
            Cancion c = gestor.leerPorIndice(idx);
            if (c == null) return;
            mostrarInfo(c);
            reproducirCancion(c);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void reproducirCancion(Cancion c) {
        hiloReproduccion = new Thread(() -> {
            try {
                streamPausa = new FileInputStream(c.getRutaArchivo());
                streamPausa.skip(bytesReproducidos);
                player = new Player(streamPausa);
                player.play();
                if (!pausado) {
                    bytesReproducidos = 0;
                    indiceActual = -1;
                    SwingUtilities.invokeLater(this::limpiarInfo);
                }
            } catch (Exception ex) { }
        });
        hiloReproduccion.setDaemon(true);
        hiloReproduccion.start();
    }

    private void pausa() {
        if (player == null || pausado) return;
        try {
            pausado = true;
            bytesReproducidos = streamPausa.available();
            player.close();
        } catch (Exception ex) { }
    }

    private void continuarDesdeBytes() {
        try {
            Cancion c = gestor.leerPorIndice(indiceActual);
            if (c == null) return;
            long totalBytes = new File(c.getRutaArchivo()).length();
            bytesReproducidos = totalBytes - bytesReproducidos;
            reproducirCancion(c);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void detener() {
        pausado = false;
        bytesReproducidos = 0;
        if (player != null) { player.close(); player = null; }
        if (hiloReproduccion != null) { hiloReproduccion.interrupt(); hiloReproduccion = null; }
    }

    private void mostrarInfo(Cancion c) {
        lblNombre.setText(c.getNombre());
        lblArtista.setText(c.getArtista());
        lblAlbum.setText(c.getAlbum());
        lblDuracion.setText(c.getDuracion());
        lblGenero.setText(c.getGenero());
        lblImagen.setIcon(null);

        if (!c.getRutaImagen().isEmpty()) {
            try {
                BufferedImage img = ImageIO.read(new File(c.getRutaImagen()));
                if (img != null) {
                    lblImagen.setIcon(new ImageIcon(img.getScaledInstance(200, 200, Image.SCALE_SMOOTH)));
                    lblImagen.setText("");
                }
            } catch (IOException ex) { }
        }
    }

    private void limpiarInfo() {
        lblNombre.setText("Sin cancion");
        lblArtista.setText("");
        lblAlbum.setText("");
        lblDuracion.setText("");
        lblGenero.setText("");
        lblImagen.setIcon(null);
    }

    private void recargarTabla() {
        modeloTabla.setRowCount(0);
        try {
            List<Cancion> canciones = gestor.leerTodas();
            for (Cancion c : canciones) {
                modeloTabla.addRow(new Object[]{
                    c.getNombre(),
                    c.getArtista(),
                    c.getAlbum(),
                    c.getGenero(),
                    c.getDuracion()
                });
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar lista: " + ex.getMessage());
        }
    }
}