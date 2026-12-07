/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
public class Reloj {

    private static Thread hilo;
    private static volatile boolean vivo;
    private static volatile boolean pausado;
    private static volatile int segundos;
    private static volatile boolean aviso;
    private static int gen;
    private static int limite = 180;

    public static synchronized void iniciar(int max) {
        detener();
        limite = max;
        segundos = 0;
        aviso = false;
        pausado = false;
        vivo = true;
        int g = ++gen;
        hilo = new Thread(() -> correr(g));
        hilo.setDaemon(true);
        hilo.start();
    }

    public static int segundos() {
        return segundos;
    }

    public static void pausar(boolean p) {
        pausado = p;
    }

    public static synchronized void detener() {
        vivo = false;
        gen++;
        Thread t = hilo;
        hilo = null;
        if (t != null) {
            t.interrupt();
        }
    }

    private static void correr(int g) {
        while (vivo && g == gen) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                return;
            }
            if (!vivo || g != gen || pausado) {
                continue;
            }
            segundos++;
            if (!aviso && segundos >= limite) {
                aviso = true;
                Eventos.poner("tiempo");
            }
        }
    }
}