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

public class Guardado {

    private static final Queue<Runnable> cola = new LinkedList<>();
    private static volatile boolean vivo = true;
    private static final Thread hilo;

    static {
        hilo = new Thread(() -> {
            while (vivo) {
                Runnable tarea = null;
                synchronized (cola) {
                    while (vivo && cola.isEmpty()) {
                        try {
                            cola.wait();
                        } catch (InterruptedException ex) {
                            return;
                        }
                    }
                    if (!vivo || cola.isEmpty()) {
                        continue;
                    }
                    tarea = cola.poll();
                }
                if (tarea != null) {
                    try {
                        tarea.run();
                    } catch (Exception ex) {
                    }
                }
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    public static void poner(Runnable tarea) {
        if (tarea == null) {
            return;
        }
        synchronized (cola) {
            cola.add(tarea);
            cola.notify();
        }
    }

    public static void detener() {
        vivo = false;
        synchronized (cola) {
            cola.notifyAll();
        }
        try {
            hilo.join(300);
        } catch (InterruptedException ex) {
        }
    }
}