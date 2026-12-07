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

public class Nivel1 extends NivelBase {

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
        iniciar();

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
            Hilos.pausar(true);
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
            Hilos.pausar(false);
            pausado = false;
        });
        fondo.add(btnPausa);

        JButton btnDeshacer = new JButton(Idioma.t("Deshacer", "Undo"));
        btnDeshacer.setBounds(190, 58, 140, 40);
        btnDeshacer.setFont(new Font("Arial", Font.BOLD, 18));
        btnDeshacer.setForeground(oro);
        btnDeshacer.setBackground(cafe);
        btnDeshacer.setOpaque(true);
        btnDeshacer.setFocusPainted(false);
        btnDeshacer.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        btnDeshacer.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnDeshacer.addActionListener(e -> deshacerJugada());
        fondo.add(btnDeshacer);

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
                if (Cuerda.cortar(pinX, pinY, cx, cy, trazo)) {
                    cortada = true;
                    anim = 16;
                    anotar("cuerda");
                    Eventos.poner("corte");
                } else {
                    trazo.clear();
                }
            }
        };
        fondo.addMouseListener(mouse);
        fondo.addMouseMotionListener(mouse);

        timer = new Timer(16, e -> {
            if (!pausado && !terminado) {
                actualizar();
            }
            fondo.repaint();
        });
        timer.start();
        Eventos.iniciar(this);
        Reloj.iniciar(180);
        Historial.limpiar();
        setVisible(true);
    }

    public String nombrePantalla() {
        return "nivel1";
    }

    public void iniciar() {
        cx = pinX;
        cy = pinY + largo;
    }

    public void actualizar() {
        tick();
    }

    public boolean victoria() {
        return cayendo && cy > bocaY - 8 && cy < bocaY + 40 && cx > bocaX - 46 && cx < bocaX + 46 && vy > 0;
    }

    public void aplicar(String evento) {
        if ("corte".equals(evento)) {
            ColaSonido.poner("corte");
        }
        if ("fallo".equals(evento)) {
            Mensajes.poner(Idioma.t("Perdiste una vida", "You lost a life"));
        }
        if ("victoria".equals(evento)) {
            Mensajes.poner(Idioma.t("Nivel superado", "Level cleared"));
        }
    }

    private void deshacerJugada() {
        String j = deshacer();
        if (j.isEmpty() || terminado) {
            return;
        }
        if ("cuerda".equals(j)) {
            cortada = false;
            cayendo = false;
            anim = 0;
            vy = 0;
            trazo.clear();
            cx = pinX;
            cy = pinY + largo;
        }
    }

    private void reiniciar() {
        segundos = 0;
        acum = 0;
        cortada = false;
        cayendo = false;
        estrellaTomada = false;
        anim = 0;
        vy = 0;
        vidas = 3;
        trazo.clear();
        jugadas.clear();
        Historial.limpiar();
        Reloj.iniciar(180);
        iniciar();
    }

    private void tick() {
        segundos = Reloj.segundos();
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
            Eventos.choque("estrella", cx, cy, estrellaX, estrellaY, 40);
        }
        if (victoria()) {
            ganar();
            return;
        }
        if (cy > 660) {
            fallar();
        }
    }

    public void dibujar(Graphics2D g2) {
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
            pintar(new EstrellaJuego(estrellaX, estrellaY), g2);
        }
        pintar(new Dulce((int) cx, (int) cy), g2);

        g2.setColor(new Color(150, 100, 50));
        g2.fillRoundRect(bocaX - 48, bocaY + 58, 96, 16, 8, 8);
        AvatarDibujo.pintar(g2, bocaX - 48, bocaY + 8, 96, av[0], av[1], av[2], av[3]);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        String aviso = Mensajes.actual();
        if (!aviso.isEmpty()) {
            g2.drawString(aviso, 280, 80);
        }
        g2.drawString(nombre, bocaX - g2.getFontMetrics().stringWidth(nombre) / 2, 640);
        g2.drawString(Idioma.nivel() + ": 1", 48, 470);
        g2.drawString(Idioma.puntaje() + ": " + puntaje(), 48, 496);
        g2.drawString(Idioma.estrella() + " " + (estrellaTomada ? 1 : 0) + "/1", 48, 522);
        g2.drawString(Idioma.vidas() + ": " + vidas, 48, 548);
        g2.drawString(Idioma.tiempo() + ": " + hora(), 48, 574);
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
            int r = JOptionPane.showOptionDialog(this,
                    Idioma.t("Te quedaste sin vidas", "You are out of lives"),
                    Idioma.t("Nivel perdido", "Level failed"),
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    new String[]{
                        Idioma.t("Reintentar", "Retry"),
                        Idioma.t("Volver al mapa", "Back to map")
                    },
                    Idioma.t("Reintentar", "Retry"));
            if (r != 0) {
                salir();
                return;
            }
            reiniciar();
            terminado = false;
            timer.start();
            return;
        }
        Eventos.poner("fallo");
        cortada = false;
        cayendo = false;
        estrellaTomada = false;
        anim = 0;
        vy = 0;
        trazo.clear();
        iniciar();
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
        int seg = Reloj.segundos();
        segundos = seg;
        String cortes = Historial.resumen();
        String tiempo = hora();
        Reloj.pausar(true);
        Eventos.poner("victoria");
        Guardado.poner(() -> {
            Datos.ganar(user, 1, p, estrellasNivel, seg);
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this,
                        Idioma.nivelCompletado() + "\n"
                        + Idioma.puntaje() + ": " + p + "\n"
                        + Idioma.estrellas() + ": " + estrellasNivel + "\n"
                        + Idioma.tiempo() + ": " + tiempo + "\n"
                        + Idioma.t("Cortes: ", "Cuts: ") + cortes);
                salir();
            });
        });
    }

    private void salir() {
        if (timer != null) {
            timer.stop();
        }
        Hilos.detenerNivel();
        if (Navegacion.hayAtras()) {
            Navegacion.regresar(this, user);
            return;
        }
        new Niveles(user);
        dispose();
    }
}