/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import cuttherope.datos.Datos;
import java.awt.*;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class Pausa extends JDialog {

    public static final int REANUDAR = 0;
    public static final int REINICIAR = 1;
    public static final int SALIR = 2;
    public static int musica = 80;
    public static int efecto = 80;
    public static boolean silencio = false;

    private int eleccion = REANUDAR;
    private String user;
    private int[] av;
    private String nombre;
    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);
    private final Color oscuro = new Color(58, 38, 24);

    private JButton reanudar;
    private JButton reiniciar;
    private JButton audio;
    private JButton guardar;
    private JButton salir;
    private JButton volver;
    private JLabel aviso;
    private JLabel tMusica;
    private JLabel tEfecto;
    private JSlider volMusica;
    private JSlider volEfecto;
    private JCheckBox callado;

    public Pausa(JFrame padre, String user, String nombre, int[] av) {
        super(padre, true);
        this.user = user;
        this.nombre = nombre;
        this.av = av;
        setUndecorated(true);
        setSize(padre.getWidth(), padre.getHeight());
        setLocation(padre.getLocation());
        setResizable(false);

        JPanel fondo = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon img = new ImageIcon(getClass().getResource("/cuttherope/imagenes/Imagendefondo.jpg"));
                if (img.getImage() != null) {
                    g.drawImage(img.getImage(), 0, 0, getWidth(), getHeight(), this);
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(oscuro);
                g2.fillRect(205, 100, 490, 520);
                g2.setColor(cafe);
                g2.fillRect(175, 28, 550, 58);
                g2.setColor(oro);
                g2.setFont(new Font("Serif", Font.BOLD, 34));
                String t = Idioma.menuPausa();
                int tx = 175 + (550 - g2.getFontMetrics().stringWidth(t)) / 2;
                g2.drawString(t, tx, 68);
                AvatarDibujo.pintar(g2, 545, 125, 120, av[0], av[1], av[2], av[3]);
                g2.dispose();
            }
        };
        setContentPane(fondo);

        reanudar = boton(Idioma.reanudar());
        reanudar.setBounds(245, 125, 240, 50);
        reanudar.addActionListener(e -> cerrar(REANUDAR));
        fondo.add(reanudar);

        reiniciar = boton(Idioma.reiniciarNivel());
        reiniciar.setBounds(245, 198, 240, 50);
        reiniciar.addActionListener(e -> cerrar(REINICIAR));
        fondo.add(reiniciar);

        audio = boton(Idioma.ajustarAudio());
        audio.setBounds(245, 271, 240, 50);
        audio.addActionListener(e -> verAudio(true));
        fondo.add(audio);

        guardar = boton(Idioma.guardarBtn());
        guardar.setBounds(245, 344, 240, 50);
        guardar.addActionListener(e -> guardar());
        fondo.add(guardar);

        aviso = new JLabel("", SwingConstants.CENTER);
        aviso.setBounds(245, 404, 240, 28);
        aviso.setForeground(oro);
        aviso.setFont(new Font("Arial", Font.BOLD, 16));
        fondo.add(aviso);

        salir = boton(Idioma.salirPunto());
        salir.setBounds(245, 470, 240, 50);
        salir.addActionListener(e -> cerrar(SALIR));
        fondo.add(salir);

        JLabel nom = new JLabel(nombre, SwingConstants.CENTER);
        nom.setBounds(500, 255, 180, 30);
        nom.setForeground(Color.WHITE);
        nom.setFont(new Font("Arial", Font.BOLD, 16));
        fondo.add(nom);

        tMusica = new JLabel(Idioma.musica());
        tMusica.setBounds(245, 140, 240, 24);
        tMusica.setForeground(oro);
        tMusica.setFont(new Font("Arial", Font.BOLD, 16));
        tMusica.setVisible(false);
        fondo.add(tMusica);

        volMusica = new JSlider(0, 100, musica);
        volMusica.setBounds(245, 168, 240, 40);
        volMusica.setOpaque(false);
        volMusica.setVisible(false);
        volMusica.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                musica = volMusica.getValue();
            }
        });
        fondo.add(volMusica);

        tEfecto = new JLabel(Idioma.efectos());
        tEfecto.setBounds(245, 220, 240, 24);
        tEfecto.setForeground(oro);
        tEfecto.setFont(new Font("Arial", Font.BOLD, 16));
        tEfecto.setVisible(false);
        fondo.add(tEfecto);

        volEfecto = new JSlider(0, 100, efecto);
        volEfecto.setBounds(245, 248, 240, 40);
        volEfecto.setOpaque(false);
        volEfecto.setVisible(false);
        volEfecto.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                efecto = volEfecto.getValue();
            }
        });
        fondo.add(volEfecto);

        callado = new JCheckBox(Idioma.silencio());
        callado.setBounds(245, 310, 240, 30);
        callado.setOpaque(false);
        callado.setForeground(oro);
        callado.setFont(new Font("Arial", Font.BOLD, 16));
        callado.setSelected(silencio);
        callado.setVisible(false);
        callado.addActionListener(e -> silencio = callado.isSelected());
        fondo.add(callado);

        volver = boton(Idioma.volver());
        volver.setBounds(245, 380, 240, 50);
        volver.setVisible(false);
        volver.addActionListener(e -> verAudio(false));
        fondo.add(volver);
    }

    public int eleccion() {
        return eleccion;
    }

    private void verAudio(boolean on) {
        reanudar.setVisible(!on);
        reiniciar.setVisible(!on);
        audio.setVisible(!on);
        guardar.setVisible(!on);
        salir.setVisible(!on);
        aviso.setText("");
        tMusica.setVisible(on);
        tEfecto.setVisible(on);
        volMusica.setVisible(on);
        volEfecto.setVisible(on);
        callado.setVisible(on);
        volver.setVisible(on);
    }

    private void guardar() {
        Datos.sesion(user);
        aviso.setText(Idioma.partidaGuardada());
    }

    private void cerrar(int op) {
        eleccion = op;
        dispose();
    }

    private JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Arial", Font.BOLD, 18));
        b.setForeground(oro);
        b.setBackground(cafe);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        return b;
    }
}