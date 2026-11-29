/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.awt.*;
import java.awt.geom.*;

public class AvatarDibujo {

    private static final Color[] COLORES = {
        new Color(126, 202, 22), new Color(235, 90, 165), new Color(215, 45, 45),
        new Color(245, 130, 30), new Color(55, 145, 220), new Color(150, 90, 210),
        new Color(245, 195, 35), new Color(140, 85, 40)
    };

    public static int[] partes(String s) {
        int[] r = {0, 0, 0, 0};
        if (s == null || s.isEmpty()) {
            return r;
        }
        String[] p = s.split("\\|");
        for (int i = 0; i < p.length && i < 4; i++) {
            try {
                r[i] = Integer.parseInt(p[i]);
            } catch (Exception ex) {
                r[i] = 0;
            }
        }
        return r;
    }

    public static void pintar(Graphics g, int x, int y, int tam, int color, int ropa, int gorro, int exp) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.scale(tam / 340.0, tam / 340.0);

        int cx = 150;
        int cy = 205;
        Color cuerpo = COLORES[Math.floorMod(color, COLORES.length)];
        Color contorno = cuerpo.darker().darker();
        Color sombra = cuerpo.darker();
        Stroke grueso = new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        Stroke medio = new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

        if (ropa == 2) {
            g2.setColor(new Color(110, 40, 170));
            g2.fillRoundRect(cx - 150, cy - 10, 300, 130, 40, 40);
        }

        Path2D antena = new Path2D.Double();
        antena.moveTo(cx + 5, cy - 118);
        antena.curveTo(cx - 12, cy - 155, cx - 32, cy - 155, cx - 28, cy - 172);
        antena.curveTo(cx - 24, cy - 188, cx + 6, cy - 185, cx + 6, cy - 168);
        antena.curveTo(cx + 6, cy - 154, cx - 4, cy - 142, cx + 14, cy - 118);
        antena.closePath();
        g2.setColor(cuerpo);
        g2.fill(antena);
        g2.setColor(contorno);
        g2.setStroke(grueso);
        g2.draw(antena);

        RoundRectangle2D pataIzqAtras = new RoundRectangle2D.Double(cx - 122, cy + 45, 55, 42, 28, 28);
        g2.setColor(sombra);
        g2.fill(pataIzqAtras);
        g2.setColor(contorno);
        g2.draw(pataIzqAtras);

        RoundRectangle2D pataDer = new RoundRectangle2D.Double(cx + 72, cy + 38, 62, 48, 30, 30);
        g2.setColor(sombra);
        g2.fill(pataDer);
        g2.setColor(contorno);
        g2.draw(pataDer);
        g2.setColor(contorno.darker());
        g2.fillOval(cx + 104, cy + 46, 22, 28);

        Path2D cuerpoPath = new Path2D.Double();
        cuerpoPath.moveTo(cx - 102, cy + 78);
        cuerpoPath.curveTo(cx - 118, cy + 25, cx - 108, cy - 88, cx - 35, cy - 116);
        cuerpoPath.curveTo(cx + 5, cy - 130, cx + 65, cy - 115, cx + 96, cy - 68);
        cuerpoPath.curveTo(cx + 118, cy - 32, cx + 105, cy + 35, cx + 82, cy + 78);
        cuerpoPath.curveTo(cx + 65, cy + 92, cx + 25, cy + 88, cx + 18, cy + 74);
        cuerpoPath.lineTo(cx - 22, cy + 74);
        cuerpoPath.curveTo(cx - 30, cy + 90, cx - 85, cy + 92, cx - 102, cy + 78);
        cuerpoPath.closePath();
        g2.setColor(cuerpo);
        g2.fill(cuerpoPath);
        g2.setColor(contorno);
        g2.setStroke(grueso);
        g2.draw(cuerpoPath);

        RoundRectangle2D pataFrenteIzq = new RoundRectangle2D.Double(cx - 72, cy + 48, 44, 52, 24, 24);
        g2.setColor(cuerpo);
        g2.fill(pataFrenteIzq);
        g2.setColor(contorno);
        g2.draw(pataFrenteIzq);

        RoundRectangle2D pataFrenteDer = new RoundRectangle2D.Double(cx + 16, cy + 48, 46, 54, 24, 24);
        g2.setColor(cuerpo);
        g2.fill(pataFrenteDer);
        g2.setColor(contorno);
        g2.draw(pataFrenteDer);

        if (ropa == 1) {
            g2.setColor(new Color(190, 30, 40));
            g2.fillRoundRect(cx - 70, cy + 58, 140, 22, 12, 12);
            g2.fillRoundRect(cx - 70, cy + 58, 24, 40, 10, 10);
            g2.setColor(Color.BLACK);
            g2.setStroke(medio);
            g2.drawRoundRect(cx - 70, cy + 58, 140, 22, 12, 12);
            g2.drawRoundRect(cx - 70, cy + 58, 24, 40, 10, 10);
        }

        if (exp == 3) {
            g2.setColor(new Color(145, 20, 35));
            g2.fillOval(cx - 26, cy + 2, 52, 52);
            g2.setColor(Color.BLACK);
            g2.setStroke(medio);
            g2.drawOval(cx - 26, cy + 2, 52, 52);
        } else {
            Path2D boca = new Path2D.Double();
            boca.moveTo(cx - 96, cy - 8);
            boca.curveTo(cx - 55, cy + 46, cx + 35, cy + 52, cx + 92, cy - 2);
            boca.curveTo(cx + 104, cy - 14, cx + 98, cy - 32, cx + 86, cy - 24);
            g2.setColor(Color.BLACK);
            g2.setStroke(medio);
            g2.draw(boca);

            g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int[] xD1 = {cx - 82, cx - 64, cx - 54};
            int[] yD1 = {cy + 4, cy + 26, cy + 14};
            int[] xD2 = {cx - 42, cx - 28, cx - 16};
            int[] yD2 = {cy + 26, cy + 46, cy + 30};
            int[] xD3 = {cx + 42, cx + 56, cx + 74};
            int[] yD3 = {cy + 28, cy + 42, cy + 14};
            diente(g2, xD1, yD1);
            diente(g2, xD2, yD2);
            diente(g2, xD3, yD3);
        }

        Ellipse2D ojoIzq = new Ellipse2D.Double(cx - 72, cy - 82, 74, 82);
        Ellipse2D ojoDer = new Ellipse2D.Double(cx - 4, cy - 82, 74, 82);
        g2.setColor(Color.WHITE);
        g2.fill(ojoIzq);
        g2.fill(ojoDer);
        g2.setColor(Color.BLACK);
        g2.setStroke(medio);
        g2.draw(ojoIzq);
        g2.draw(ojoDer);

        if (exp == 1) {
            g2.fillOval(cx - 42, cy - 52, 20, 26);
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - 38, cy - 48, 6, 6);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(cx + 14, cy - 52, 34, 22, 0, -180);
        } else if (exp == 3) {
            g2.fillOval(cx - 42, cy - 50, 16, 16);
            g2.fillOval(cx + 24, cy - 50, 16, 16);
        } else if (exp == 2) {
            g2.fillOval(cx - 42, cy - 46, 20, 22);
            g2.fillOval(cx + 22, cy - 46, 20, 22);
            g2.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - 64, cy - 78, cx - 12, cy - 58);
            g2.drawLine(cx + 64, cy - 78, cx + 12, cy - 58);
        } else {
            g2.fillOval(cx - 42, cy - 54, 21, 28);
            g2.fillOval(cx + 22, cy - 54, 21, 28);
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - 38, cy - 50, 7, 7);
            g2.fillOval(cx + 26, cy - 50, 7, 7);
        }

        if (ropa == 3) {
            g2.setColor(new Color(215, 35, 55));
            int[] xL = {cx - 34, cx, cx - 34};
            int[] yL = {cy + 52, cy + 63, cy + 74};
            int[] xR = {cx + 34, cx, cx + 34};
            int[] yR = {cy + 52, cy + 63, cy + 74};
            g2.fillPolygon(xL, yL, 3);
            g2.fillPolygon(xR, yR, 3);
            g2.setColor(Color.BLACK);
            g2.setStroke(medio);
            g2.drawPolygon(xL, yL, 3);
            g2.drawPolygon(xR, yR, 3);
            g2.setColor(new Color(255, 200, 30));
            g2.fillOval(cx - 8, cy + 56, 16, 14);
        }

        if (gorro == 3) {
            int[] xG = {cx - 34, cx, cx + 34};
            int[] yG = {cy - 108, cy - 178, cy - 108};
            g2.setColor(new Color(235, 65, 165));
            g2.fillPolygon(xG, yG, 3);
            g2.setColor(Color.BLACK);
            g2.setStroke(medio);
            g2.drawPolygon(xG, yG, 3);
            g2.setColor(new Color(255, 220, 40));
            g2.fillOval(cx - 10, cy - 190, 20, 20);
        } else if (gorro == 1) {
            int[] xG = {cx - 52, cx + 25, cx + 52};
            int[] yG = {cy - 105, cy - 175, cy - 105};
            g2.setColor(new Color(210, 30, 45));
            g2.fillPolygon(xG, yG, 3);
            g2.setColor(Color.BLACK);
            g2.setStroke(medio);
            g2.drawPolygon(xG, yG, 3);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(cx - 58, cy - 115, 116, 18, 10, 10);
            g2.drawRoundRect(cx - 58, cy - 115, 116, 18, 10, 10);
            g2.fillOval(cx + 18, cy - 186, 22, 22);
            g2.drawOval(cx + 18, cy - 186, 22, 22);
        } else if (gorro == 2) {
            int[] xC = {cx - 44, cx - 44, cx - 22, cx, cx + 22, cx + 44, cx + 44};
            int[] yC = {cy - 105, cy - 148, cy - 125, cy - 158, cy - 125, cy - 148, cy - 105};
            g2.setColor(new Color(255, 205, 25));
            g2.fillPolygon(xC, yC, 7);
            g2.setColor(Color.BLACK);
            g2.setStroke(medio);
            g2.drawPolygon(xC, yC, 7);
            g2.setColor(Color.RED);
            g2.fillOval(cx - 6, cy - 122, 12, 12);
        }

        g2.dispose();
    }

    private static void diente(Graphics2D g2, int[] xs, int[] ys) {
        g2.setColor(Color.WHITE);
        g2.fillPolygon(xs, ys, 3);
        g2.setColor(Color.BLACK);
        g2.drawPolygon(xs, ys, 3);
    }
}