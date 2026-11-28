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
  }
