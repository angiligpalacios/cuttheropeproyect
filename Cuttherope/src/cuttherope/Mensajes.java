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

public class Mensajes {

    private static final Queue<String> cola = new LinkedList<>();
    private static String mostrando = "";
    private static long hasta = 0;

    public static synchronized void poner(String texto) {
        if (texto != null && !texto.isEmpty()) {
            cola.offer(texto);
        }
    }

    public static synchronized String actual() {
        long ahora = System.currentTimeMillis();
        if (ahora > hasta) {
            mostrando = cola.isEmpty() ? "" : cola.poll();
            hasta = mostrando.isEmpty() ? ahora : ahora + 1600;
        }
        return mostrando;
    }
}