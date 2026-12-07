/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.util.ArrayDeque;

public class Historial {

    private static final ArrayDeque<String> cortes = new ArrayDeque<>();

    public static synchronized void anotar(String nombre) {
        cortes.push(nombre);
    }

    public static synchronized void quitar() {
        if (!cortes.isEmpty()) {
            cortes.pop();
        }
    }

    public static synchronized void limpiar() {
        cortes.clear();
    }

    public static synchronized String resumen() {
        if (cortes.isEmpty()) {
            return Idioma.t("Sin cortes", "No cuts");
        }
        StringBuilder sb = new StringBuilder();
        int n = 1;
        for (String c : cortes) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(n).append(":").append(c);
            n++;
        }
        return sb.toString();
    }
}