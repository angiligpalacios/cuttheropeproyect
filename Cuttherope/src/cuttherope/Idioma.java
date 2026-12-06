/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.io.*;
import java.util.HashMap;

public class Idioma {

    public static boolean ingles = false;
    private static String usuario = "";
    private static HashMap<String, Boolean> mapa = new HashMap<>();

    public static void cargar() {
        File archivo = new File("datos/idioma.dat");
        if (!archivo.exists()) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(archivo))) {
            Object dato = in.readObject();
            if (dato instanceof HashMap) {
                mapa = (HashMap<String, Boolean>) dato;
            }
            if (mapa.containsKey("")) {
                ingles = mapa.get("");
            }
        } catch (Exception ex) {
            ingles = false;
        }
    }

    public static void entrar(String user) {
        usuario = user == null ? "" : user;
        cargar();
        if (mapa.containsKey(usuario)) {
            ingles = mapa.get(usuario);
        }
    }

    public static void cambiar(boolean en) {
        ingles = en;
        mapa.put("", en);
        if (usuario != null && !usuario.isEmpty()) {
            mapa.put(usuario, en);
        }
        guardar();
    }

    public static void aplicar(String valor) {
        boolean en = valor != null && (valor.equalsIgnoreCase("ingles")
                || valor.equalsIgnoreCase("english")
                || valor.equalsIgnoreCase("en"));
        cambiar(en);
    }

    public static String t(String es, String en) {
        return ingles ? en : es;
    }

    private static void guardar() {
        try {
            new File("datos").mkdirs();
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("datos/idioma.dat"))) {
                out.writeObject(mapa);
            }
        } catch (Exception ex) {
        }
    }

    public static String pausa() { return t("Pausa.", "Pause."); }
    public static String menuPausa() { return t("MENU PAUSA", "PAUSE MENU"); }
    public static String menuPrincipal() { return t("MENU PRINCIPAL", "MAIN MENU"); }
    public static String reanudar() { return t("Reanudar", "Resume"); }
    public static String reiniciarNivel() { return t("Reiniciar Nivel", "Restart Level"); }
    public static String ajustarAudio() { return t("Ajustar Audio", "Adjust Audio"); }
    public static String guardarBtn() { return t("Guardar", "Save"); }
    public static String salirPunto() { return t("Salir.", "Exit."); }
    public static String musica() { return t("Musica", "Music"); }
    public static String efectos() { return t("Efectos", "Effects"); }
    public static String silencio() { return t("Silencio", "Mute"); }
    public static String volver() { return t("Volver", "Back"); }
    public static String partidaGuardada() { return t("Partida guardada", "Game saved"); }
    public static String nivel() { return t("Nivel", "Level"); }
    public static String puntaje() { return t("Puntaje", "Score"); }
    public static String estrella() { return t("Estrella", "Star"); }
    public static String estrellas() { return t("Estrellas", "Stars"); }
    public static String vidas() { return t("Vidas Restantes", "Lives Left"); }
    public static String tiempo() { return t("Tiempo", "Time"); }
    public static String sinVidas() { return t("Sin vidas", "No lives left"); }
    public static String faltanEstrellas() { return t("Faltan estrellas", "Missing stars"); }
    public static String nivelCompletado() { return t("Nivel completado", "Level complete"); }
    public static String arana() { return t("La araña se comió la cuerda", "The spider ate the rope"); }
    public static String jugar() { return t("Jugar.", "Play."); }
    public static String configuracion() { return t("Configuración.", "Settings."); }
    public static String estadisticas() { return t("<html><center>Estadisticas Y<br>Clasificación.</center></html>", "<html><center>Stats And<br>Ranking.</center></html>"); }
    public static String cerrarSesion() { return t("Cerrar sesión.", "Log out."); }
    public static String salirApp() { return t("Salir Aplicacion.", "Exit App."); }
    public static String usuario() { return t("Usuario", "User"); }
    public static String contrasena() { return t("Contraseña", "Password"); }
    public static String ingresar() { return t("Ingresar", "Log in"); }
    public static String crearCuenta() { return t("Crear cuenta", "Create account"); }
    public static String bienvenido() { return t("Bienvenido ", "Welcome "); }
    public static String nombre() { return t("Nombre", "Name"); }
    public static String confirmar() { return t("Confirmar", "Confirm"); }
    public static String crear() { return t("Crear", "Create"); }
    public static String cuentaCreada() { return t("Cuenta creada", "Account created"); }
    public static String req8() { return t("8 caracteres", "8 characters"); }
    public static String reqMay() { return t("Una mayúscula", "One uppercase"); }
    public static String reqMin() { return t("Una minúscula", "One lowercase"); }
    public static String reqNum() { return t("Un número", "One number"); }
    public static String reqSim() { return t("Un símbolo", "One symbol"); }
    public static String camposVacios() { return t("Debes llenar todos los campos", "Fill in all the fields"); }
    public static String usuarioNoExiste() { return t("El usuario no existe", "User does not exist"); }
    public static String claveMala() { return t("Contraseña incorrecta", "Wrong password"); }
    public static String claveInvalida() { return t("La contraseña no cumple los requisitos", "Password does not meet the requirements"); }
    public static String clavesDistintas() { return t("Las contraseñas no coinciden", "Passwords do not match"); }
    public static String usuarioEspacios() { return t("El usuario no puede tener espacios", "Username cannot contain spaces"); }
    public static String espanol() { return t("Español", "Spanish"); }
    public static String inglesTxt() { return t("Inglés", "English"); }
    public static String idioma() { return t("Idioma", "Language"); }
    public static String datos() { return t("Datos personales", "Personal data"); }
    public static String avatar() { return t("Avatar", "Avatar"); }
    public static String audio() { return t("Audio", "Audio"); }
    public static String juegoPausa() { return t("Juego en pausa", "Game paused"); }
    public static String continuar() { return t("Continuar", "Continue"); }
    public static String reiniciar() { return t("Reiniciar", "Restart"); }
    public static String salir() { return t("Salir", "Exit"); }
}