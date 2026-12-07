/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cuttherope;

/**
 *
 * @author ANGILI PALACIOS
 */
import cuttherope.datos.Datos;
import cuttherope.datos.Estadisticas;
import cuttherope.datos.Partida;
import cuttherope.datos.Preferencia;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Estadistica extends Pantalla {

    private String user;
    private boolean ingles;
    private JLabel titulo, tNiveles, tProm, tTotal, tPuntos, tHist, vProm, vTotal, vPuntos, tMejores;
    private JLabel[] nums = new JLabel[5];
    private JButton tabInfo, tabRank;
    private JPanel pInfo, pRank;
    private JTable tablaHist, tablaRank;

    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);
    private final Color verde = new Color(30, 170, 50);

    public Estadistica(String user) {
        this.user = user;
        Preferencia pref = Datos.leerPref(user);
        ingles = pref != null && "en".equals(pref.idioma);

        setTitle("Cut the Rope");
        setSize(900, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel fondo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon img = new ImageIcon(getClass().getResource("/cuttherope/imagenes/Imagendefondo.jpg"));
                if (img.getImage() != null) {
                    g.drawImage(img.getImage(), 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        fondo.setLayout(null);
        setContentPane(fondo);

        JPanel caja = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, 140));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        caja.setOpaque(false);
        caja.setBounds(160, 8, 580, 640);
        fondo.add(caja);

        titulo = new JLabel("", SwingConstants.CENTER);
        titulo.setOpaque(true);
        titulo.setBackground(cafe);
        titulo.setForeground(oro);
        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setBounds(0, 0, 580, 62);
        caja.add(titulo);

        JButton atras = new JButton("←");
        atras.setBounds(14, 12, 44, 38);
        atras.setFont(new Font("Arial", Font.BOLD, 22));
        atras.setForeground(Color.BLACK);
        atras.setBackground(cafe);
        atras.setFocusPainted(false);
        atras.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        atras.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        atras.addActionListener(e -> volver());
        caja.add(atras);

        tabInfo = tab(16, 210);
        tabRank = tab(236, 240);
        tabInfo.addActionListener(e -> mostrar(true));
        tabRank.addActionListener(e -> mostrar(false));
        caja.add(tabInfo);
        caja.add(tabRank);

        pInfo = panel();
        pRank = panel();
        caja.add(pInfo);
        caja.add(pRank);

        armarInfo();
        armarRank();
        textos();
        colores();
        mostrar(true);
        setVisible(true);
    }

    public String nombrePantalla() {
        return "estadistica";
    }

    private void armarInfo() {
        tNiveles = texto(pInfo, 24, 16, 280, 26);
        for (int i = 0; i < 5; i++) {
            nums[i] = new JLabel(String.valueOf(i + 1));
            nums[i].setFont(new Font("Arial", Font.BOLD, 20));
            nums[i].setForeground(Color.RED);
            nums[i].setBounds(310 + i * 28, 16, 24, 26);
            pInfo.add(nums[i]);
        }

        tProm = texto(pInfo, 24, 54, 280, 26);
        vProm = texto(pInfo, 310, 54, 160, 26);
        tTotal = texto(pInfo, 24, 92, 280, 26);
        vTotal = texto(pInfo, 310, 92, 160, 26);
        tPuntos = texto(pInfo, 24, 130, 160, 26);
        vPuntos = texto(pInfo, 180, 130, 160, 26);

        tHist = texto(pInfo, 24, 190, 500, 28);
        tablaHist = tabla(new String[]{"Usuario", "Puntos", "Nivel", "Estrellas"});
        JScrollPane scroll = marco(tablaHist);
        scroll.setBounds(24, 230, 530, 250);
        pInfo.add(scroll);
        llenarHistorial();
    }

    private void armarRank() {
        tMejores = texto(pRank, 24, 16, 500, 30);
        tablaRank = tabla(new String[]{"Usuario", "Puntaje"});
        JScrollPane scroll = marco(tablaRank);
        scroll.setBounds(24, 70, 530, 400);
        pRank.add(scroll);
        llenarRank();
    }

    private void textos() {
        titulo.setText(ingles ? "Statistics and ranking." : "Estadísticas y Clasificación.");
        tabInfo.setText(ingles ? "User information" : "Informacion Usuario");
        tabRank.setText(ingles ? "Player ranking" : "Clasificación Jugadores");
        tNiveles.setText(ingles ? "Levels completed:" : "Niveles Completados:");
        tProm.setText(ingles ? "Average time per level:" : "Tiempo Promedio por nivel:");
        tTotal.setText(ingles ? "Total time played:" : "Tiempo total jugado:");
        tPuntos.setText(ingles ? "Score:" : "Puntaje:");
        tHist.setText(ingles ? "GAMES PLAYED / GAME HISTORY" : "PARTIDAS JUGADAS/ HISTORIAL PARTIDAS");
        tMejores.setText(ingles ? "BEST PLAYERS" : "LOS MEJORES JUGADORES");
        tablaHist.getColumnModel().getColumn(0).setHeaderValue(ingles ? "User" : "Usuario");
        tablaHist.getColumnModel().getColumn(1).setHeaderValue(ingles ? "Points" : "Puntos");
        tablaHist.getColumnModel().getColumn(2).setHeaderValue(ingles ? "Level" : "Nivel");
        tablaHist.getColumnModel().getColumn(3).setHeaderValue(ingles ? "Stars" : "Estrellas");
        tablaRank.getColumnModel().getColumn(0).setHeaderValue(ingles ? "User" : "Usuario");
        tablaRank.getColumnModel().getColumn(1).setHeaderValue(ingles ? "Score" : "Puntaje");
        tablaHist.getTableHeader().repaint();
        tablaRank.getTableHeader().repaint();
    }

    private void colores() {
        Estadisticas e = Datos.leerEst(user);
        int hechos = e == null ? 0 : e.niveles;
        int tiempo = e == null ? 0 : e.tiempo;
        int puntos = e == null ? 0 : e.puntaje;
        for (int i = 0; i < 5; i++) {
            nums[i].setForeground(i < hechos ? verde : Color.RED);
        }
        int prom = hechos <= 0 ? 0 : tiempo / hechos;
        vProm.setText(hora(prom));
        vTotal.setText(hora(tiempo));
        vPuntos.setText(String.format("%05.2f", (double) puntos));
    }

    private void llenarHistorial() {
        DefaultTableModel modelo = (DefaultTableModel) tablaHist.getModel();
        modelo.setRowCount(0);
        for (Partida p : Datos.historial(user)) {
            modelo.addRow(new Object[]{p.usuario, p.puntos, p.nivel, p.estrellas});
        }
    }

    private void llenarRank() {
        DefaultTableModel modelo = (DefaultTableModel) tablaRank.getModel();
        modelo.setRowCount(0);
        ArrayList<String[]> lista = Datos.mejores();
        for (String[] fila : lista) {
            modelo.addRow(fila);
        }
    }

    private String hora(int seg) {
        int h = seg / 3600;
        int m = (seg % 3600) / 60;
        int s = seg % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    private void mostrar(boolean info) {
        pInfo.setVisible(info);
        pRank.setVisible(!info);
        tabInfo.setBorder(BorderFactory.createLineBorder(info ? oro : Color.BLACK, info ? 3 : 2));
        tabRank.setBorder(BorderFactory.createLineBorder(info ? Color.BLACK : oro, info ? 2 : 3));
    }

    private void volver() {
        if (Navegacion.hayAtras()) {
            Navegacion.regresar(this, user);
            return;
        }
        new Menu(user);
        dispose();
    }

    private JPanel panel() {
        JPanel p = new JPanel(null);
        p.setOpaque(false);
        p.setBounds(0, 112, 580, 510);
        return p;
    }

    private JButton tab(int x, int w) {
        JButton b = new JButton();
        b.setBounds(x, 70, w, 34);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setForeground(oro);
        b.setBackground(cafe);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        return b;
    }

    private JLabel texto(JPanel padre, int x, int y, int w, int h) {
        JLabel lb = new JLabel();
        lb.setFont(new Font("Arial", Font.BOLD, 16));
        lb.setForeground(oro);
        lb.setBounds(x, y, w, h);
        padre.add(lb);
        return lb;
    }

    private JTable tabla(String[] columnas) {
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int col) {
                return false;
            }
        };
        JTable t = new JTable(modelo);
        t.setBackground(new Color(92, 62, 36));
        t.setForeground(oro);
        t.setFont(new Font("Arial", Font.BOLD, 15));
        t.setRowHeight(26);
        t.setGridColor(new Color(60, 40, 24));
        t.setSelectionBackground(new Color(170, 120, 60));
        t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(cafe);
        t.getTableHeader().setForeground(oro);
        t.getTableHeader().setFont(new Font("Arial", Font.BOLD, 16));
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    private JScrollPane marco(JTable t) {
        JScrollPane s = new JScrollPane(t);
        s.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        s.getViewport().setBackground(new Color(92, 62, 36));
        return s;
    }
}