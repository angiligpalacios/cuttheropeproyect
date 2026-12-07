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

public class Nivel2 extends NivelBase {

    private String user;
    private String nombre;
    private int[] av = {0, 0, 0, 1};
    private int vidas = 3;
    private int segundos = 0;
    private int acum = 0;
    private boolean pausado = false;
    private boolean terminado = false;
    private boolean arrastrando = false;
    private boolean izq = true;
    private boolean der = true;
    private boolean columpio = false;
    private boolean libre = false;
    private boolean enBurbuja = false;
    private boolean e1 = false;
    private boolean e2 = false;
    private int animL = 0;
    private int animR = 0;

    private double angulo;
    private double velAng;
    private double len;
    private double vx;
    private double vy;
    private double cx = 450;
    private double cy = 150;
    private int pinX = 530;
    private int pinY = 255;

    private final double gravedad = 0.28;
    private final int inicioX = 450;
    private final int inicioY = 150;
    private final int pinLX = 370;
    private final int pinLY = 255;
    private final int pinRX = 530;
    private final int pinRY = 255;
    private final int s1x = 450;
    private final int s1y = 330;
    private final int bubX = 545;
    private final int bubY = 415;
    private final int spikeX = 470;
    private final int spikeY = 268;
    private final int spikeW = 170;
    private final int bocaX = 490;
    private final int bocaY = 505;

    private final ArrayList<Point> trazo = new ArrayList<>();
    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);
    private Timer timer;

    public Nivel2(String user) {
        this.user = user;
        Sonido.fondoNivel(user, 2);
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
                if (pausado || terminado) {
                    return;
                }
                if (!(enBurbuja || izq || der)) {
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
                if (enBurbuja) {
                    if (cercaBurbuja()) {
                        reventar();
                    } else {
                        trazo.clear();
                    }
                    return;
                }
                boolean corto = false;
                if (izq && Cuerda.cortar(pinLX, pinLY, cx, cy, trazo)) {
                    izq = false;
                    anotar("izq");
                    Eventos.poner("corte");
                    animL = 14;
                    corto = true;
                }
                if (der && Cuerda.cortar(pinRX, pinRY, cx, cy, trazo)) {
                    der = false;
                    anotar("der");
                    Eventos.poner("corte");
                    animR = 14;
                    corto = true;
                }
                if (!corto) {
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
        return "nivel2";
    }

    public void iniciar() {
        cx = inicioX;
        cy = inicioY;
    }

    public void actualizar() {
        tick();
    }

    public boolean victoria() {
        return libre && e2 && cy > bocaY - 8 && cy < bocaY + 46 && cx > bocaX - 90 && cx < bocaX + 90 && vy > 0;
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
        if ("izq".equals(j)) {
            izq = true;
            animL = 0;
        }
        if ("der".equals(j)) {
            der = true;
            animR = 0;
        }
        if (izq && der && !enBurbuja) {
            columpio = false;
            libre = false;
            vx = 0;
            vy = 0;
            velAng = 0;
            iniciar();
        }
    }

    private void reiniciar() {
        segundos = 0;
        acum = 0;
        vidas = 3;
        izq = true;
        der = true;
        columpio = false;
        libre = false;
        enBurbuja = false;
        e1 = false;
        e2 = false;
        animL = 0;
        animR = 0;
        vx = 0;
        vy = 0;
        velAng = 0;
        trazo.clear();
        jugadas.clear();
        Historial.limpiar();
        Reloj.iniciar(180);
        iniciar();
    }

    private void tick() {
        segundos = Reloj.segundos();
        if (animL > 0) {
            animL--;
        }
        if (animR > 0) {
            animR--;
        }
        if (animL == 0 && animR == 0) {
            revisar();
        }
        if (columpio) {
            pendulo();
        } else if (enBurbuja) {
            cy -= 1.45;
            if (cx > spikeX - 18 && cx < spikeX + spikeW + 18 && cy <= spikeY + 26) {
                Eventos.choque("pico", cx, cy, spikeX + spikeW / 2.0, spikeY, 30);
                fallar();
                return;
            }
        } else if (libre) {
            vy += gravedad;
            cx += vx;
            cy += vy;
        } else if (izq && der) {
            iniciar();
        }

        if (!e1 && Math.hypot(cx - s1x, cy - s1y) < 34) {
            e1 = true;
            Eventos.choque("estrella", cx, cy, s1x, s1y, 40);
        }
        if (!e2 && !enBurbuja && Math.hypot(cx - bubX, cy - bubY) < 48) {
            e2 = true;
            Eventos.choque("estrella", cx, cy, bubX, bubY, 48);
            Eventos.choque("burbuja", cx, cy, bubX, bubY, 48);
            enBurbuja = true;
            libre = false;
            columpio = false;
            vx = 0;
            vy = 0;
            if (izq && der) {
                izq = false;
            }
        }
        if (!enBurbuja && (libre || columpio) && tocaPuas()) {
            Eventos.choque("pico", cx, cy, spikeX + spikeW / 2.0, spikeY, 30);
            fallar();
            return;
        }
        if (victoria()) {
            ganar();
            return;
        }
        if ((libre || enBurbuja) && (cy > 660 || cx < 180 || cx > 780)) {
            fallar();
        }
    }

    private void pendulo() {
        double acel = -(gravedad / len) * Math.sin(angulo);
        velAng += acel;
        velAng *= 0.992;
        angulo += velAng;
        cx = pinX + Math.sin(angulo) * len;
        cy = pinY + Math.cos(angulo) * len;
    }

    private void soltar() {
        vx = Math.cos(angulo) * len * velAng;
        vy = -Math.sin(angulo) * len * velAng;
        columpio = false;
        libre = true;
    }

    private void revisar() {
        if (libre || enBurbuja || animL > 0 || animR > 0) {
            return;
        }
        if (!izq && !der) {
            if (columpio) {
                soltar();
            } else {
                vx = 0;
                vy = 0;
                libre = true;
            }
            return;
        }
        if (!columpio && !izq && der) {
            empezar(pinRX, pinRY);
        }
        if (!columpio && izq && !der) {
            empezar(pinLX, pinLY);
        }
    }

    private void empezar(int px, int py) {
        columpio = true;
        pinX = px;
        pinY = py;
        len = Math.max(40, Math.hypot(cx - px, cy - py));
        angulo = Math.atan2(cx - px, cy - py);
        velAng = 0;
    }

    private void reventar() {
        enBurbuja = false;
        libre = false;
        if (izq && der) {
            izq = false;
        }
        if (!izq && !der) {
            der = true;
        }
        pinX = der ? pinRX : pinLX;
        pinY = der ? pinRY : pinLY;
        columpio = true;
        len = 175;
        angulo = 1.05;
        velAng = 0;
        cx = pinX + Math.sin(angulo) * len;
        cy = pinY + Math.cos(angulo) * len;
        vx = 0;
        vy = 0;
        trazo.clear();
    }

    public void dibujar(Graphics2D g2) {
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (izq) {
            g2.drawLine(pinLX, pinLY, (int) cx, (int) cy);
        } else if (animL > 0) {
            g2.drawLine(pinLX, pinLY, pinLX + (int) ((cx - pinLX) * 0.3), pinLY - (14 - animL) * 2);
        }
        if (der) {
            g2.drawLine(pinRX, pinRY, (int) cx, (int) cy);
        } else if (animR > 0) {
            g2.drawLine(pinRX, pinRY, pinRX + (int) ((cx - pinRX) * 0.3), pinRY - (14 - animR) * 2);
        }

        if (trazo.size() > 1 && (arrastrando || animL > 0 || animR > 0)) {
            g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(255, 255, 255, 220));
            for (int i = 1; i < trazo.size(); i++) {
                Point a = trazo.get(i - 1);
                Point b = trazo.get(i);
                g2.drawLine(a.x, a.y, b.x, b.y);
            }
        }

        pin(g2, pinLX, pinLY);
        pin(g2, pinRX, pinRY);
        puas(g2);
        pintar(new Pincho(spikeX + spikeW / 2, spikeY, 36), g2);

        if (!e1) {
            g2.setColor(new Color(255, 230, 80, 90));
            g2.fillOval(s1x - 26, s1y - 26, 52, 52);
            pintar(new EstrellaJuego(s1x, s1y), g2);
        }

        if (!e2) {
            burbuja(g2, bubX, bubY);
            pintar(new EstrellaJuego(bubX, bubY), g2);
        }
        if (enBurbuja) {
            burbuja(g2, (int) cx, (int) cy);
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
        int tomadas = (e1 ? 1 : 0) + (e2 ? 1 : 0);
        int vidasPerdidas = Math.max(0, 3 - vidas);
        int puntajeActual = Math.max(0, 3 - vidasPerdidas);
        g2.drawString(nombre, bocaX - g2.getFontMetrics().stringWidth(nombre) / 2, 640);
        g2.drawString(Idioma.nivel() + ": 2", 48, 470);
        g2.drawString(Idioma.puntaje() + ": " + puntajeActual, 48, 496);
        g2.drawString(Idioma.estrella() + " " + tomadas + "/2", 48, 522);
        g2.drawString(Idioma.vidas() + ": " + vidas, 48, 548);
        g2.drawString(Idioma.tiempo() + ": " + hora(), 48, 574);
    }

    private void puas(Graphics2D g2) {
        g2.setColor(new Color(110, 72, 40));
        g2.fillRoundRect(spikeX, spikeY - 7, spikeW, 14, 8, 8);
        g2.setColor(new Color(60, 38, 20));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(spikeX, spikeY - 7, spikeW, 14, 8, 8);
        int n = 7;
        for (int i = 0; i < n; i++) {
            int px = spikeX + 16 + i * ((spikeW - 32) / (n - 1));
            g2.setColor(new Color(35, 125, 205));
            g2.fillPolygon(new int[]{px - 9, px, px + 9}, new int[]{spikeY - 5, spikeY - 26, spikeY - 5}, 3);
            g2.fillPolygon(new int[]{px - 9, px, px + 9}, new int[]{spikeY + 5, spikeY + 26, spikeY + 5}, 3);
            g2.setColor(new Color(190, 230, 255));
            g2.fillPolygon(new int[]{px - 3, px, px + 3}, new int[]{spikeY - 8, spikeY - 20, spikeY - 8}, 3);
            g2.setColor(new Color(20, 70, 120));
            g2.drawPolygon(new int[]{px - 9, px, px + 9}, new int[]{spikeY - 5, spikeY - 26, spikeY - 5}, 3);
            g2.drawPolygon(new int[]{px - 9, px, px + 9}, new int[]{spikeY + 5, spikeY + 26, spikeY + 5}, 3);
        }
    }

    private void burbuja(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(170, 220, 255, 150));
        g2.fillOval(x - 32, y - 32, 64, 64);
        g2.setColor(new Color(230, 250, 255, 200));
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(x - 32, y - 32, 64, 64);
        g2.setColor(Color.WHITE);
        g2.drawArc(x - 16, y - 18, 18, 12, 30, 160);
    }

    private boolean tocaPuas() {
        return cx > spikeX - 16 && cx < spikeX + spikeW + 16 && cy > spikeY - 28 && cy < spikeY + 28;
    }

    private boolean cercaBurbuja() {
        for (int i = 0; i < trazo.size(); i++) {
            Point p = trazo.get(i);
            if (Math.hypot(p.x - cx, p.y - cy) <= 50) {
                return true;
            }
            if (i > 0) {
                Point a = trazo.get(i - 1);
                if (distancia(cx, cy, a.x, a.y, p.x, p.y) <= 50) {
                    return true;
                }
            }
        }
        return false;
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

    private void pin(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(70, 150, 230));
        g2.fillOval(x - 12, y - 12, 24, 24);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x - 12, y - 12, 24, 24);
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
        izq = true;
        der = true;
        columpio = false;
        libre = false;
        enBurbuja = false;
        e1 = false;
        e2 = false;
        animL = 0;
        animR = 0;
        vx = 0;
        vy = 0;
        velAng = 0;
        trazo.clear();
        jugadas.clear();
        Historial.limpiar();
        iniciar();
    }

    private void ganar() {
        if (terminado) {
            return;
        }
        Sonido.comer();
        terminado = true;
        timer.stop();
        int tomadas = (e1 ? 1 : 0) + (e2 ? 1 : 0);
        int vidasPerdidas = Math.max(0, 3 - vidas);
        int p = Math.max(0, 3 - vidasPerdidas);
        int seg = Reloj.segundos();
        segundos = seg;
        String cortes = Historial.resumen();
        String tiempo = hora();
        Reloj.pausar(true);
        Eventos.poner("victoria");
        Guardado.poner(() -> {
            Datos.ganar(user, 2, p, tomadas, seg);
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this,
                        Idioma.nivelCompletado() + "\n"
                        + Idioma.puntaje() + ": " + p + "\n"
                        + Idioma.estrellas() + ": " + tomadas + "\n"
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