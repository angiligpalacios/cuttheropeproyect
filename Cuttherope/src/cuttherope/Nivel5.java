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

public class Nivel5 extends NivelBase {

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
    private boolean ul = true;
    private boolean ll = true;
    private boolean ur = true;
    private boolean lr = true;
    private boolean rebote = false;
    private boolean reboteRegreso = false;
    private boolean colgado = false;
    private boolean soloAbajo = false;
    private boolean enBurbuja = false;
    private boolean enArana = false;
    private boolean libre = false;
    private boolean e1 = false;
    private boolean e2 = false;
    private boolean e3 = false;
    private int pop1 = 0;
    private int pop2 = 0;
    private int pop3 = 0;

    private final double gravedad = 0.28;
    private final double flotacion = 1.55;
    private double cx = 472;
    private double cy = 322;
    private double vx;
    private double vy;
    private double angulo;
    private double velAng;
    private double len;
    private double lenArana;
    private double lenAranaInicial;

    private final int inicioX = 472;
    private final int inicioY = 322;
    private final int ulX = 345;
    private final int ulY = 210;
    private final int urX = 615;
    private final int urY = 210;
    private final int llX = 345;
    private final int llY = 450;
    private final int lrX = 610;
    private final int lrY = 390;
    private final int pico1X = 472;
    private final int pico1Y = 274;
    private final int pico2X = 472;
    private final int pico2Y = 370;
    private final int picoL = 32;
    private final int s1x = 600;
    private final int s1y = 322;
    private final int s2x = 548;
    private final int s2y = 186;
    private final int s3x = 368;
    private final int s3y = 322;
    private final int bubX = 635;
    private final int bubY = 475;
    private final int aranaX = 468;
    private final int aranaY = 150;
    private final int bocaX = 400;
    private final int bocaY = 500;

    private final ArrayList<Point> trazo = new ArrayList<>();
    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);
    private final Image fondoImg;
    private final Timer timer;

    public Nivel5(String user) {
        this.user = user;
        Sonido.fondoNivel(user, 5);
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
                if (enBurbuja && Math.hypot(e.getX() - cx, e.getY() - cy) <= 36) {
                    reventarBurbuja();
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
                if (enBurbuja && Math.hypot(e.getX() - cx, e.getY() - cy) <= 34) {
                    reventarBurbuja();
                }
                fondo.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!arrastrando) {
                    return;
                }
                arrastrando = false;
                trazo.add(e.getPoint());
                cortar();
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
        return "nivel5";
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
            Mensajes.poner(Idioma.t("Juego completado", "Game completed"));
        }
    }

    private void deshacerJugada() {
        String j = deshacer();
        if (j.isEmpty() || terminado || listo) {
            return;
        }
        if ("ul".equals(j)) {
            ul = true;
        }
        if ("ll".equals(j)) {
            ll = true;
        }
        if ("ur".equals(j)) {
            ur = true;
        }
        if ("lr".equals(j)) {
            lr = true;
        }
        if ("arana".equals(j)) {
            enArana = true;
            libre = false;
        }
        if (ul && ll && ur && lr && !enBurbuja && !enArana) {
            rebote = false;
            reboteRegreso = false;
            colgado = false;
            soloAbajo = false;
            libre = false;
            vx = 0;
            vy = 0;
            cx = inicioX;
            cy = inicioY;
        }
    }

    private void resetearRonda() {
        ul = true;
        ll = true;
        ur = true;
        lr = true;
        rebote = false;
        reboteRegreso = false;
        colgado = false;
        soloAbajo = false;
        enBurbuja = false;
        enArana = false;
        libre = false;
        listo = false;
        e1 = false;
        e2 = false;
        e3 = false;
        pop1 = 0;
        pop2 = 0;
        pop3 = 0;
        vx = 0;
        vy = 0;
        velAng = 0;
        lenArana = 0;
        lenAranaInicial = 0;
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

    private void reventarBurbuja() {
        if (!enBurbuja) {
            return;
        }
        Eventos.choque("burbuja", cx, cy, cx, cy, 40);
        enBurbuja = false;
        libre = true;
        vy = Math.max(0.5, gravedad);
    }

    private void cortar() {
        boolean cortoUl = ul && Cuerda.cortar(ulX, ulY, cx, cy, trazo);
        boolean cortoLl = ll && Cuerda.cortar(llX, llY, cx, cy, trazo);
        boolean cortoUr = ur && Cuerda.cortar(urX, urY, cx, cy, trazo);
        boolean cortoLr = lr && Cuerda.cortar(lrX, lrY, cx, cy, trazo);

        if (cortoUl) {
            anotar("ul");
            ul = false;
        }
        if (cortoLl) {
            anotar("ll");
            ll = false;
        }
        if (cortoUr) {
            anotar("ur");
            ur = false;
        }
        if (cortoLr) {
            anotar("lr");
            lr = false;
        }
        if (cortoUl || cortoLl || cortoUr || cortoLr) {
            Eventos.poner("corte");
        }
        if (enArana && Cuerda.cortar(aranaX, aranaY, cx, cy, trazo)) {
            anotar("arana");
            Eventos.poner("corte");
            enArana = false;
            enBurbuja = false;
            libre = true;
            vx = -2.0;
            vy = Math.max(1.0, vy);
            return;
        }

        if (enBurbuja && tocaBurbuja()) {
            reventarBurbuja();
            return;
        }

        if (enBurbuja && !lr && !ur && !ul && !ll) {
            soloAbajo = false;
            libre = false;
            vy = -flotacion;
            return;
        }

        int activas = (ul ? 1 : 0) + (ll ? 1 : 0) + (ur ? 1 : 0) + (lr ? 1 : 0);

        if (activas == 0 && !enBurbuja && !enArana) {
            rebote = false;
            reboteRegreso = false;
            colgado = false;
            soloAbajo = false;
            libre = true;
            vy = Math.max(vy, gravedad);
            return;
        }

        if (activas == 1 && !enBurbuja && !enArana && !libre) {
            rebote = false;
            reboteRegreso = false;
            colgado = false;
            soloAbajo = true;
            int px = ul ? ulX : (ll ? llX : (ur ? urX : lrX));
            int py = ul ? ulY : (ll ? llY : (ur ? urY : lrY));
            len = Math.max(30, Math.hypot(cx - px, cy - py));
            angulo = Math.atan2(cx - px, cy - py);
            velAng = (vx * Math.cos(angulo) - vy * Math.sin(angulo)) / len;
            return;
        }

        if (activas == 3 && !enBurbuja && !enArana && !libre) {
            colgado = true;
            vy = Math.max(vy + gravedad * 1.4, 1.2);
            double sumX = (ul ? ulX : 0) + (ll ? llX : 0) + (ur ? urX : 0) + (lr ? lrX : 0);
            vx += ((sumX / 3.0) - cx) * 0.018;
            return;
        }

        if (activas >= 2 && !enBurbuja && !enArana && !libre) {
            if (!ul && !ll && ur && lr) {
                rebote = true;
                reboteRegreso = false;
                colgado = false;
                soloAbajo = false;
                vx = 3.2;
                vy = -0.8;
            } else if (!ur && !lr && ul && ll) {
                rebote = true;
                reboteRegreso = true;
                colgado = false;
                soloAbajo = false;
                vx = -3.0;
                vy = -0.8;
            }
        }
    }

    private boolean tocaBurbuja() {
        for (Point p : trazo) {
            if (Math.hypot(p.x - cx, p.y - cy) <= 34) {
                return true;
            }
        }
        return false;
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
        if (listo) {
            if (victoria()) {
                ganar();
            }
            return;
        }

        if (rebote) {
            if (!reboteRegreso) {
                cx += vx;
                cy += vy;
                if (cx >= s1x + 12) {
                    reboteRegreso = true;
                    vx = -2.2;
                    vy = 0;
                }
            } else {
                cx += (s1x - cx) * 0.14;
                cy += (s1y - cy) * 0.14;
                if (Math.hypot(cx - s1x, cy - s1y) < 6) {
                    cx = s1x;
                    cy = s1y;
                    rebote = false;
                    reboteRegreso = false;
                    colgado = true;
                    vx = 0;
                    vy = 0;
                }
            }
        } else if (colgado) {
            int activas = (ul ? 1 : 0) + (ll ? 1 : 0) + (ur ? 1 : 0) + (lr ? 1 : 0);
            if (!ul && !ll && ur && lr) {
                cx += (s1x - cx) * 0.12;
                cy += (s1y - cy) * 0.12;
                vx = 0;
                vy = 0;
            } else if (activas == 3) {
                vy += gravedad * 0.85;
                vx *= 0.94;
                cx += vx;
                cy += vy;
                double sumY = (ul ? ulY : 0) + (ll ? llY : 0) + (ur ? urY : 0) + (lr ? lrY : 0);
                double eqY = (sumY / 3.0) + 28;
                if (cy > eqY) {
                    vy += (eqY - cy) * 0.08;
                    vy *= 0.85;
                }
            } else {
                vy += gravedad * 0.5;
                cx += vx;
                cy += vy;
            }
        } else if (enBurbuja) {
            vy = -flotacion;
            cy += vy;
            if (!lr && !ur && !ul && !ll) {
                int objX = !e2 ? s2x : aranaX;
                int objY = !e2 ? s2y : aranaY;
                double dx = objX - cx;
                double dy = objY - cy;
                double d = Math.hypot(dx, dy);
                if (d > 1) {
                    vx = (dx / d) * 1.25;
                    vy = (dy / d) * 1.25;
                    cx += vx;
                    cy += vy;
                }
                boolean cercaArana = Math.hypot(cx - aranaX, cy - aranaY) < 65
                        || (cy <= aranaY + 35 && Math.abs(cx - aranaX) < 80);
                if (cercaArana) {
                    enBurbuja = false;
                    enArana = true;
                    lenArana = Math.max(168, Math.hypot(cx - aranaX, cy - aranaY));
                    lenAranaInicial = lenArana;
                    angulo = Math.atan2(cx - aranaX, cy - aranaY);
                    velAng = 0.018;
                }
            } else if (lr) {
                double dx = cx - lrX;
                double dy = cy - lrY;
                double d = Math.hypot(dx, dy);
                if (d > len && len > 0) {
                    cx = lrX + (dx / d) * len;
                    cy = lrY + (dy / d) * len;
                }
            }
        } else if (soloAbajo) {
            int px = ul ? ulX : (ll ? llX : (ur ? urX : lrX));
            int py = ul ? ulY : (ll ? llY : (ur ? urY : lrY));
            double acel = -(gravedad / Math.max(30, len)) * Math.sin(angulo);
            velAng += acel;
            velAng *= 0.995;
            angulo += velAng;
            cx = px + Math.sin(angulo) * len;
            cy = py + Math.cos(angulo) * len;
            vx = Math.cos(angulo) * len * velAng;
            vy = -Math.sin(angulo) * len * velAng;
            if (Math.hypot(cx - bubX, cy - bubY) < 52) {
                Eventos.choque("burbuja", cx, cy, bubX, bubY, 52);
                soloAbajo = false;
                enBurbuja = true;
            }
        } else if (enArana) {
            lenArana = Math.max(65, lenArana - 0.035);
            double acel = -(gravedad / Math.max(60, lenArana)) * Math.sin(angulo) * 0.55;
            velAng += acel;
            velAng *= 0.994;
            if (Math.abs(velAng) < 0.01 && Math.abs(angulo) > 0.12) {
                velAng = -Math.signum(angulo) * 0.016;
            }
            angulo += velAng;
            cx = aranaX + Math.sin(angulo) * lenArana;
            cy = aranaY + Math.cos(angulo) * lenArana;
            vx = Math.cos(angulo) * lenArana * velAng;
            vy = -Math.sin(angulo) * lenArana * velAng;
        } else if (libre) {
            vy += gravedad;
            if (e3) {
                vx += (bocaX - cx) * 0.02;
            }
            cx += vx;
            cy += vy;
            if (!e2 && Math.hypot(cx - bubX, cy - bubY) < 52) {
                Eventos.choque("burbuja", cx, cy, bubX, bubY, 52);
                libre = false;
                enBurbuja = true;
            }
        } else if (ul && ll && ur && lr) {
            cx = inicioX;
            cy = inicioY;
        }

        if (!e1 && Math.hypot(cx - s1x, cy - s1y) < 42) {
            e1 = true;
            pop1 = 22;
            Eventos.choque("estrella", cx, cy, s1x, s1y, 42);
        }
        if (!e2 && Math.hypot(cx - s2x, cy - s2y) < 44) {
            e2 = true;
            pop2 = 22;
            Eventos.choque("estrella", cx, cy, s2x, s2y, 44);
        }
        if (!e3 && libre && Math.hypot(cx - s3x, cy - s3y) < 52) {
            e3 = true;
            pop3 = 22;
            Eventos.choque("estrella", cx, cy, s3x, s3y, 52);
        }
        if (!rebote && !enBurbuja && (tocaPico(pico1X, pico1Y, picoL) || tocaPico(pico2X, pico2Y, picoL))) {
            if (tocaPico(pico1X, pico1Y, picoL)) {
                Eventos.choque("pico", cx, cy, pico1X, pico1Y, picoL / 2.0 + 16);
            }
            if (tocaPico(pico2X, pico2Y, picoL)) {
                Eventos.choque("pico", cx, cy, pico2X, pico2Y, picoL / 2.0 + 16);
            }
            fallar();
            return;
        }
        if (libre && cy > bocaY - 12 && cy < bocaY + 60 && cx > bocaX - 80 && cx < bocaX + 80 && vy > 0) {
            if (e1 && e2 && e3) {
                listo = true;
            } else {
                JOptionPane.showMessageDialog(this, Idioma.faltanEstrellas());
                fallar();
            }
            return;
        }
        if (libre && (cy > 690 || cy < 10)) {
            fallar();
        }
    }

    public void dibujar(Graphics2D g2) {
        g2.setColor(new Color(255, 255, 255, 190));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{7f, 6f}, 0));
        g2.drawOval(aranaX - 70, aranaY - 52, 150, 150);

        picos(g2, pico1X, pico1Y, picoL);
        picos(g2, pico2X, pico2Y, picoL);
        pintar(new Pincho(pico1X, pico1Y, 18), g2);
        pintar(new Pincho(pico2X, pico2Y, 18), g2);

        g2.setColor(new Color(90, 50, 30));
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (ul) {
            g2.drawLine(ulX, ulY, (int) cx, (int) cy);
        }
        if (ll) {
            g2.drawLine(llX, llY, (int) cx, (int) cy);
        }
        if (ur) {
            g2.drawLine(urX, urY, (int) cx, (int) cy);
        }
        if (lr && !libre && !enArana) {
            g2.drawLine(lrX, lrY, (int) cx, (int) cy);
        }
        if (enArana) {
            g2.drawLine(aranaX, aranaY, (int) cx, (int) cy);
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

        pin(g2, ulX, ulY);
        pin(g2, urX, urY);
        pin(g2, llX, llY);
        pin(g2, lrX, lrY);

        mostrar(g2, s1x, s1y, e1, pop1);
        mostrar(g2, s2x, s2y, e2, pop2);
        mostrar(g2, s3x, s3y, e3, pop3);

        if (!enBurbuja && !enArana && !libre) {
            burbuja(g2, bubX, bubY);
        }
        if (enBurbuja) {
            burbuja(g2, (int) cx, (int) cy);
        }

        int sx = aranaX;
        int sy = aranaY;
        if (enArana && lenAranaInicial > 1) {
            double recogido = Math.max(0.0, Math.min(0.65, 1.0 - (lenArana / lenAranaInicial)));
            sx = (int) (aranaX + (cx - aranaX) * recogido);
            sy = (int) (aranaY + (cy - aranaY) * recogido);
        }
        arana(g2, sx, sy, enArana);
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
        g2.drawString(Idioma.nivel() + ": 5", 48, 470);
        g2.drawString(Idioma.puntaje() + ": " + puntajeActual, 48, 496);
        g2.drawString(Idioma.estrella() + " " + tomadas + "/3", 48, 522);
        g2.drawString(Idioma.vidas() + ": " + vidas, 48, 548);
        g2.drawString(Idioma.tiempo() + ": " + hora(), 48, 574);
    }

    private void picos(Graphics2D g2, int x, int y, int largo) {
        g2.setColor(new Color(120, 78, 42));
        g2.fillRoundRect(x - largo / 2, y - 2, largo, 4, 2, 2);
        g2.setColor(new Color(70, 45, 25));
        g2.drawRoundRect(x - largo / 2, y - 2, largo, 4, 2, 2);
        g2.setColor(new Color(40, 145, 220));
        int n = 3;
        for (int i = 0; i < n; i++) {
            int px = x - largo / 2 + 6 + i * 10;
            g2.fillPolygon(new int[]{px - 2, px, px + 2}, new int[]{y - 2, y - 7, y - 2}, 3);
            g2.fillPolygon(new int[]{px - 2, px, px + 2}, new int[]{y + 2, y + 7, y + 2}, 3);
        }
    }

    private boolean tocaPico(int x, int y, int largo) {
        double dx = Math.max(0, Math.abs(cx - x) - largo / 2.0);
        double dy = Math.abs(cy - y);
        return Math.hypot(dx, dy) < 12;
    }

    private void arana(Graphics2D g2, int x, int y, boolean agarrando) {
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2.2f));
        int jalon = agarrando ? (int) (4 * Math.sin(marco * 0.35)) : 0;
        for (int i = 0; i < 4; i++) {
            int a = -16 + i * 12;
            int offsetPatas = (i >= 2 && agarrando) ? jalon : 0;
            g2.drawLine(x - 8, y + 2, x - 22, y + a + offsetPatas);
            g2.drawLine(x + 8, y + 2, x + 22, y + a + offsetPatas);
        }
        g2.fillOval(x - 14, y - 12, 28, 24);
        g2.setColor(Color.WHITE);
        g2.fillOval(x - 7, y - 5, 6, 7);
        g2.fillOval(x + 2, y - 5, 6, 7);
        g2.setColor(Color.BLACK);
        g2.fillOval(x - 5, y - 3, 3, 3);
        g2.fillOval(x + 4, y - 3, 3, 3);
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

    private void pin(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(70, 160, 230));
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
        g2.setColor(new Color(170, 220, 255, 140));
        g2.fillOval(x - 28, y - 28, 56, 56);
        g2.setColor(new Color(230, 250, 255, 220));
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(x - 28, y - 28, 56, 56);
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
            Datos.ganar(user, 5, p, tomadas, seg);
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this,
                        Idioma.t("Juego completado", "Game completed") + "\n"
                        + Idioma.puntaje() + ": " + p + "\n"
                        + Idioma.estrellas() + ": " + tomadas + "\n"
                        + Idioma.tiempo() + ": " + tiempo + "\n"
                        + Idioma.t("Cortes: ", "Cuts: ") + cortes + "\n"
                        + Idioma.t("Tu puntaje ya está en el ranking", "Your score is now on the ranking"));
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