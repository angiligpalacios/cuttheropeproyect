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
import java.net.URL;
import java.util.ArrayList;
import javax.swing.*;

public class Nivel4 extends NivelBase {

    private final String user;
    private String nombre;
    private int[] av = {0, 0, 0, 1};
    private int vidas = 3;
    private int segundos = 0;
    private int acum = 0;
    private int marco = 0;
    private boolean pausado = false;
    private boolean terminado = false;
    private boolean arrastrando = false;
    private boolean listo = false;
    private boolean cuerda1 = true;
    private boolean subiendo = false;
    private boolean aire = false;
    private boolean enAire = false;
    private boolean libre = false;
    private boolean usoAlta = false;
    private boolean enBurbuja = true;
    private boolean burbujaViva = true;
    private boolean e1 = false;
    private boolean e2 = false;
    private boolean e3 = false;
    private int pop1 = 0;
    private int pop2 = 0;
    private int pop3 = 0;
    private int cuerda = 0;
    private int anim1 = 0;

    private final double gravedad = 0.28;
    private final double flotacion = 1.85;
    private double giro = -0.55;
    private double angulo;
    private double velAng;
    private double len;
    private double vx;
    private double vy;
    private double cx = 415;
    private double cy = 468;

    private final int inicioX = 415;
    private final int inicioY = 468;
    private final int pin1X = 415;
    private final int pin1Y = 562;
    private final int soplaX = 350;
    private final int soplaY = 188;
    private final int s1x = 468;
    private final int s1y = 228;
    private final int altaX = 558;
    private final int altaY = 205;
    private final int altaR = 52;
    private final int s2x = 572;
    private final int s2y = 112;
    private final int s3x = 552;
    private final int s3y = 428;
    private final int bocaX = 552;
    private final int bocaY = 505;
    private final int pinchoX = 492;
    private final int pinchoY = 328;
    private final int pinchoL = 148;

    private int pinX;
    private int pinY;
    private final ArrayList<Point> trazo = new ArrayList<>();
    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);
    private final Image fondoImg;
    private final Timer timer;

    public Nivel4(String user) {
        this.user = user;
        Sonido.fondoNivel(user, 4);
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

        URL urlFondo = getClass().getResource("/cuttherope/imagenes/Imagendefondo.jpg");
        fondoImg = (urlFondo != null) ? new ImageIcon(urlFondo).getImage() : null;

        setTitle("Cut the Rope");
        setSize(900, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel fondo = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (fondoImg != null) {
                    g.drawImage(fondoImg, 0, 0, getWidth(), getHeight(), this);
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
                if (pausado || terminado || listo) {
                    return;
                }
                if (Math.hypot(e.getX() - soplaX, e.getY() - soplaY) < 34) {
                    aire = !aire;
                    if (!aire) {
                        enAire = false;
                    } else if (!cuerda1 && cuerda == 0 && enBurbuja && burbujaViva) {
                        enAire = true;
                    }
                    fondo.repaint();
                    return;
                }
                if (!(cuerda1 || cuerda != 0 || (enBurbuja && burbujaViva))) {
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
                if (enBurbuja && burbujaViva && cercaBurbuja()) {
                    Eventos.choque("burbuja", cx, cy, cx, cy, 50);
                    enBurbuja = false;
                    burbujaViva = false;
                    subiendo = false;
                    enAire = false;
                    if (vy < 0) {
                        vy = 0.5;
                    }
                    if (!cuerda1 && cuerda == 0) {
                        libre = true;
                    }
                    trazo.clear();
                    return;
                }
                if (cuerda1 && Cuerda.cortar(pin1X, pin1Y, cx, cy, trazo)) {
                    cuerda1 = false;
                    anotar("cuerda1");
                    Eventos.poner("corte");
                    anim1 = 12;
                    if (enBurbuja && burbujaViva) {
                        subiendo = true;
                    } else {
                        libre = true;
                        subiendo = false;
                        enAire = false;
                        vy = Math.max(0.4, vy + gravedad);
                    }
                    trazo.clear();
                    return;
                }
                if (cuerda != 0 && Cuerda.cortar(pinX, pinY, cx, cy, trazo)) {
                    anotar("cuerda2");
                    Eventos.poner("corte");
                    cuerda = 0;
                    soltarSiPuede();
                    trazo.clear();
                    return;
                }
                trazo.clear();
            }
        };
        fondo.addMouseListener(mouse);
        fondo.addMouseMotionListener(mouse);

        iniciar();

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
        return "nivel4";
    }

    public void iniciar() {
        resetearRonda();
    }

    public void actualizar() {
        tick();
    }

    public boolean victoria() {
        return listo && pop1 == 0 && pop2 == 0 && pop3 == 0;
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
        if (j.isEmpty() || terminado || listo) {
            return;
        }
        if ("cuerda1".equals(j)) {
            cuerda1 = true;
            anim1 = 0;
            subiendo = false;
            libre = false;
            enAire = false;
            aire = false;
            cx = inicioX;
            cy = inicioY;
            len = Math.max(40, Math.hypot(cx - pin1X, cy - pin1Y));
            angulo = Math.atan2(cx - pin1X, cy - pin1Y);
            velAng = 0.015;
            vx = Math.cos(angulo) * len * velAng;
            vy = -Math.sin(angulo) * len * velAng;
            if (burbujaViva) {
                enBurbuja = true;
            }
        }
        if ("cuerda2".equals(j)) {
            cuerda = 2;
            libre = false;
            usoAlta = true;
            pinX = altaX;
            pinY = altaY;
            len = Math.max(40, Math.hypot(cx - pinX, cy - pinY));
            angulo = Math.atan2(cx - pinX, cy - pinY);
            velAng = 0.03;
        }
    }

    private void resetearRonda() {
        cuerda1 = true;
        subiendo = false;
        aire = false;
        enAire = false;
        libre = false;
        usoAlta = false;
        enBurbuja = true;
        burbujaViva = true;
        listo = false;
        e1 = false;
        e2 = false;
        e3 = false;
        pop1 = 0;
        pop2 = 0;
        pop3 = 0;
        cuerda = 0;
        anim1 = 0;
        cx = inicioX;
        cy = inicioY;
        len = Math.max(40, Math.hypot(cx - pin1X, cy - pin1Y));
        angulo = Math.atan2(cx - pin1X, cy - pin1Y);
        velAng = 0.015;
        vx = Math.cos(angulo) * len * velAng;
        vy = -Math.sin(angulo) * len * velAng;
        trazo.clear();
        jugadas.clear();
        Historial.limpiar();
    }

    private void reiniciar() {
        segundos = 0;
        acum = 0;
        vidas = 3;
        Reloj.iniciar(180);
        resetearRonda();
    }

    private boolean enChorroAire() {
        if (!aire) {
            return false;
        }
        return cx >= soplaX + 10 && cx <= soplaX + 275 && Math.abs(cy - soplaY) <= 60;
    }

    private void tick() {
        marco++;
        giro += 0.022;
        segundos = Reloj.segundos();
        if (pop1 > 0) {
            pop1--;
        }
        if (pop2 > 0) {
            pop2--;
        }
        if (pop3 > 0) {
            pop3--;
        }
        if (listo) {
            if (victoria()) {
                ganar();
            }
            return;
        }
        if (anim1 > 0) {
            anim1--;
        }

        boolean tieneBurbuja = enBurbuja && burbujaViva;

        if (tieneBurbuja) {
            subiendo = true;
            vy = -flotacion;
            cy += vy;
            if (enChorroAire()) {
                vx = 2.7;
                cx += vx;
                if (cy > s1y) {
                    cy -= 0.7;
                }
            } else if (enAire && cuerda == 0) {
                vx = 2.3;
                cx += vx;
            }
            if (cuerda1) {
                double dx = cx - pin1X;
                double dy = cy - pin1Y;
                double dist = Math.hypot(dx, dy);
                if (dist > len) {
                    cx = pin1X + (dx / dist) * len;
                    cy = pin1Y + (dy / dist) * len;
                }
            } else if (cuerda == 2 && !e2) {
                len = Math.hypot(s2x - pinX, s2y - pinY);
                irAngulo(s2x, s2y);
            } else if (cuerda != 0) {
                double dx = cx - pinX;
                double dy = cy - pinY;
                double dist = Math.hypot(dx, dy);
                if (dist > len) {
                    cx = pinX + (dx / dist) * len;
                    cy = pinY + (dy / dist) * len;
                }
                angulo = Math.atan2(cx - pinX, cy - pinY);
            }
        } else {
            subiendo = false;
            if (cuerda1) {
                vy += gravedad;
                double dist = Math.hypot(cx - pin1X, cy - pin1Y);
                if (dist < len - 3) {
                    cx += vx;
                    cy += vy;
                } else {
                    angulo = Math.atan2(cx - pin1X, cy - pin1Y);
                    double acel = -(gravedad / Math.max(40, len)) * Math.sin(angulo);
                    velAng += acel;
                    velAng *= 0.994;
                    angulo += velAng;
                    cx = pin1X + Math.sin(angulo) * len;
                    cy = pin1Y + Math.cos(angulo) * len;
                    vx = Math.cos(angulo) * len * velAng;
                    vy = -Math.sin(angulo) * len * velAng;
                }
            } else if (cuerda != 0) {
                pendulo();
            } else {
                libre = true;
                enAire = false;
                if (enChorroAire()) {
                    vx = Math.max(vx, 2.5);
                }
                vy += gravedad;
                cx += vx;
                cy += vy;
            }
        }

        if (tieneBurbuja && (enAire || enChorroAire()) && !usoAlta && Math.hypot(cx - altaX, cy - altaY) < altaR) {
            usoAlta = true;
            enAire = false;
            libre = false;
            cuerda = 2;
            pinX = altaX;
            pinY = altaY;
            len = Math.max(40, Math.hypot(cx - pinX, cy - pinY));
            angulo = Math.atan2(cx - pinX, cy - pinY);
            velAng = 0.03;
        }

        if (!e1 && Math.hypot(cx - s1x, cy - s1y) < 44) {
            e1 = true;
            pop1 = 22;
            Eventos.choque("estrella", cx, cy, s1x, s1y, 44);
        }
        if (!e2 && Math.hypot(cx - s2x, cy - s2y) < 40) {
            e2 = true;
            pop2 = 22;
            Eventos.choque("estrella", cx, cy, s2x, s2y, 40);
        }
        if (!e3 && Math.hypot(cx - s3x, cy - s3y) < 46) {
            e3 = true;
            pop3 = 22;
            Eventos.choque("estrella", cx, cy, s3x, s3y, 46);
        }
        if (tocaPincho()) {
            Eventos.choque("pico", cx, cy, pinchoX, pinchoY, pinchoL / 2.0 + 24);
            fallar();
            return;
        }
        if (libre && cy > bocaY - 6 && cy < bocaY + 55 && cx > bocaX - 70 && cx < bocaX + 70 && vy > 0) {
            if (e1 && e2 && e3) {
                listo = true;
            } else {
                JOptionPane.showMessageDialog(this, Idioma.faltanEstrellas());
                fallar();
            }
            return;
        }
        if (cy < 24 || cy > 660 || cx < 180 || cx > 800) {
            fallar();
        }
    }

    private void pendulo() {
        double dist = Math.hypot(cx - pinX, cy - pinY);
        if (dist < len - 4) {
            vy += gravedad;
            cx += vx;
            cy += vy;
            return;
        }
        angulo = Math.atan2(cx - pinX, cy - pinY);
        double acel = -(gravedad / Math.max(40, len)) * Math.sin(angulo);
        velAng += acel;
        velAng *= 0.994;
        if (Math.abs(velAng) < 0.012 && Math.abs(angulo) > 0.2) {
            velAng = -Math.signum(angulo) * 0.025;
        }
        angulo += velAng;
        cx = pinX + Math.sin(angulo) * len;
        cy = pinY + Math.cos(angulo) * len;
        vx = Math.cos(angulo) * len * velAng;
        vy = -Math.sin(angulo) * len * velAng;
    }

    private void irAngulo(int x, int y) {
        double destino = Math.atan2(x - pinX, y - pinY);
        double diff = destino - angulo;
        while (diff > Math.PI) {
            diff -= 2 * Math.PI;
        }
        while (diff < -Math.PI) {
            diff += 2 * Math.PI;
        }
        if (Math.abs(diff) > 0.03) {
            angulo += Math.signum(diff) * 0.03;
        }
        cx = pinX + Math.sin(angulo) * len;
        cy = pinY + Math.cos(angulo) * len;
    }

    private void soltarSiPuede() {
        if (cuerda != 0 || (enBurbuja && burbujaViva)) {
            return;
        }
        libre = true;
        enAire = false;
        subiendo = false;
        vx = (bocaX - cx) * 0.02;
        vy = Math.max(0.35, vy + gravedad);
    }

    public void dibujar(Graphics2D g2) {
        g2.setColor(new Color(255, 255, 255, 200));
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{7f, 6f}, 0));
        g2.drawOval(altaX - altaR, altaY - altaR, altaR * 2, altaR * 2);

        pincho(g2);
        pintar(new Pincho(pinchoX, pinchoY, 28), g2);
        globo(g2);

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (cuerda1) {
            g2.drawLine(pin1X, pin1Y, (int) cx, (int) cy + 18);
        } else if (anim1 > 0) {
            g2.drawLine(pin1X, pin1Y, pin1X, pin1Y - 28);
        }
        if (cuerda != 0) {
            g2.drawLine(pinX, pinY, (int) cx, (int) cy);
        }

        if (trazo.size() > 1 && arrastrando) {
            g2.setColor(new Color(255, 255, 255, 220));
            g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 1; i < trazo.size(); i++) {
                Point a = trazo.get(i - 1);
                Point b = trazo.get(i);
                g2.drawLine(a.x, a.y, b.x, b.y);
            }
        }

        pin(g2, pin1X, pin1Y);
        pin(g2, altaX, altaY);

        mostrar(g2, s1x, s1y, e1, pop1);
        mostrar(g2, s2x, s2y, e2, pop2);
        mostrar(g2, s3x, s3y, e3, pop3);

        if (!terminado && !listo && enBurbuja && burbujaViva) {
            burbuja(g2, (int) cx, (int) cy);
        }

        pintar(new Dulce((int) cx, (int) cy), g2);

        g2.setColor(new Color(242, 206, 70));
        g2.fillRoundRect(bocaX - 52, bocaY - 18, 104, 108, 6, 6);
        g2.setColor(new Color(190, 150, 40));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(bocaX - 52, bocaY - 18, 104, 108, 6, 6);
        AvatarDibujo.pintar(g2, bocaX - 42, bocaY - 4, 84, av[0], av[1], av[2], av[3]);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        String aviso = Mensajes.actual();
        if (!aviso.isEmpty()) {
            g2.drawString(aviso, 280, 80);
        }
        int tomadas = (e1 ? 1 : 0) + (e2 ? 1 : 0) + (e3 ? 1 : 0);
        int vidasPerdidas = Math.max(0, 3 - vidas);
        int puntajeActual = Math.max(0, 3 - vidasPerdidas);
        g2.drawString(nombre, bocaX - g2.getFontMetrics().stringWidth(nombre) / 2, bocaY + 118);
        g2.drawString(Idioma.nivel() + ": 4", 48, 470);
        g2.drawString(Idioma.puntaje() + ": " + puntajeActual, 48, 496);
        g2.drawString(Idioma.estrella() + " " + tomadas + "/3", 48, 522);
        g2.drawString(Idioma.vidas() + ": " + vidas, 48, 548);
        g2.drawString(Idioma.tiempo() + ": " + hora(), 48, 574);
    }

    private void globo(Graphics2D g2) {
        g2.setColor(new Color(70, 165, 230));
        g2.fillOval(soplaX - 24, soplaY - 28, 48, 52);
        g2.setColor(new Color(190, 230, 255));
        g2.fillOval(soplaX - 12, soplaY - 16, 14, 16);
        g2.setColor(new Color(40, 110, 175));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(soplaX - 24, soplaY - 28, 48, 52);
        g2.setColor(new Color(70, 165, 230));
        g2.fillPolygon(new int[]{soplaX - 6, soplaX + 6, soplaX}, new int[]{soplaY + 22, soplaY + 22, soplaY + 32}, 3);
        if (aire) {
            for (int i = 0; i < 5; i++) {
                int ax = soplaX + 30 + ((marco * 5 + i * 38) % 210);
                g2.setColor(new Color(190, 230, 255, 100));
                g2.fillOval(ax, soplaY - 12 + (i % 3) * 5, 20, 12);
            }
        }
    }

    private void pincho(Graphics2D g2) {
        Graphics2D g = (Graphics2D) g2.create();
        g.translate(pinchoX, pinchoY);
        g.rotate(giro);
        g.setColor(new Color(120, 78, 42));
        g.fillRoundRect(-pinchoL / 2, -8, pinchoL, 16, 6, 6);
        g.setColor(new Color(70, 45, 25));
        g.drawRoundRect(-pinchoL / 2, -8, pinchoL, 16, 6, 6);
        g.setColor(new Color(40, 140, 220));
        for (int i = 0; i < 6; i++) {
            int x = -pinchoL / 2 + 12 + i * 22;
            g.fillPolygon(new int[]{x, x + 8, x + 16}, new int[]{-7, -26, -7}, 3);
            g.fillPolygon(new int[]{x, x + 8, x + 16}, new int[]{7, 26, 7}, 3);
        }
        g.dispose();
    }

    private boolean tocaPincho() {
        double dx = cx - pinchoX;
        double dy = cy - pinchoY;
        double c = Math.cos(-giro);
        double s = Math.sin(-giro);
        double lx = dx * c - dy * s;
        double ly = dx * s + dy * c;
        return Math.abs(ly) < 18 && lx > -pinchoL / 2.0 + 6 && lx < pinchoL / 2.0 - 6;
    }

    private void mostrar(Graphics2D g2, int x, int y, boolean tomada, int pop) {
        if (tomada && pop <= 0) {
            return;
        }
        if (!tomada) {
            int pulso = 20 + (int) (5 * Math.sin(marco / 8.0));
            g2.setColor(new Color(255, 230, 80, 100));
            g2.fillOval(x - pulso, y - pulso, pulso * 2, pulso * 2);
            pintar(new EstrellaJuego(x, y), g2);
            return;
        }
        int alfa = Math.max(0, Math.min(255, pop * 12));
        g2.setColor(new Color(255, 240, 120, alfa));
        g2.fillOval(x - 26, y - 26, 52, 52);
        estrella(g2, x, y, 15, alfa);
    }

    private boolean cercaBurbuja() {
        for (Point p : trazo) {
            if (Math.hypot(p.x - cx, p.y - cy) <= 50) {
                return true;
            }
        }
        return false;
    }

    private void pin(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(70, 160, 230));
        g2.fillOval(x - 12, y - 12, 24, 24);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x - 12, y - 12, 24, 24);
    }

    private void estrella(Graphics2D g2, int x, int y, int r, int alfa) {
        int[] xs = new int[10];
        int[] ys = new int[10];
        for (int i = 0; i < 10; i++) {
            double a = Math.toRadians(-90 + i * 36);
            int rad = i % 2 == 0 ? r : r / 2;
            xs[i] = x + (int) (Math.cos(a) * rad);
            ys[i] = y + (int) (Math.sin(a) * rad);
        }
        g2.setColor(new Color(255, 220, 40, Math.max(0, Math.min(255, alfa))));
        g2.fillPolygon(xs, ys, 10);
    }

    private void burbuja(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(170, 220, 255, 140));
        g2.fillOval(x - 30, y - 30, 60, 60);
        g2.setColor(new Color(230, 250, 255, 220));
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(x - 30, y - 30, 60, 60);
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
        resetearRonda();
    }

    private void ganar() {
        if (terminado) {
            return;
        }
        Sonido.comer();
        terminado = true;
        if (timer != null) {
            timer.stop();
        }
        int tomadas = (e1 ? 1 : 0) + (e2 ? 1 : 0) + (e3 ? 1 : 0);
        int vidasPerdidas = Math.max(0, 3 - vidas);
        int p = Math.max(0, 3 - vidasPerdidas);
        int seg = Reloj.segundos();
        segundos = seg;
        String cortes = Historial.resumen();
        String tiempo = hora();
        Reloj.pausar(true);
        Eventos.poner("victoria");
        Guardado.poner(() -> {
            Datos.ganar(user, 4, p, tomadas, seg);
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