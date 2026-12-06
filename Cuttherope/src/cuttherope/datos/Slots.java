/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope.datos;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.PrintWriter;

public class Slots {

    public static final int MAX = 3;
    public static int activa = 1;

    public static void usar(int n) {
        if (n < 1) {
            n = 1;
        }
        if (n > MAX) {
            n = MAX;
        }
        activa = n;
        Datos.ranura = n;
    }

    public static boolean hay(String user, int n) {
        return archivo(user, n).exists();
    }

    public static Mapa leer(String user, int n) {
        Mapa m = new Mapa();
        if (m.puntos == null) {
            m.puntos = new int[5];
        }
        if (m.estrellas == null) {
            m.estrellas = new int[5];
        }
        File f = archivo(user, n);
        if (!f.exists()) {
            return m;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String lp = br.readLine();
            String le = br.readLine();
            partir(lp, m.puntos);
            partir(le, m.estrellas);
        } catch (Exception ex) {
        }
        return m;
    }

    public static void nueva(String user) {
        Mapa m = new Mapa();
        m.puntos = new int[5];
        m.estrellas = new int[5];
        escribir(user, activa, m);
    }

    public static void borrar(String user) {
        archivo(user, activa).delete();
    }

    public static void anotar(String user, int nivel, int puntos, int estrellas, int segundos) {
        int n = activa;
        Mapa m = leer(user, n);
        int i = nivel - 1;
        if (i < 0 || i > 4) {
            return;
        }
        if (puntos > m.puntos[i]) {
            m.puntos[i] = puntos;
        }
        if (estrellas > m.estrellas[i]) {
            m.estrellas[i] = estrellas;
        }
        escribir(user, n, m);
    }

    private static void escribir(String user, int n, Mapa m) {
        try (PrintWriter pw = new PrintWriter(archivo(user, n))) {
            pw.println(linea(m.puntos));
            pw.println(linea(m.estrellas));
        } catch (Exception ex) {
        }
    }

    private static File archivo(String user, int n) {
        File dir = new File("usuarios", user);
        dir.mkdirs();
        return new File(dir, "slot" + n + ".txt");
    }

    private static void partir(String linea, int[] dst) {
        if (linea == null) {
            return;
        }
        String[] p = linea.split(",");
        for (int i = 0; i < dst.length && i < p.length; i++) {
            try {
                dst[i] = Integer.parseInt(p[i].trim());
            } catch (Exception ex) {
                dst[i] = 0;
            }
        }
    }

    private static String linea(int[] v) {
        String s = "";
        for (int i = 0; i < v.length; i++) {
            if (i > 0) {
                s += ",";
            }
            s += v[i];
        }
        return s;
    }
}