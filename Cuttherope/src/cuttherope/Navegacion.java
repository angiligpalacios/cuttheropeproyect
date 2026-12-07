/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.util.Stack;

public class Navegacion {

    private static final Stack<String> pila = new Stack<>();

    public static void ir(Pantalla desde, Pantalla hacia) {
        pila.push(hacia.nombrePantalla());
        if (desde != null) {
            desde.liberar();
        }
    }

    public static boolean hayAtras() {
        return !pila.isEmpty();
    }

    public static void regresar(Pantalla desde, String user) {
        if (!pila.isEmpty()) {
            pila.pop();
        }
        String destino = pila.isEmpty() ? "login" : pila.peek();
        if (desde != null) {
            desde.liberar();
        }
        crear(destino, user);
    }

    public static void salirAlInicio(Pantalla desde) {
        pila.clear();
        if (desde != null) {
            desde.liberar();
        }
        new Login();
    }

    private static void crear(String destino, String user) {
        if ("menu".equals(destino)) {
            new Menu(user);
            return;
        }
        if ("jugar".equals(destino)) {
            new Jugar(user);
            return;
        }
        if ("niveles".equals(destino)) {
            new Niveles(user);
            return;
        }
        if ("config".equals(destino)) {
            new Configuracion(user);
            return;
        }
        if ("estadistica".equals(destino)) {
            new Estadistica(user);
            return;
        }
        if ("registro".equals(destino)) {
            new Registro();
            return;
        }
        if ("nivel1".equals(destino)) {
            new Nivel1(user);
            return;
        }
        if ("nivel2".equals(destino)) {
            new Nivel2(user);
            return;
        }
        if ("nivel3".equals(destino)) {
            new Nivel3(user);
            return;
        }
        if ("nivel4".equals(destino)) {
            new Nivel4(user);
            return;
        }
        if ("nivel5".equals(destino)) {
            new Nivel5(user);
            return;
        }
        new Login();
    }
}