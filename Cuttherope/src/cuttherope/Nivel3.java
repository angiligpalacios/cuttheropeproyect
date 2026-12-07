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

public class Nivel3 extends NivelBase {

    private final String user;
    private String nombre;
    private int[] av = {0, 0, 0, 1};
    private int vidas = 3;
    private int segundos = 0;
    private int acum = 0;
    private boolean pausado = false;
    private boolean terminado = false;
    private boolean arrastrando = false;
    private boolean cuerda1 = true;
    private boolean libre = false;
    private boolean enBurbuja = false;
    private boolean burbujaUsada = false;
    private boolean listo = false;
    private boolean e1 = false;
    private boolean e2 = false;
    private boolean e3 = false;
    private int pop1 = 0;
    private int pop2 = 0;
    private int pop3 = 0;
    private boolean usoBaja = false;
    private boolean usoAlta = false;
    private int cuerda = 0;
    private int anim1 = 0;
    private int marco = 0;
    private int explota = 0;

    private double angulo;
    private double velAng;
    private double len;
    private double vx;
    private double vy;
    private double cx = 640;
    private double cy = 145;

    private final double gravedad = 0.28;
    private final int pin1X = 640;
    private final int pin1Y = 68;
    private final int inicioX = 640;
    private final int inicioY = 145;
    private final int s1x = 640;
    private final int s1y = 230;
    private final int spike1X = 365;
    private final int spike1Y = 36;
    private final int spike1H = 78;
    private final int spike2X = 545;
    private final int spike2Y = 165;
    private final int spike2H = 130;
    private final int altaX = 400;
    private final int altaY = 230;
    private final int altaR = 72;
    private final int sTopX = 448;
    private final int sTopY = 150;
    private final int sFinX = 400;
    private final int sFinY = 365;
    private final int bocaX = 400;
    private final int bocaY = 445;
    private final int bajaX = 590;
    private final int bajaY = 430;
    private final int bajaR = 78;
    private final int bubX = 490;
    private final int bubY = 545;

    private int pinX;
    private int pinY;
    private final ArrayList<Point> trazo = new ArrayList<>();
    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);
    private final Image fondoImg;
    private final Timer timer;

    public Nivel3(String user) {
        this.user = user;
        Sonido.fondoNivel(user, 3);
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
                if (pausado || terminado || listo || explota > 0) {
                    return;
                }
                if (!(cuerda1 || cuerda != 0 || enBurbuja)) {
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
                if (enBurbuja && cercaBurbuja()) {
                    reventar();
                    return;
                }
                if (cuerda1 && Cuerda.cortar(pin1X, pin1Y, cx, cy, trazo)) {
                    cuerda1 = false;
                    anotar("cuerda1");
                    Eventos.poner("corte");
                    anim1 = 14;
                    trazo.clear();
                    return;
                }
                if (cuerda != 0 && Cuerda.cortar(pinX, pinY, cx, cy, trazo)) {
                    soltar();
                    return;
                }
                trazo.clear();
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
        return "nivel3";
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
            libre = false;
            vx = 0;
            vy = 0;
            cx = inicioX;
            cy = inicioY;
        }
        if ("suelta1".equals(j)) {
            libre = false;
            enBurbuja = false;
            agarrar(1, bajaX, bajaY);
        }
        if ("suelta2".equals(j)) {
            libre = false;
            agarrar(2, altaX, altaY);
        }
    }

    private void resetearRonda() {
        cuerda1 = true;
        libre = false;
        enBurbuja = false;
        burbujaUsada = false;
        listo = false;
        e1 = false;
        e2 = false;
        e3 = false;
        pop1 = 0;
        pop2 = 0;
        pop3 = 0;
        usoBaja = false;
        usoAlta = false;
        cuerda = 0;
        anim1 = 0;
        explota = 0;
        vx = 0;
        vy = 0;
        velAng = 0;
        trazo.clear();
        jugadas.clear();
        Historial.limpiar();
        cx = inicioX;
        cy = inicioY;
    }

    private void reiniciar() {
        segundos = 0;
        acum = 0;
        vidas = 3;
        Reloj.iniciar(180);
        resetearRonda();
    }

    private void tick() {
        marco++;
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
        if (explota > 0) {
            explota++;
            if (explota > 26) {
                explota = 0;
                fallar();
            }
            return;
        }
        if (listo) {
            if (victoria()) {
                ganar();
            }
            return;
        }
        if (anim1 > 0) {
            anim1--;
            if (anim1 == 0 && !cuerda1 && cuerda == 0 && !enBurbuja) {
                libre = true;
                vx = 0;
                vy = 0;
            }
        }

        if (enBurbuja) {
            cy -= 2.15;
            if (cy < 70) {
                cy = 70;
            }
            double metaX = e2 ? bocaX : sTopX;
            cx += (metaX - cx) * 0.04;
            if (cuerda != 0) {
                len = Math.max(40, Math.hypot(cx - pinX, cy - pinY));
                angulo = Math.atan2(cx - pinX, cy - pinY);
            }
        } else if (cuerda != 0 && cy < pinY + 6) {
            vy += gravedad;
            if (vy < 0.55) {
                vy = 0.55;
            }
            cx += vx;
            cy += vy;
        } else if (cuerda != 0) {
            pendulo();
        } else if (libre) {
            vy += gravedad;
            cx += vx;
            cy += vy;
            if (!enBurbuja && !burbujaUsada && Math.hypot(cx - bubX, cy - bubY) < 42) {
                Eventos.choque("burbuja", cx, cy, bubX, bubY, 48);
                entrarBurbuja();
                return;
            }
        } else if (cuerda1) {
            cx = inicioX;
            cy = inicioY;
        }

        if (libre && !usoBaja && !enBurbuja && Math.hypot(cx - bajaX, cy - bajaY) < bajaR) {
            usoBaja = true;
            agarrar(1, bajaX, bajaY);
        }
        if (enBurbuja && cuerda == 0 && !usoAlta && Math.hypot(cx - altaX, cy - altaY) < altaR) {
            usoAlta = true;
            agarrar(2, altaX, altaY);
        }

        if (!e1 && Math.hypot(cx - s1x, cy - s1y) < 42) {
            e1 = true;
            pop1 = 22;
            Eventos.choque("estrella", cx, cy, s1x, s1y, 42);
        }
        if (!e2 && Math.hypot(cx - sTopX, cy - sTopY) < 42) {
            e2 = true;
            pop2 = 22;
            Eventos.choque("estrella", cx, cy, sTopX, sTopY, 42);
        }
        if (!e3 && !enBurbuja && Math.hypot(cx - sFinX, cy - sFinY) < 46) {
            e3 = true;
            pop3 = 22;
            Eventos.choque("estrella", cx, cy, sFinX, sFinY, 46);
        }
        if (tocaPuas()) {
            int radio = enBurbuja ? 28 : 18;
            if (cercaBarra(spike1X, spike1Y, spike1H, radio)) {
                Eventos.choque("pico", cx, cy, spike1X, spike1Y + spike1H / 2.0, spike1H / 2.0 + radio + 10);
            }
            if (cercaBarra(spike2X, spike2Y, spike2H, radio)) {
                Eventos.choque("pico", cx, cy, spike2X, spike2Y + spike2H / 2.0, spike2H / 2.0 + radio + 10);
            }
            explotar();
            return;
        }
        if (libre && !enBurbuja && cy > bocaY - 8 && cy < bocaY + 50 && cx > bocaX - 90 && cx < bocaX + 90 && vy > 0) {
            if (e1 && e2 && e3) {
                listo = true;
            } else {
                JOptionPane.showMessageDialog(this, Idioma.faltanEstrellas());
                fallar();
            }
            return;
        }
        if (!enBurbuja && (libre || cuerda != 0) && (cy > 660 || cy < 30 || cx < 200 || cx > 780)) {
            fallar();
            return;
        }
        if (enBurbuja && (cx < 160 || cx > 800)) {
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
        velAng *= 0.992;
        angulo += velAng;
        cx = pinX + Math.sin(angulo) * len;
        cy = pinY + Math.cos(angulo) * len;
        vx = Math.cos(angulo) * len * velAng;
        vy = -Math.sin(angulo) * len * velAng;
    }

    private void explotar() {
        if (explota > 0 || terminado) {
            return;
        }
        explota = 1;
        enBurbuja = false;
        libre = false;
        vx = 0;
        vy = 0;
        velAng = 0;
    }

    private void entrarBurbuja() {
        enBurbuja = true;
        burbujaUsada = true;
        cuerda = 0;
        libre = false;
        vx = 0;
        vy = -2.15;
        velAng = 0;
        trazo.clear();
    }

    private void agarrar(int cual, int px, int py) {
        cuerda = cual;
        libre = false;
        pinX = px;
        pinY = py;
        len = Math.max(40, Math.hypot(cx - px, cy - py));
        angulo = Math.atan2(cx - px, cy - py);
        double tangenteX = Math.cos(angulo);
        double tangenteY = -Math.sin(angulo);
        double velTangencial = vx * tangenteX + vy * tangenteY;
        velAng = velTangencial / Math.max(40, len);
        if (Math.abs(velAng) < 0.025) {
            double ox = cual == 1 ? bubX : sTopX;
            double oy = cual == 1 ? bubY : sTopY;
            double destino = Math.atan2(ox - px, oy - py);
            double diff = destino - angulo;
            while (diff > Math.PI) {
                diff -= 2 * Math.PI;
            }
            while (diff < -Math.PI) {
                diff += 2 * Math.PI;
            }
            velAng = Math.signum(diff) * 0.035;
        }
    }

    private void soltar() {
        double svx = Math.cos(angulo) * len * velAng;
        double svy = -Math.sin(angulo) * len * velAng;
        anotar(cuerda == 1 ? "suelta1" : "suelta2");
        Eventos.poner("corte");
        cuerda = 0;
        trazo.clear();
        if (enBurbuja) {
            libre = false;
            return;
        }
        enBurbuja = false;
        libre = true;
        vx = svx;
        vy = Math.max(0.3, svy);
    }

    private void reventar() {
        enBurbuja = false;
        trazo.clear();
        if (vy < 0) {
            vy = 0;
        }
        if (cuerda != 0) {
            libre = false;
            len = Math.max(40, Math.hypot(cx - pinX, cy - pinY));
            angulo = Math.atan2(cx - pinX, cy - pinY);
            velAng = 0;
            if (cy < pinY) {
                vy = 0.7;
            }
            return;
        }
        libre = true;
        vx = (bocaX - cx) * 0.02;
        vy = 0.8;
    }

    public void dibujar(Graphics2D g2) {
        g2.setStroke(new BasicStroke(2.2f));
        g2.setColor(new Color(255, 255, 255, 170));
        g2.drawOval(bajaX - bajaR, bajaY - bajaR, bajaR * 2, bajaR * 2);
        g2.drawOval(altaX - altaR, altaY - altaR, altaR * 2, altaR * 2);

        puasV(g2, spike1X, spike1Y, spike1H);
        puasV(g2, spike2X, spike2Y, spike2H);
        pintar(new Pincho(spike1X, spike1Y + spike1H / 2, 28), g2);
        pintar(new Pincho(spike2X, spike2Y + spike2H / 2, 28), g2);

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (cuerda1) {
            g2.drawLine(pin1X, pin1Y, (int) cx, (int) cy);
        } else if (anim1 > 0) {
            int sep = (14 - anim1) * 3;
            g2.drawLine(pin1X, pin1Y, pin1X, pin1Y + 26);
            g2.drawLine(pin1X, (int) cy - sep, pin1X, (int) cy);
        }
        if (cuerda != 0) {
            g2.drawLine(pinX, pinY, (int) cx, (int) cy);
        }

        if (trazo.size() > 1 && arrastrando) {
            g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(255, 255, 255, 220));
            for (int i = 1; i < trazo.size(); i++) {
                Point a = trazo.get(i - 1);
                Point b = trazo.get(i);
                g2.drawLine(a.x, a.y, b.x, b.y);
            }
        }

        pin(g2, pin1X, pin1Y);
        pin(g2, bajaX, bajaY);
        pin(g2, altaX, altaY);

        mostrar(g2, s1x, s1y, e1, pop1);
        mostrar(g2, sTopX, sTopY, e2, pop2);
        mostrar(g2, sFinX, sFinY, e3, pop3);

        if (!terminado && !listo) {
            if (!enBurbuja && !burbujaUsada) {
                burbuja(g2, bubX, bubY);
            } else if (enBurbuja && explota == 0) {
                burbuja(g2, (int) cx, (int) cy);
            }
        }

        if (explota > 0) {
            int r = 14 + explota * 3;
            g2.setColor(new Color(255, 70, 30, Math.max(0, 255 - explota * 8)));
            g2.fillOval((int) cx - r, (int) cy - r, r * 2, r * 2);
            g2.setColor(new Color(255, 210, 60, Math.max(0, 220 - explota * 8)));
            g2.fillOval((int) cx - r / 2, (int) cy - r / 2, r, r);
        } else {
            pintar(new Dulce((int) cx, (int) cy), g2);
        }

        g2.setColor(new Color(150, 100, 50));
        g2.fillRoundRect(bocaX - 48, bocaY + 58, 96, 16, 8, 8);
        AvatarDibujo.pintar(g2, bocaX - 48, bocaY + 8, 96, av[0], av[1], av[2], av[3]);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        String aviso = Mensajes.actual();
        if (!aviso.isEmpty()) {
            g2.drawString(aviso, 280, 80);
        }
        int tomadas = (e1 ? 1 : 0) + (e2 ? 1 : 0) + (e3 ? 1 : 0);
        int vidasPerdidas = Math.max(0, 3 - vidas);
        int puntajeActual = Math.max(0, 3 - vidasPerdidas);
        g2.drawString(nombre, bocaX - g2.getFontMetrics().stringWidth(nombre) / 2, bocaY + 125);
        g2.drawString(Idioma.nivel() + ": 3", 48, 470);
        g2.drawString(Idioma.puntaje() + ": " + puntajeActual, 48, 496);
        g2.drawString(Idioma.estrella() + " " + tomadas + "/3", 48, 522);
        g2.drawString(Idioma.vidas() + ": " + vidas, 48, 548);
        g2.drawString(Idioma.tiempo() + ": " + hora(), 48, 574);
    }

    private void mostrar(Graphics2D g2, int x, int y, boolean tomada, int pop) {
        if (tomada && pop <= 0) {
            return;
        }
        if (!tomada) {
            int pulso = 22 + (int) (6 * Math.sin(marco / 8.0));
            g2.setColor(new Color(255, 230, 80, 90));
            g2.fillOval(x - pulso, y - pulso, pulso * 2, pulso * 2);
            pintar(new EstrellaJuego(x, y), g2);
            return;
        }
        float crece = 1f + (22 - pop) * 0.09f;
        int alfa = Math.max(0, Math.min(255, pop * 12));
        int radio = (int) (28 * crece);
        g2.setColor(new Color(255, 240, 120, alfa));
        g2.fillOval(x - radio, y - radio, radio * 2, radio * 2);
        int d = (22 - pop) * 4;
        g2.setColor(new Color(255, 255, 255, alfa));
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(x - d, y, x - d - 10, y);
        g2.drawLine(x + d, y, x + d + 10, y);
        g2.drawLine(x, y - d, x, y - d - 10);
        g2.drawLine(x, y + d, x, y + d + 10);
        estrella(g2, x, y, (int) (13 * crece), alfa);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.setColor(new Color(255, 220, 40, alfa));
        g2.drawString("+5", x + 16, y - d);
    }

    private void puasV(Graphics2D g2, int x, int y, int h) {
        g2.setColor(new Color(110, 72, 40));
        g2.fillRoundRect(x - 7, y, 14, h, 8, 8);
        g2.setColor(new Color(60, 38, 20));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x - 7, y, 14, h, 8, 8);
        int n = 4;
        for (int i = 0; i < n; i++) {
            int py = y + 16 + i * ((h - 32) / Math.max(1, n - 1));
            g2.setColor(new Color(35, 125, 205));
            g2.fillPolygon(new int[]{x - 5, x - 28, x - 5}, new int[]{py - 9, py, py + 9}, 3);
            g2.fillPolygon(new int[]{x + 5, x + 28, x + 5}, new int[]{py - 9, py, py + 9}, 3);
            g2.setColor(new Color(20, 70, 120));
            g2.drawPolygon(new int[]{x - 5, x - 28, x - 5}, new int[]{py - 9, py, py + 9}, 3);
            g2.drawPolygon(new int[]{x + 5, x + 28, x + 5}, new int[]{py - 9, py, py + 9}, 3);
        }
    }

    private boolean tocaPuas() {
        int radio = enBurbuja ? 28 : 18;
        return cercaBarra(spike1X, spike1Y, spike1H, radio) || cercaBarra(spike2X, spike2Y, spike2H, radio);
    }

    private boolean cercaBarra(int x, int y, int h, int radio) {
        double distBarra = distancia(cx, cy, x, y, x, y + h);
        if (distBarra < 7 + radio) {
            return true;
        }
        int n = 4;
        for (int i = 0; i < n; i++) {
            int py = y + 16 + i * ((h - 32) / Math.max(1, n - 1));
            if (distancia(cx, cy, x - 5, py, x - 28, py) < radio) {
                return true;
            }
            if (distancia(cx, cy, x + 5, py, x + 28, py) < radio) {
                return true;
            }
        }
        return false;
    }

    private boolean cercaBurbuja() {
        for (Point p : trazo) {
            if (Math.hypot(p.x - cx, p.y - cy) <= 52) {
                return true;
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
        g2.fillOval(x - 11, y - 11, 22, 22);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x - 11, y - 11, 22, 22);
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
        g2.setColor(new Color(170, 220, 255, 150));
        g2.fillOval(x - 30, y - 30, 60, 60);
        g2.setColor(new Color(230, 250, 255, 210));
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(x - 30, y - 30, 60, 60);
        g2.setColor(Color.WHITE);
        g2.drawArc(x - 14, y - 16, 16, 11, 30, 160);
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
            Datos.ganar(user, 3, p, tomadas, seg);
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