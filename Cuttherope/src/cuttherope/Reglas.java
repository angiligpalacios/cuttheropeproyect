/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
public class Reglas {

    public static boolean hayChoque(double cx, double cy, double ox, double oy, double r) {
        double dx = cx - ox;
        double dy = cy - oy;
        return dx * dx + dy * dy <= r * r;
    }
}