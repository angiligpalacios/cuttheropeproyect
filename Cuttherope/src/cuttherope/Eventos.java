/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.util.LinkedList;
import java.util.Queue;
import javax.swing.SwingUtilities;

public class Eventos {

    private static final Queue<String> cola = new LinkedList<>();
    private static Thread hilo;
    private static volatile boolean vivo;
    private static volatile boolean pausado;
    private static int gen;
    private static NivelBase nivel;

    public static synchronized void iniciar(NivelBase n) {
        detener();
        nivel = n;
        vivo = true;
        pausado = false;
        synchronized (cola) {
            cola.clear();
        }
        int g = ++gen;
        hilo = new Thread(() -> correr(g));
        hilo.setDaemon(true);
        hilo.start();
    }

    public static void poner(String evento) {
        if (evento == null) {
            return;
        }
        synchronized (cola) {
            cola.add(evento);
            cola.notifyAll();
        }
    }

    public static void choque(String tipo, double cx, double cy, double ox, double oy, double r) {
        poner(tipo + "|" + cx + "|" + cy + "|" + ox + "|" + oy + "|" + r);
    }

    public static void pausar(boolean p) {
        pausado = p;
        synchronized (cola) {
            cola.notifyAll();
        }
    }

    public static synchronized void detener() {
        vivo = false;
        gen++;
        nivel = null;
        synchronized (cola) {
            cola.notifyAll();
        }
        Thread t = hilo;
        hilo = null;
        if (t != null) {
            t.interrupt();
        }
    }

    private static void correr(int g) {
        while (vivo && g == gen) {
            String evento = null;
            synchronized (cola) {
                while (vivo && g == gen && (pausado || cola.isEmpty())) {
                    try {
                        cola.wait(200);
                    } catch (InterruptedException ex) {
                        return;
                    }
                }
                if (!vivo || g != gen || cola.isEmpty()) {
                    continue;
                }
                evento = cola.poll();
            }
            if (evento != null) {
                procesar(evento);
            }
        }
    }

    private static void procesar(String evento) {
        String tipo = evento;
        int barra = evento.indexOf('|');
        if (barra >= 0) {
            String[] p = evento.split("\\|");
            if (p.length < 6) {
                return;
            }
            tipo = p[0];
            try {
                double cx = Double.parseDouble(p[1]);
                double cy = Double.parseDouble(p[2]);
                double ox = Double.parseDouble(p[3]);
                double oy = Double.parseDouble(p[4]);
                double r = Double.parseDouble(p[5]);
                if (!Reglas.hayChoque(cx, cy, ox, oy, r)) {
                    return;
                }
            } catch (Exception ex) {
                return;
            }
        }
        if ("estrella".equals(tipo) || "burbuja".equals(tipo) || "pico".equals(tipo) || "tiempo".equals(tipo)) {
            ColaSonido.poner(tipo);
            String texto = texto(tipo);
            SwingUtilities.invokeLater(() -> Mensajes.poner(texto));
        }
        NivelBase n = nivel;
        if (n != null) {
            String t = tipo;
            SwingUtilities.invokeLater(() -> n.aplicar(t));
        }
    }

    private static String texto(String tipo) {
        if ("estrella".equals(tipo)) {
            return Idioma.t("Estrella", "Star");
        }
        if ("burbuja".equals(tipo)) {
            return Idioma.t("Burbuja", "Bubble");
        }
        if ("pico".equals(tipo)) {
            return Idioma.t("Pincho", "Spike");
        }
        return Idioma.t("Se agotó el tiempo", "Time is up");
    }
}