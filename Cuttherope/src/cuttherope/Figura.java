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

public abstract class Figura {

    protected int x;
    protected int y;
    protected int radio;

    public Figura(int x, int y, int radio) {
        this.x = x;
        this.y = y;
        this.radio = radio;
    }

    public abstract void dibujar(Graphics2D g);

    public abstract void mover();

    public final void ciclo(Graphics2D g) {
        mover();
        dibujar(g);
    }

    public boolean choca(Figura otra) {
        int dx = x - otra.x;
        int dy = y - otra.y;
        int r = radio + otra.radio;
        return dx * dx + dy * dy <= r * r;
    }

    public boolean contiene(int px, int py) {
        int dx = px - x;
        int dy = py - y;
        return dx * dx + dy * dy <= radio * radio;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}