/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope.datos;

/**
 *
 * @author ANGILI PALACIOS
 */
import cuttherope.excepciones.ArchivoDanado;
import cuttherope.excepciones.UsuarioExiste;
import java.io.*;
import java.security.MessageDigest;
import java.time.LocalDateTime;
public class Datos{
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
    File[] carpetas = new File("datos").listFiles();
    if (carpetas == null) {
        return lista;
    }
    for (File c : carpetas) {
        if (!c.isDirectory()) {
            continue;
        }
        Estadisticas e = leerEst(c.getName());
        lista.add(new String[]{c.getName(), String.format("%05.2f", (double) e.puntaje)});
    }
    lista.sort((a, b) -> Double.compare(Double.parseDouble(b[1]), Double.parseDouble(a[1])));
    return lista;
}
public static boolean hayPartida(String user) {
    return new File("datos/" + user + "/partida.dat").isFile();
}

public static void nueva(String user) throws ArchivoDanado {
    Partida p = new Partida();
    p.usuario = user;
    p.nivel = 1;
    p.puntos = 0;
    p.estrellas = 0;
    try {
        guardar(new File("datos/" + user + "/partida.dat"), p);
    } catch (Exception ex) {
        throw new ArchivoDanado();
    }
}

public static Partida leerJuego(String user) {
    try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("datos/" + user + "/partida.dat"))) {
        return (Partida) in.readObject();
    } catch (Exception ex) {
        return null;
    }
}

public static void borrarJuego(String user) {
    new File("datos/" + user + "/partida.dat").delete();
}
  }
