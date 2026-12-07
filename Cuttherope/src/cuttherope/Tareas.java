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
import java.util.Stack;

public class Tareas {

    private static final Queue<String> cola = new LinkedList<>();
    private static final Stack<String> pila = new Stack<>();
    private static final Object candado = new Object();
    private static boolean vivo = false;

    public static void iniciar() {
        synchronized (candado) {
            if (vivo) {
                return;
            }
            vivo = true;
        }
        Thread hilo = new Thread(() -> trabajar());
        hilo.setDaemon(true);
        hilo.start();
    }

    public static void poner(String accion) {
        synchronized (candado) {
            cola.offer(accion);
            candado.notifyAll();
        }
    }

    public static String ultima() {
        synchronized (candado) {
            if (pila.isEmpty()) {
                return "";
            }
            return pila.peek();
        }
    }

    private static void trabajar() {
        while (true) {
            String accion = sacar();
            if (accion == null) {
                return;
            }
            synchronized (candado) {
                pila.push(accion);
            }
        }
    }

    private static String sacar() {
        synchronized (candado) {
            while (cola.isEmpty() && vivo) {
                try {
                    candado.wait();
                } catch (InterruptedException ex) {
                    return null;
                }
            }
            if (cola.isEmpty()) {
                return null;
            }
            return cola.poll();
        }
    }
}