/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.awt.Graphics2D;

public abstract class Elemento {

    protected int x;
    protected int y;
    protected boolean visible = true;

    public Elemento(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public abstract void dibujar(Graphics2D g);

    public void mostrar() {
        visible = true;
    }

    public void ocultar() {
        visible = false;
    }

    public void liberar() {
        visible = false;
    }
}