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
import cuttherope.datos.Mapa;
import cuttherope.datos.Perfil;
import cuttherope.excepciones.ArchivoDanado;
import java.awt.*;
import javax.swing.*;

public class Jugar extends Pantalla {

    private String user;
    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);

    public Jugar(String user) {
        this.user = user;
        Idioma.entrar(user);
        Sonido.fondoUsuario(user);
        setTitle("Cut the Rope");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel fondo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon img = new ImageIcon(getClass().getResource("/cuttherope/imagenes/Imagendefondo.jpg"));
                if (img.getImage() != null) {
                    g.drawImage(img.getImage(), 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        fondo.setLayout(null);
        setContentPane(fondo);

        JPanel caja = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, 140));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        caja.setOpaque(false);
        caja.setBounds(210, 8, 480, 555);
        fondo.add(caja);

        JLabel titulo = new JLabel(Idioma.t("JUGAR", "PLAY"), SwingConstants.CENTER);
        titulo.setOpaque(true);
        titulo.setBackground(cafe);
        titulo.setForeground(oro);
        titulo.setFont(new Font("Arial", Font.BOLD, 32));
        titulo.setBounds(0, 0, 480, 70);
        caja.add(titulo);

        JButton atras = new JButton("←");
        atras.setBounds(16, 16, 44, 38);
        atras.setFont(new Font("Arial", Font.BOLD, 22));
        atras.setForeground(Color.BLACK);
        atras.setBackground(cafe);
        atras.setFocusPainted(false);
        atras.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        atras.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        atras.addActionListener(e -> volver());
        caja.add(atras);

        Perfil perfil = Datos.leer(user);
        int[] av = AvatarDibujo.partes(perfil == null || perfil.avatar == null ? "0|0|0|1" : perfil.avatar);
        JPanel cara = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                AvatarDibujo.pintar(g, 2, 0, 86, av[0], av[1], av[2], av[3]);
            }
        };
        cara.setOpaque(false);
        cara.setBounds(197, 78, 90, 90);
        caja.add(cara);

        String nombre = user;
        if (perfil != null && perfil.nombre != null && !perfil.nombre.isEmpty()) {
            nombre = perfil.nombre;
        }
        JLabel lbl = new JLabel(nombre, SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        lbl.setForeground(Color.WHITE);
        lbl.setBounds(0, 168, 480, 26);
        caja.add(lbl);

        ranura(caja, 1, 210);
        ranura(caja, 2, 318);
        ranura(caja, 3, 426);

        setVisible(true);
    }

    public String nombrePantalla() {
        return "jugar";
    }

    private void ranura(JPanel caja, int n, int y) {
        boolean hay = Datos.ocupada(user, n);
        Mapa m = Datos.mapaDe(user, n);

        JLabel titulo = new JLabel(Idioma.t("Partida ", "Game ") + n);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(oro);
        titulo.setBounds(36, y, 200, 26);
        caja.add(titulo);

        JLabel info = new JLabel(detalle(m, hay));
        info.setFont(new Font("Arial", Font.BOLD, 14));
        info.setForeground(Color.WHITE);
        info.setBounds(36, y + 28, 210, 22);
        caja.add(info);

        JButton jugar = new JButton(hay ? Idioma.t("Jugar", "Play") : Idioma.t("Nueva", "New"));
        jugar.setBounds(260, y, 180, 36);
        estilo(jugar);
        jugar.setFont(new Font("Arial", Font.BOLD, 16));
        jugar.addActionListener(e -> abrir(n, hay));
        caja.add(jugar);

        if (hay) {
            JButton borrar = new JButton(Idioma.t("Borrar", "Delete"));
            borrar.setBounds(260, y + 42, 180, 32);
            estilo(borrar);
            borrar.setFont(new Font("Arial", Font.BOLD, 14));
            borrar.addActionListener(e -> borrar(caja, n));
            caja.add(borrar);
        }
    }

    private String detalle(Mapa m, boolean hay) {
        if (!hay || m == null || m.puntos == null || m.estrellas == null) {
            return Idioma.t("Vacía", "Empty");
        }
        int est = Calculo.suma(m.estrellas, 0);
        int nivel = Calculo.ultimo(m.puntos, m.puntos.length - 1);
        if (nivel == 0) {
            nivel = Calculo.ultimo(m.estrellas, m.estrellas.length - 1);
        }
        if (nivel == 0) {
            return Idioma.t("Nueva, sin niveles", "New, no levels yet");
        }
        return Idioma.t("Nivel ", "Level ") + nivel + "   " + est + " " + Idioma.t("estrellas", "stars");
    }

    private void abrir(int n, boolean hay) {
        try {
            Datos.usar(n);
            if (!hay) {
                Datos.nueva(user);
            }
            Navegacion.ir(this, new Niveles(user));
        } catch (ArchivoDanado ex) {
            JOptionPane.showMessageDialog(this, Idioma.t("No se pudo guardar la partida", "Could not save the game"));
        }
    }

    private void borrar(JPanel caja, int n) {
        int r = JOptionPane.showConfirmDialog(this,
                Idioma.t("¿Borrar la partida ", "Delete game ") + n + "?",
                Idioma.t("Borrar", "Delete"),
                JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        Datos.usar(n);
        Datos.borrarJuego(user);
        dispose();
        new Jugar(user);
    }

    private void volver() {
        if (Navegacion.hayAtras()) {
            Navegacion.regresar(this, user);
            return;
        }
        new Menu(user);
        dispose();
    }

    private void estilo(JButton b) {
        b.setFont(new Font("Arial", Font.BOLD, 18));
        b.setForeground(oro);
        b.setBackground(cafe);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
    }
}