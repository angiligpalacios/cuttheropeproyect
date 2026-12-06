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
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class Niveles extends JFrame {

    private String user;
    private int[] puntos = new int[5];
    private int[] estrellas = new int[5];
    private boolean[] completados = new boolean[5];
    private int sobre = -1;

    private final int[][] pos = {
        {150, 390}, {310, 210}, {470, 390}, {630, 210}, {790, 390}
    };
    private final int[] maxEstrellas = {1, 2, 3, 3, 3};
    private final int radio = 48;
    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);
    private final Color verde = new Color(78, 175, 55);
    private final Color lima = new Color(168, 214, 62);
    private final Color gris = new Color(138, 138, 138);

    public Niveles(String user) {
        this.user = user;
        Idioma.entrar(user);
        Sonido.fondoUsuario(user);
        Mapa mapa = Datos.leerMapa(user);
        puntos = mapa.puntos;
        estrellas = mapa.estrellas;
        calcularCompletados();

        setTitle("Cut the Rope");
        setSize(960, 640);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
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
                g2.setColor(new Color(30, 18, 8, 80));
                g2.fillRect(70, 78, 820, 500);
                dibujar(g2);
                g2.dispose();
            }
        };
        setContentPane(fondo);

        JLabel titulo = new JLabel(Idioma.t("NIVELES", "LEVELS"), SwingConstants.CENTER);
        titulo.setOpaque(true);
        titulo.setBackground(cafe);
        titulo.setForeground(oro);
        titulo.setFont(new Font("Arial", Font.BOLD, 32));
        titulo.setBounds(180, 16, 600, 58);
        fondo.add(titulo);

        JButton atras = new JButton("←");
        atras.setBounds(196, 26, 44, 38);
        atras.setFont(new Font("Arial", Font.BOLD, 22));
        atras.setForeground(Color.BLACK);
        atras.setBackground(cafe);
        atras.setFocusPainted(false);
        atras.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        atras.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        atras.addActionListener(e -> volver());
        fondo.add(atras);

        fondo.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int n = nodo(e.getX(), e.getY());
                if (n != sobre) {
                    sobre = n;
                    fondo.setCursor(n >= 0 && estado(n) < 2 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                    fondo.repaint();
                }
            }
        });
        fondo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int n = nodo(e.getX(), e.getY());
                if (n >= 0) {
                    entrar(n);
                }
            }
        });

        setVisible(true);
    }

    private void calcularCompletados() {
        for (int i = 0; i < 5; i++) {
            completados[i] = puntos[i] > 0 || estrellas[i] > 0;
        }
        for (int i = 3; i >= 0; i--) {
            if (completados[i + 1]) {
                completados[i] = true;
            }
        }
    }

    private void dibujar(Graphics2D g2) {
        for (int i = 0; i < 4; i++) {
            boolean abierto = estado(i + 1) < 2;
            g2.setStroke(new BasicStroke(18f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(abierto ? new Color(92, 58, 32) : new Color(55, 40, 28));
            g2.drawLine(pos[i][0], pos[i][1], pos[i + 1][0], pos[i + 1][1]);
            g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(abierto ? new Color(236, 214, 160) : new Color(96, 74, 52));
            g2.drawLine(pos[i][0], pos[i][1], pos[i + 1][0], pos[i + 1][1]);
        }

        for (int i = 0; i < 5; i++) {
            int x = pos[i][0];
            int y = pos[i][1];
            int st = estado(i);
            Color fondoNodo = st == 0 ? verde : st == 1 ? lima : gris;

            g2.setColor(new Color(0, 0, 0, 70));
            g2.fillOval(x - radio + 4, y - radio + 6, radio * 2, radio * 2);
            g2.setColor(fondoNodo);
            g2.fillOval(x - radio, y - radio, radio * 2, radio * 2);
            g2.setStroke(new BasicStroke(sobre == i ? 5f : 3f));
            g2.setColor(st == 2 ? new Color(70, 70, 70) : oro);
            g2.drawOval(x - radio, y - radio, radio * 2, radio * 2);

            if (st == 2) {
                candado(g2, x, y);
            } else {
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 32));
                String n = String.valueOf(i + 1);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(n, x - fm.stringWidth(n) / 2, y + fm.getAscent() / 2 - 2);
            }

            String texto = st == 0 ? Idioma.t("Completado", "Completed") : st == 1 ? Idioma.t("Disponible", "Available") : Idioma.t("Bloqueado", "Locked");
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texto, x - fm.stringWidth(texto) / 2, y - radio - 10);

            if (st == 0) {
                int totalEst = maxEstrellas[i];
                int inicioX = x - ((totalEst - 1) * 28) / 2;
                int obtenidas = Math.min(totalEst, Math.max(0, estrellas[i]));
                for (int s = 0; s < totalEst; s++) {
                    estrella(g2, inicioX + s * 28, y + radio + 22, 10, s < obtenidas);
                }
                String p = Idioma.t("Puntaje: ", "Score: ") + puntos[i];
                g2.setFont(new Font("Arial", Font.BOLD, 13));
                FontMetrics fm2 = g2.getFontMetrics();
                int ancho = fm2.stringWidth(p) + 16;
                g2.setColor(new Color(70, 42, 24, 210));
                g2.fillRoundRect(x - ancho / 2, y + radio + 34, ancho, 22, 10, 10);
                g2.setColor(oro);
                g2.drawString(p, x - fm2.stringWidth(p) / 2, y + radio + 50);
            }
        }
    }

    private void estrella(Graphics2D g2, int cx, int cy, int r, boolean llena) {
        int[] xs = new int[10];
        int[] ys = new int[10];
        for (int i = 0; i < 10; i++) {
            double a = Math.toRadians(-90 + i * 36);
            int rad = i % 2 == 0 ? r : r / 2;
            xs[i] = cx + (int) (Math.cos(a) * rad);
            ys[i] = cy + (int) (Math.sin(a) * rad);
        }
        g2.setColor(llena ? new Color(240, 200, 50) : new Color(90, 70, 45));
        g2.fillPolygon(xs, ys, 10);
        g2.setColor(new Color(90, 55, 20));
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawPolygon(xs, ys, 10);
    }

    private void candado(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(45, 45, 45));
        g2.setStroke(new BasicStroke(3f));
        g2.drawArc(x - 10, y - 18, 20, 18, 0, 180);
        g2.fillRoundRect(x - 14, y - 4, 28, 20, 5, 5);
        g2.setColor(Color.WHITE);
        g2.fillOval(x - 3, y + 2, 6, 6);
    }

    private int estado(int i) {
        if (pasado(i)) {
            return 0;
        }
        if (i == 0 || pasado(i - 1)) {
            return 1;
        }
        return 2;
    }

    private boolean pasado(int i) {
        return completados[i];
    }

    private int nodo(int x, int y) {
        for (int i = 0; i < 5; i++) {
            int dx = x - pos[i][0];
            int dy = y - pos[i][1];
            if (dx * dx + dy * dy <= radio * radio) {
                return i;
            }
        }
        return -1;
    }

    private void entrar(int i) {
        if (estado(i) == 2) {
            JOptionPane.showMessageDialog(this, Idioma.t("Nivel bloqueado. Completa el anterior.", "Level locked. Complete the previous one."));
            return;
        }
        if (i == 0) {
            new Nivel1(user);
            dispose();
            return;
        }
        if (i == 1) {
            new Nivel2(user);
            dispose();
            return;
        }
        if (i == 2) {
            new Nivel3(user);
            dispose();
            return;
        }
        if (i == 3) {
            new Nivel4(user);
            dispose();
            return;
        }
        if (i == 4) {
            new Nivel5(user);
            dispose();
            return;
        }
        if (pasado(i)) {
            JOptionPane.showMessageDialog(this, Idioma.t("Nivel ", "Level ") + (i + 1) + "\n" + Idioma.t("Puntaje: ", "Score: ") + puntos[i] + "\n" + Idioma.t("Estrellas: ", "Stars: ") + estrellas[i]);
            return;
        }
        JOptionPane.showMessageDialog(this, Idioma.t("Nivel ", "Level ") + (i + 1) + Idioma.t(" listo para jugar", " ready to play"));
    }

    private void volver() {
        new Jugar(user);
        dispose();
    }
}