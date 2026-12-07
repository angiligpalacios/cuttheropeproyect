/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope.datos;

/**
 *
 * @author ANGILI PALACIOS
 */
import cuttherope.Archivos;
import cuttherope.excepciones.ArchivoDanado;
import cuttherope.excepciones.UsuarioExiste;
import java.io.*;
import java.security.MessageDigest;
import java.time.LocalDateTime;

public class Datos {
    public static final int MAX = 3;
    public static int ranura = 1;

    public static void usar(int n) {
        if (n < 1) {
            n = 1;
        }
        if (n > MAX) {
            n = MAX;
        }
        ranura = n;
    }

    public static boolean existe(String user) {
        return new File("datos/" + user + "/perfil.dat").isFile();
    }

    public static boolean correcta(String user, String pass) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("datos/" + user + "/perfil.dat"))) {
            Perfil p = (Perfil) in.readObject();
            return p.contrasena.equals(proteger(pass));
        } catch (Exception ex) {
            return false;
        }
    }

    public static void crear(String user, String nombre, String pass) throws UsuarioExiste, ArchivoDanado {
        if (existe(user)) {
            throw new UsuarioExiste();
        }

        File carpeta = new File("datos/" + user);
        File partidas = new File(carpeta, "partidas");
        if (!carpeta.mkdirs() && !carpeta.isDirectory()) {
            throw new ArchivoDanado();
        }
        partidas.mkdirs();

        try {
            String ahora = LocalDateTime.now().toString();
            Perfil perfil = new Perfil();
            perfil.usuario = user;
            perfil.nombre = nombre;
            perfil.contrasena = proteger(pass);
            perfil.fechaRegistro = ahora;
            perfil.ultimaSesion = ahora;
            perfil.avatar = "1";

            guardar(new File(carpeta, "perfil.dat"), perfil);
            guardar(new File(carpeta, "preferencias.dat"), new Preferencia());
            guardar(new File(carpeta, "estadisticas.dat"), new Estadisticas());
        } catch (Exception ex) {
            throw new ArchivoDanado();
        }
    }

    public static Perfil leer(String user) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("datos/" + user + "/perfil.dat"))) {
            return (Perfil) in.readObject();
        } catch (Exception ex) {
            return null;
        }
    }

    public static Preferencia leerPref(String user) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("datos/" + user + "/preferencias.dat"))) {
            return (Preferencia) in.readObject();
        } catch (Exception ex) {
            return new Preferencia();
        }
    }

    public static void guardarPref(String user, Preferencia pref) {
        try {
            guardar(new File("datos/" + user + "/preferencias.dat"), pref);
        } catch (Exception ex) {
        }
    }

    public static void guardarNombre(String user, String nombre) {
        Perfil p = leer(user);
        if (p == null) {
            return;
        }
        p.nombre = nombre;
        try {
            guardar(new File("datos/" + user + "/perfil.dat"), p);
        } catch (Exception ex) {
        }
    }

    public static void guardarAvatar(String user, String avatar) {
        Perfil p = leer(user);
        if (p != null) {
            p.avatar = avatar;
            try {
                guardar(new File("datos/" + user + "/perfil.dat"), p);
            } catch (Exception ex) {
            }
        }
        Preferencia pref = leerPref(user);
        pref.avatar = avatar;
        guardarPref(user, pref);
    }

    public static void cambiarClave(String user, String nueva) throws ArchivoDanado {
        try {
            Perfil p = leer(user);
            if (p == null) {
                throw new ArchivoDanado();
            }
            p.contrasena = proteger(nueva);
            guardar(new File("datos/" + user + "/perfil.dat"), p);
        } catch (ArchivoDanado ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ArchivoDanado();
        }
    }

    private static void guardar(File archivo, Object dato) throws Exception {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(archivo))) {
            out.writeObject(dato);
        }
    }

    public static void sesion(String user) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("datos/" + user + "/perfil.dat"))) {
            Perfil p = (Perfil) in.readObject();
            p.ultimaSesion = LocalDateTime.now().toString();
            guardar(new File("datos/" + user + "/perfil.dat"), p);
        } catch (Exception ex) {
        }
    }

    private static String proteger(String pass) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] b = md.digest(pass.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte x : b) {
            sb.append(String.format("%02x", x));
        }
        return sb.toString();
    }

    public static Estadisticas leerEst(String user) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("datos/" + user + "/estadisticas.dat"))) {
            return (Estadisticas) in.readObject();
        } catch (Exception ex) {
            return new Estadisticas();
        }
    }

    public static java.util.ArrayList<Partida> historial(String user) {
        java.util.ArrayList<Partida> lista = new java.util.ArrayList<>();
        File archivo = new File("datos/" + user + "/historial.dat");
        if (!archivo.isFile()) {
            return lista;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(archivo))) {
            Object dato = in.readObject();
            if (dato instanceof java.util.ArrayList) {
                for (Object x : (java.util.ArrayList<?>) dato) {
                    if (x instanceof Partida) {
                        lista.add((Partida) x);
                    }
                }
            }
        } catch (Exception ex) {
        }
        return lista;
    }

    public static java.util.ArrayList<String[]> mejores() {
        java.util.ArrayList<String[]> lista = new java.util.ArrayList<>();
        java.util.ArrayList<File> perfiles = new java.util.ArrayList<>();
        Archivos.buscar(new File("datos"), "perfil.dat", perfiles);
        for (File perfil : perfiles) {
            File c = perfil.getParentFile();
            if (c == null) {
                continue;
            }
            Estadisticas e = leerEst(c.getName());
            lista.add(new String[]{c.getName(), String.valueOf(e.puntaje)});
        }
        lista.removeIf(fila -> fila == null || fila.length < 2 || !esNumero(fila[1]));
        lista.sort((a, b) -> Double.compare(numero(b[1]), numero(a[1])));
        return lista;
    }

    private static boolean esNumero(String s) {
        if (s == null) {
            return false;
        }
        try {
            Double.parseDouble(s.trim());
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    private static double numero(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception ex) {
            return 0;
        }
    }

    public static boolean ocupada(String user, int n) {
        return archivoPartida(user, n, true).isFile() || archivoMapa(user, n, true).isFile();
    }

    public static boolean hayPartida(String user) {
        return ocupada(user, ranura);
    }

    public static void nueva(String user) throws ArchivoDanado {
        Partida p = new Partida();
        p.usuario = user;
        p.nivel = 1;
        p.puntos = 0;
        p.estrellas = 0;
        try {
            guardar(archivoPartida(user, ranura, false), p);
            guardar(archivoMapa(user, ranura, false), new Mapa());
        } catch (Exception ex) {
            throw new ArchivoDanado();
        }
    }

    public static void ganar(String user, int nivel, int puntos, int estrellas, int segundos) {
        Mapa m = leerMapa(user);
        int i = nivel - 1;
        if (i >= 0 && i < 5) {
            m.puntos[i] = puntos;
            m.estrellas[i] = estrellas;
        }
        try {
            guardar(archivoMapa(user, ranura, false), m);
        } catch (Exception ex) {
        }

        Estadisticas est = leerEst(user);
        est.partidas++;
        if (est.niveles < nivel) {
            est.niveles = nivel;
        }
        est.tiempo += segundos;
        est.puntaje += puntos;
        try {
            guardar(new File("datos/" + user + "/estadisticas.dat"), est);
        } catch (Exception ex) {
        }

        Partida juego = leerJuego(user);
        if (juego == null) {
            juego = new Partida();
        }
        juego.usuario = user;
        juego.nivel = Math.min(5, nivel + 1);
        juego.puntos = puntos;
        juego.estrellas = estrellas;
        try {
            guardar(archivoPartida(user, ranura, false), juego);
        } catch (Exception ex) {
        }

        java.util.ArrayList<Partida> lista = historial(user);
        Partida h = new Partida();
        h.usuario = user;
        h.puntos = puntos;
        h.nivel = nivel;
        h.estrellas = estrellas;
        lista.add(h);
        try {
            guardar(new File("datos/" + user + "/historial.dat"), lista);
        } catch (Exception ex) {
        }
    }

    public static Mapa mapaDe(String user, int n) {
        return leerMapaN(user, n);
    }

    public static Mapa leerMapa(String user) {
        return leerMapaN(user, ranura);
    }

    private static Mapa leerMapaN(String user, int n) {
        File archivo = archivoMapa(user, n, true);
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(archivo))) {
            Mapa m = (Mapa) in.readObject();
            if (m.puntos == null || m.puntos.length < 5) {
                m.puntos = new int[5];
            }
            if (m.estrellas == null || m.estrellas.length < 5) {
                m.estrellas = new int[5];
            }
            return m;
        } catch (Exception ex) {
            return new Mapa();
        }
    }

    public static int estrellasDe(int puntos) {
        if (puntos >= 3) {
            return 3;
        }
        if (puntos >= 2) {
            return 2;
        }
        if (puntos >= 1) {
            return 1;
        }
        return 0;
    }

    public static Partida leerJuego(String user) {
        File archivo = archivoPartida(user, ranura, true);
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(archivo))) {
            return (Partida) in.readObject();
        } catch (Exception ex) {
            return null;
        }
    }

    public static void borrarJuego(String user) {
        archivoPartida(user, ranura, false).delete();
        archivoMapa(user, ranura, false).delete();
        if (ranura == 1) {
            new File("datos/" + user + "/partida.dat").delete();
            new File("datos/" + user + "/mapa.dat").delete();
        }
    }

    private static File archivoPartida(String user, int n, boolean leer) {
        File dir = new File("datos/" + user + "/partidas");
        dir.mkdirs();
        File nuevo = new File(dir, "partida" + n + ".dat");
        if (leer && !nuevo.isFile() && n == 1) {
            File viejo = new File("datos/" + user + "/partida.dat");
            if (viejo.isFile()) {
                return viejo;
            }
        }
        return nuevo;
    }

    private static File archivoMapa(String user, int n, boolean leer) {
        File dir = new File("datos/" + user + "/partidas");
        dir.mkdirs();
        File nuevo = new File(dir, "mapa" + n + ".dat");
        if (leer && !nuevo.isFile() && n == 1) {
            File viejo = new File("datos/" + user + "/mapa.dat");
            if (viejo.isFile()) {
                return viejo;
            }
        }
        return nuevo;
    }
}