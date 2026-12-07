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

public class Pincho extends Elemento {

    private int largo;

    public Pincho(int x, int y, int largo) {
        super(x, y);
        this.largo = largo;
    }

    @Override
    public void dibujar(Graphics2D g) {
        if (!visible) {
            return;
        }
        g.setColor(new Color(120, 78, 42));
        g.fillRoundRect(x - largo / 2, y - 2, largo, 4, 2, 2);
        g.setColor(new Color(70, 45, 25));
        g.drawRoundRect(x - largo / 2, y - 2, largo, 4, 2, 2);
        g.setColor(new Color(40, 145, 220));
        for (int i = 0; i < 3; i++) {
            int px = x - largo / 2 + 6 + i * 10;
            g.fillPolygon(new int[]{px - 2, px, px + 2}, new int[]{y - 2, y - 7, y - 2}, 3);
            g.fillPolygon(new int[]{px - 2, px, px + 2}, new int[]{y + 2, y + 7, y + 2}, 3);
        }
    }
}