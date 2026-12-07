/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public class Dulce extends Elemento {

    public Dulce(int x, int y) {
        super(x, y);
    }

    @Override
    public void dibujar(Graphics2D g) {
        if (!visible) {
            return;
        }
        g.setColor(new Color(210, 30, 40));
        g.fillOval(x - 20, y - 20, 40, 40);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(4f));
        g.drawArc(x - 12, y - 12, 24, 24, 30, 140);
        g.drawArc(x - 12, y - 12, 24, 24, 210, 140);
        g.setColor(new Color(255, 190, 40));
        g.fillOval(x - 5, y - 5, 10, 10);
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(2f));
        g.drawOval(x - 20, y - 20, 40, 40);
    }
}