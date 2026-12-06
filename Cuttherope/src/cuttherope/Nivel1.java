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
import cuttherope.datos.Perfil;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.*;

public class Nivel1 extends JFrame {

    private String user;
    private String nombre;
    private int[] av = {0, 0, 0, 1};
    private int vidas = 3;
    private int segundos = 0;
    private int acum = 0;
    private boolean pausado = false;
    private boolean terminado = false;
    private boolean cortada = false;
    private boolean cayendo = false;
    private boolean estrellaTomada = false;
    private boolean arrastrando = false;
    private int anim = 0;

    private double vy;
    private double cx;
    private double cy;

    private final int pinX = 450;
    private final int pinY = 108;
    private final int largo = 150;
    private final int estrellaX = 450;
    private final int estrellaY = 360;
    private final int bocaX = 450;
    private final int bocaY = 500;
    private final int corteX = 450;
    private final int corteY = 183;

    private final ArrayList<Point> trazo = new ArrayList<>();
    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);
    private Timer timer;

    public Nivel1(String user) {
        this.user = user;
        Sonido.fondoNivel(user, 1);
        Perfil perfil = Datos.leer(user);
        nombre = user;
        if (perfil != null) {
            if (perfil.nombre != null && !perfil.nombre.isEmpty()) {
                nombre = perfil.nombre;
            }
            if (perfil.avatar != null) {
                av = AvatarDibujo.partes(perfil.avatar);
            }
        }
        cx = pinX;
        cy = pinY + largo;

        setTitle("Cut the Rope");
        setSize(900, 680);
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
                dibujar(g2);
                g2.dispose();
            }
        };
        setContentPane(fondo);

        JButton btnPausa = new JButton(Idioma.pausa());
        btnPausa.setBounds(48, 58, 130, 40);
        btnPausa.setFont(new Font("Arial", Font.BOLD, 18));
        btnPausa.setForeground(oro);
        btnPausa.setBackground(cafe);
        btnPausa.setOpaque(true);
        btnPausa.setFocusPainted(false);
        btnPausa.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        btnPausa.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnPausa.addActionListener(e -> {
            pausado = true;
            Pausa menu = new Pausa(this, user, nombre, av);
            menu.setVisible(true);
            int r = menu.eleccion();
            if (r == Pausa.SALIR) {
                timer.stop();
                salir();
                return;
            }
            if (r == Pausa.REINICIAR) {
                reiniciar();
            }
            pausado = false;
        });
        fondo.add(btnPausa);

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (pausado || terminado || cortada) {
                    return;
                }
                arrastrando = true;
                trazo.clear();
                trazo.add(e.getPoint());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (!arrastrando) {
                    return;
                }
                trazo.add(e.getPoint());
                fondo.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!arrastrando) {
                    return;
                }
                arrastrando = false;
                trazo.add(e.getPoint());
                if (atraviesa()) {
                    cortada = true;
                    anim = 16;
                } else {
                    trazo.clear();
                }
            }
        };
        fondo.addMouseListener(mouse);
        fondo.addMouseMotionListener(mouse);

        timer = new Timer(16, e -> {
            if (!pausado && !terminado) {
                tick();
            }
            fondo.repaint();
        });
        timer.start();
        setVisible(true);
    }

    private void reiniciar() {
        segundos = 0;
        acum = 0;
        cortada = false;
        cayendo = false;
        Sonido.corte();
        estrellaTomada = false;
        anim = 0;
        vy = 0;
        vidas = 3;
        trazo.clear();
        cx = pinX;
        cy = pinY + largo;
    }

    private void tick() {
        acum += 16;
        if (acum >= 1000) {
            segundos++;
            acum -= 1000;
        }
        if (!cortada) {
            cx = pinX;
            cy = pinY + largo;
            return;
        }
        if (anim > 0) {
            anim--;
            cy = pinY + largo + (16 - anim) * 2;
            if (anim == 0) {
                cayendo = true;
                vy = 1;
            }
            return;
        }
        if (!cayendo) {
            return;
        }
        vy += 0.28;
        cy += vy;
        if (!estrellaTomada && Math.hypot(cx - estrellaX, cy - estrellaY) < 36) {
            estrellaTomada = true;
        }
        if (cy > bocaY - 8 && cy < bocaY + 40 && cx > bocaX - 46 && cx < bocaX + 46 && vy > 0) {
            ganar();
            return;
        }
        if (cy > 660) {
            fallar();
        }
    }

    private void dibujar(Graphics2D g2) {
        if (!cortada) {
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(pinX, pinY, pinX, pinY + largo);
        } else if (anim > 0) {
            int sep = (16 - anim) * 3;
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(pinX, pinY, pinX, corteY - sep);
            g2.drawLine(pinX, corteY + sep, pinX, pinY + largo + sep);
            g2.setColor(new Color(255, 245, 180, Math.min(255, anim * 16)));
            int r = (16 - anim) * 4;
            g2.fillOval(corteX - r, corteY - r, r * 2, r * 2);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(corteX - 28, corteY - 18, corteX + 28, corteY + 18);
        }

        if (trazo.size() > 1 && (arrastrando || anim > 0)) {
            g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(255, 255, 255, arrastrando ? 230 : Math.min(255, anim * 14)));
            for (int i = 1; i < trazo.size(); i++) {
                Point a = trazo.get(i - 1);
                Point b = trazo.get(i);
                g2.drawLine(a.x, a.y, b.x, b.y);
            }
        }

        g2.setColor(new Color(70, 150, 230));
        g2.fillOval(pinX - 10, pinY - 10, 20, 20);
        g2.setColor(Color.BLACK);
        g2.drawOval(pinX - 10, pinY - 10, 20, 20);

        if (!estrellaTomada) {
            g2.setColor(new Color(255, 230, 80, 90));
            g2.fillOval(estrellaX - 28, estrellaY - 28, 56, 56);
            estrella(g2, estrellaX, estrellaY, 16);
        }
        dulce(g2, (int) cx, (int) cy);

        g2.setColor(new Color(150, 100, 50));
        g2.fillRoundRect(bocaX - 48, bocaY + 58, 96, 16, 8, 8);
        AvatarDibujo.pintar(g2, bocaX - 48, bocaY + 8, 96, av[0], av[1], av[2], av[3]);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.drawString(nombre, bocaX - g2.getFontMetrics().stringWidth(nombre) / 2, 640);
        g2.drawString(Idioma.nivel() + ": 1", 48, 470);
        g2.drawString(Idioma.puntaje() + ": " + puntaje(), 48, 496);
        g2.drawString(Idioma.estrella() + " " + (estrellaTomada ? 1 : 0) + "/1", 48, 522);
        g2.drawString(Idioma.vidas() + ": " + vidas, 48, 548);
        g2.drawString(Idioma.tiempo() + ": " + hora(), 48, 574);
    }

    private boolean atraviesa() {
        int x1 = pinX;
        int y1 = pinY;
        int x2 = pinX;
        int y2 = pinY + largo;
        for (int i = 1; i < trazo.size(); i++) {
            Point a = trazo.get(i - 1);
            Point b = trazo.get(i);
            if (cruza(a.x, a.y, b.x, b.y, x1, y1, x2, y2)) {
                return true;
            }
            if (distancia(b.x, b.y, x1, y1, x2, y2) <= 12) {
                return true;
            }
        }
        return false;
    }

    private boolean cruza(double x1, double y1, double x2, double y2, double x3, double y3, double x4, double y4) {
        double d1 = (x4 - x3) * (y1 - y3) - (y4 - y3) * (x1 - x3);
        double d2 = (x4 - x3) * (y2 - y3) - (y4 - y3) * (x2 - x3);
        double d3 = (x2 - x1) * (y3 - y1) - (y2 - y1) * (x3 - x1);
        double d4 = (x2 - x1) * (y4 - y1) - (y2 - y1) * (x4 - x1);
        return ((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0)) && ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0));
    }

    private double distancia(double x, double y, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double l2 = dx * dx + dy * dy;
        if (l2 == 0) {
            return Math.hypot(x - x1, y - y1);
        }
        double t = ((x - x1) * dx + (y - y1) * dy) / l2;
        t = Math.max(0, Math.min(1, t));
        return Math.hypot(x - (x1 + t * dx), y - (y1 + t * dy));
    }

    private void dulce(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(210, 30, 40));
        g2.fillOval(x - 22, y - 22, 44, 44);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(4f));
        g2.drawArc(x - 14, y - 14, 28, 28, 30, 140);
        g2.drawArc(x - 14, y - 14, 28, 28, 210, 140);
        g2.setColor(new Color(255, 190, 40));
        g2.fillOval(x - 6, y - 6, 12, 12);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x - 22, y - 22, 44, 44);
    }

    private void estrella(Graphics2D g2, int x, int y, int r) {
        int[] xs = new int[10];
        int[] ys = new int[10];
        for (int i = 0; i < 10; i++) {
            double a = Math.toRadians(-90 + i * 36);
            int rad = i % 2 == 0 ? r : r / 2;
            xs[i] = x + (int) (Math.cos(a) * rad);
            ys[i] = y + (int) (Math.sin(a) * rad);
        }
        g2.setColor(new Color(255, 220, 40));
        g2.fillPolygon(xs, ys, 10);
    }

    private int puntaje() {
        int vidasPerdidas = Math.max(0, 3 - vidas);
        return Math.max(0, 3 - vidasPerdidas);
    }

    private int puntajeFinal() {
        return puntaje();
    }

    private String hora() {
        int h = segundos / 3600;
        int m = (segundos % 3600) / 60;
        int s = segundos % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    private void fallar() {
        vidas--;
        if (vidas <= 0) {
            terminado = true;
            timer.stop();
            JOptionPane.showMessageDialog(this, Idioma.sinVidas());
            salir();
            return;
        }
        cortada = false;
        cayendo = false;
        estrellaTomada = false;
        anim = 0;
        vy = 0;
        trazo.clear();
        cx = pinX;
        cy = pinY + largo;
    }

    private void ganar() {
        if (terminado) {
            return;
        }
        Sonido.comer();
        terminado = true;
        timer.stop();
        int p = puntajeFinal();
        int estrellasNivel = estrellaTomada ? 1 : 0;
        Datos.ganar(user, 1, p, estrellasNivel, segundos);
        JOptionPane.showMessageDialog(this, Idioma.nivelCompletado() + "\n" + Idioma.puntaje() + ": " + p + "\n" + Idioma.estrellas() + ": " + estrellasNivel);
        salir();
    }

    private void salir() {
        if (timer != null) {
            timer.stop();
        }
        new Niveles(user);
        dispose();
    }
}