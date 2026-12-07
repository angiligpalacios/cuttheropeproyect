/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.awt.Color;
import java.awt.Graphics2D;

public class EstrellaJuego extends Elemento {

    public EstrellaJuego(int x, int y) {
        super(x, y);
    }

    @Override
    public void dibujar(Graphics2D g) {
        if (!visible) {
            return;
        }
        int r = 12;
        int[] xs = new int[10];
        int[] ys = new int[10];
        for (int i = 0; i < 10; i++) {
            double a = Math.toRadians(-90 + i * 36);
            int rad = i % 2 == 0 ? r : r / 2;
            xs[i] = x + (int) (Math.cos(a) * rad);
            ys[i] = y + (int) (Math.sin(a) * rad);
        }
        g.setColor(new Color(255, 220, 40));
        g.fillPolygon(xs, ys, 10);
    }
}