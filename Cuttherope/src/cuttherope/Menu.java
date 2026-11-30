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
import java.awt.*;
import javax.swing.*;
public class Menu extends JFrame {
    private String user;
    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);

    public Menu(String user) {
        this.user = user;
        setTitle("Cut the Rope");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel fondo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon img = new ImageIcon(getClass().getResource("/cuttherope/imagenes/Imagendefondo.jpg"));
                g.drawImage(img.getImage(), 0, 0, getWidth(), getHeight(), this);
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
        caja.setBounds(210, 8, 480, 555);
        fondo.add(caja);

        JLabel titulo = new JLabel("MENU PRINCIPAL", SwingConstants.CENTER);
        titulo.setOpaque(true);
        titulo.setBackground(cafe);
        titulo.setForeground(oro);
        titulo.setFont(new Font("Arial", Font.BOLD, 32));
        titulo.setBounds(0, 0, 480, 70);
        caja.add(titulo);

        JLabel nombre = new JLabel(user, SwingConstants.CENTER);
        nombre.setFont(new Font("Arial", Font.BOLD, 16));
        nombre.setForeground(Color.WHITE);
        nombre.setBounds(0, 78, 480, 24);
        caja.add(nombre);

        JButton jugar = new JButton("Jugar.");
        jugar.setBounds(110, 120, 260, 52);
        estilo(jugar);
        jugar.addActionListener(e -> {
         new Jugar(user);
        dispose();
        });
        caja.add(jugar);

        JButton config = new JButton("Configuración.");
        config.setBounds(110, 190, 260, 52);
        estilo(config);
        config.addActionListener(e -> {
         new Configuracion(user);
         dispose();
            });
         caja.add(config);
       
        JButton estad = new JButton("<html><center>Estadisticas Y<br>Clasificación.</center></html>");
        estad.setBounds(110, 260, 260, 62);
        estilo(estad);
        estad.addActionListener(e -> {
        new Estadistica(user);
        dispose();
        });
        caja.add(estad);

        JButton cerrar = new JButton("Cerrar sesión.");
        cerrar.setBounds(110, 340, 260, 52);
        estilo(cerrar);
        cerrar.addActionListener(e -> cerrar());
        caja.add(cerrar);

        JButton salir = new JButton("Salir Aplicacion.");
        salir.setBounds(110, 410, 260, 52);
        estilo(salir);
        salir.addActionListener(e -> salir());
        caja.add(salir);

        setVisible(true);
    }

    private void estilo(JButton b) {
        b.setFont(new Font("Arial", Font.BOLD, 18));
        b.setForeground(oro);
        b.setBackground(cafe);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
    }

    private void cerrar() {
        Datos.sesion(user);
        dispose();
        new Login();
    }

    private void salir() {
        Datos.sesion(user);
        System.exit(0);
    }
}
