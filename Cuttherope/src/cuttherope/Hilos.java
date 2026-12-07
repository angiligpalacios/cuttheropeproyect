/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
public class Hilos {

    public static void pausar(boolean p) {
        Reloj.pausar(p);
        Eventos.pausar(p);
        ColaSonido.pausar(p);
        Sonido.pausarMusica(p);
    }

    public static void detenerNivel() {
        Reloj.detener();
        Eventos.detener();
    }

    public static void cerrar() {
        detenerNivel();
        ColaSonido.detener();
        Guardado.detener();
        Sonido.parar();
    }
}