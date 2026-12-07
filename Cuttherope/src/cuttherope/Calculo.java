/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
public class Calculo {

    public static int suma(int[] v, int i) {
        if (v == null || i >= v.length) {
            return 0;
        }
        return v[i] + suma(v, i + 1);
    }

    public static int ultimo(int[] v, int i) {
        if (v == null || i < 0) {
            return 0;
        }
        if (v[i] > 0) {
            return i + 1;
        }
        return ultimo(v, i - 1);
    }

public static boolean desbloqueado(int[] puntos, int[] estrellas, int nivel) {
    if (nivel <= 0) {
        return true;
    }
    int anterior = nivel - 1;
    if (puntos == null || estrellas == null || anterior >= puntos.length) {
        return false;
    }
    boolean paso = puntos[anterior] > 0 || estrellas[anterior] > 0;
    if (!paso) {
        return false;
    }
    return desbloqueado(puntos, estrellas, anterior);
}
}