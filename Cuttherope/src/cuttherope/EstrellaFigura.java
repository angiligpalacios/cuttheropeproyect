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

public class EstrellaFigura extends Premio {

    public EstrellaFigura(int x, int y) {
        super(x, y, 18, 5);
    }

    @Override
    public int puntos() {
        if (tomado) {
            return 0;
        }
        return valor;
    }

    @Override
    public void dibujar(Graphics2D g) {
        if (tomado) {
            return;
        }
        int[] xs = new int[10];
        int[] ys = new int[10];
        for (int i = 0; i < 10; i++) {
            double a = Math.toRadians(-90 + i * 36);
            int r = i % 2 == 0 ? radio : radio / 2;
            xs[i] = x + (int) (Math.cos(a) * r);
            ys[i] = y + (int) (Math.sin(a) * r);
        }
        g.setColor(new Color(255, 220, 40));
        g.fillPolygon(xs, ys, 10);
    }
}