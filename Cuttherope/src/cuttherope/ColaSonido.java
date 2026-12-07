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

public class ColaSonido {

    private static final Queue<String> cola = new LinkedList<>();
    private static volatile boolean vivo = true;
    private static volatile boolean pausado = false;
    private static final Thread hilo;

    static {
        hilo = new Thread(() -> {
            while (vivo) {
                String nombre = null;
                synchronized (cola) {
                    while (vivo && (pausado || cola.isEmpty())) {
                        try {
                            cola.wait();
                        } catch (InterruptedException ex) {
                            return;
                        }
                    }
                    if (!vivo || cola.isEmpty()) {
                        continue;
                    }
                    nombre = cola.poll();
                }
                if (nombre != null) {
                    Sonido.reproducir(nombre);
                    try {
                        Thread.sleep(Sonido.duracion(nombre));
                    } catch (InterruptedException ex) {
                        return;
                    }
                }
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    public static void poner(String nombre) {
        if (nombre == null) {
            return;
        }
        synchronized (cola) {
            cola.add(nombre);
            cola.notifyAll();
        }
    }

    public static void pausar(boolean p) {
        pausado = p;
        synchronized (cola) {
            cola.notifyAll();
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