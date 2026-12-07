/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.awt.Point;
import java.util.List;

public class Cuerda {

    public static class Tramo {
        public double x;
        public double y;
        public boolean vivo = true;
        public Tramo sig;
    }

    public static boolean cortar(double x1, double y1, double x2, double y2, List<Point> trazo) {
        int n = 8;
        Tramo cabeza = armar(x1, y1, x2, y2, n);
        Tramo golpe = ubicar(cabeza, trazo);
        if (golpe == null) {
            return false;
        }
        propagar(golpe);
        return conectados(cabeza) < n;
    }

    public static int conectados(Tramo t) {
        if (t == null || !t.vivo) {
            return 0;
        }
        return 1 + conectados(t.sig);
    }

    public static void propagar(Tramo t) {
        if (t == null) {
            return;
        }
        t.vivo = false;
        propagar(t.sig);
    }

    private static Tramo armar(double x1, double y1, double x2, double y2, int n) {
        Tramo cabeza = null;
        Tramo ant = null;
        for (int i = 0; i <= n; i++) {
            Tramo t = new Tramo();
            double p = i / (double) n;
            t.x = x1 + (x2 - x1) * p;
            t.y = y1 + (y2 - y1) * p;
            if (cabeza == null) {
                cabeza = t;
            } else {
                ant.sig = t;
            }
            ant = t;
        }
        return cabeza;
    }

    private static Tramo ubicar(Tramo t, List<Point> trazo) {
        if (t == null || t.sig == null) {
            return null;
        }
        if (cruzaTramo(t, trazo)) {
            return t;
        }
        return ubicar(t.sig, trazo);
    }

    private static boolean cruzaTramo(Tramo t, List<Point> trazo) {
        if (trazo == null) {
            return false;
        }
        for (int i = 1; i < trazo.size(); i++) {
            Point a = trazo.get(i - 1);
            Point b = trazo.get(i);
            if (cruza(a.x, a.y, b.x, b.y, t.x, t.y, t.sig.x, t.sig.y)
                    || distancia(b.x, b.y, t.x, t.y, t.sig.x, t.sig.y) <= 14) {
                return true;
            }
        }
        return false;
    }

    private static boolean cruza(double x1, double y1, double x2, double y2, double x3, double y3, double x4, double y4) {
        double d1 = (x4 - x3) * (y1 - y3) - (y4 - y3) * (x1 - x3);
        double d2 = (x4 - x3) * (y2 - y3) - (y4 - y3) * (x2 - x3);
        double d3 = (x2 - x1) * (y3 - y1) - (y2 - y1) * (x3 - x1);
        double d4 = (x2 - x1) * (y4 - y1) - (y2 - y1) * (x4 - x1);
        return ((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0)) && ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0));
    }

    private static double distancia(double x, double y, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double l2 = dx * dx + dy * dy;
        if (l2 == 0) {
            return Math.hypot(x - x1, y - y1);
        }
        double p = ((x - x1) * dx + (y - y1) * dy) / l2;
        p = Math.max(0, Math.min(1, p));
        return Math.hypot(x - (x1 + p * dx), y - (y1 + p * dy));
    }
}