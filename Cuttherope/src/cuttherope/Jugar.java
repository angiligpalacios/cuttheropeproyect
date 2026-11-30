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
import cuttherope.datos.Partida;
import cuttherope.datos.Perfil;
import cuttherope.excepciones.ArchivoDanado;
import java.awt.*;
import javax.swing.*;

public class Jugar extends JFrame {

    private String user;
    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);

    public Jugar(String user) {
        this.user = user;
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

        JLabel titulo = new JLabel("JUGAR", SwingConstants.CENTER);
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
        cara.setBounds(197, 82, 90, 96);
        caja.add(cara);

        String nombre = user;
        if (perfil != null && perfil.nombre != null && !perfil.nombre.isEmpty()) {
            nombre = perfil.nombre;
        }
        JLabel lbl = new JLabel(nombre, SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        lbl.setForeground(Color.WHITE);
        lbl.setBounds(0, 182, 480, 28);
        caja.add(lbl);

        JButton nueva = new JButton("Nueva Partida.");
        nueva.setBounds(115, 236, 250, 50);
        estilo(nueva);
        nueva.addActionListener(e -> nueva());
        caja.add(nueva);

        JButton continuar = new JButton("Continuar Partida");
        continuar.setBounds(115, 308, 250, 50);
        estilo(continuar);
        continuar.addActionListener(e -> continuar());
        caja.add(continuar);

        JButton eliminar = new JButton("Eliminar Partida.");
        eliminar.setBounds(115, 380, 250, 50);
        estilo(eliminar);
        eliminar.addActionListener(e -> eliminar());
        caja.add(eliminar);

        setVisible(true);
    }

    private void nueva() {
        try {
            if (Datos.hayPartida(user)) {
                int r = JOptionPane.showConfirmDialog(this, "Ya hay una partida. ¿Deseas reemplazarla?", "Nueva partida", JOptionPane.YES_NO_OPTION);
                if (r != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            Datos.nueva(user);
            JOptionPane.showMessageDialog(this, "Partida nueva. Nivel 1");
        } catch (ArchivoDanado ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar la partida");
        }
    }

    private void continuar() {
        Partida p = Datos.leerJuego(user);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No hay una partida guardada");
            return;
        }
        JOptionPane.showMessageDialog(this, "Continuando nivel " + p.nivel);
    }

    private void eliminar() {
        if (!Datos.hayPartida(user)) {
            JOptionPane.showMessageDialog(this, "No hay una partida guardada");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "¿Eliminar la partida guardada?", "Eliminar", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        Datos.borrarJuego(user);
        JOptionPane.showMessageDialog(this, "Partida eliminada");
    }

    private void volver() {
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