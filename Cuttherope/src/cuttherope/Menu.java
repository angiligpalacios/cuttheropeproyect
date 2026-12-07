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
import cuttherope.datos.Perfil;
import java.awt.*;
import javax.swing.*;

public class Menu extends Pantalla {

    private String user;
    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);
    private final Color barra = new Color(168, 114, 52);

    public Menu(String user) {
        this.user = user;
        Tareas.iniciar();
        Idioma.entrar(user);
        Sonido.fondoUsuario(user);
        String nombre = user;
        Perfil perfil = Datos.leer(user);
        if (perfil != null && perfil.nombre != null && !perfil.nombre.isEmpty()) {
            nombre = perfil.nombre;
        }

        setTitle("Cut the Rope");
        setSize(900, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel fondo = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon img = new ImageIcon(getClass().getResource("/cuttherope/imagenes/Imagendefondo.jpg"));
                if (img.getImage() != null) {
                    g.drawImage(img.getImage(), 0, 0, getWidth(), getHeight(), this);
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(barra);
                g2.fillRect(70, 28, 760, 72);
                g2.setColor(oro);
                g2.setFont(new Font("Serif", Font.BOLD, 42));
                String t = Idioma.menuPrincipal();
                int tx = 70 + (760 - g2.getFontMetrics().stringWidth(t)) / 2;
                g2.drawString(t, tx, 78);
                g2.dispose();
            }
        };
        setContentPane(fondo);

        JLabel nom = new JLabel(nombre, SwingConstants.CENTER);
        nom.setBounds(200, 112, 500, 32);
        nom.setForeground(Color.WHITE);
        nom.setFont(new Font("Arial", Font.BOLD, 20));
        fondo.add(nom);

        JButton jugar = new JButton(Idioma.jugar());
        jugar.setBounds(280, 165, 340, 58);
        estilo(jugar);
        jugar.addActionListener(e -> Navegacion.ir(this, new Jugar(user)));
        fondo.add(jugar);

        JButton config = new JButton(Idioma.configuracion());
        config.setBounds(280, 240, 340, 58);
        estilo(config);
        config.addActionListener(e -> Navegacion.ir(this, new Configuracion(user)));
        fondo.add(config);

        JButton estad = new JButton(Idioma.estadisticas());
        estad.setBounds(280, 315, 340, 70);
        estilo(estad);
        estad.addActionListener(e -> Navegacion.ir(this, new Estadistica(user)));
        fondo.add(estad);

        JButton cerrar = new JButton(Idioma.cerrarSesion());
        cerrar.setBounds(280, 402, 340, 58);
        estilo(cerrar);
        cerrar.addActionListener(e -> cerrar());
        fondo.add(cerrar);

        JButton salir = new JButton(Idioma.salirApp());
        salir.setBounds(280, 477, 340, 58);
        estilo(salir);
        salir.addActionListener(e -> salir());
        fondo.add(salir);

        setVisible(true);
    }

    public String nombrePantalla() {
        return "menu";
    }

    private void estilo(JButton b) {
        b.setFont(new Font("Arial", Font.BOLD, 20));
        b.setForeground(oro);
        b.setBackground(cafe);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
    }

    private void cerrar() {
        Datos.sesion(user);
        Hilos.detenerNivel();
        Navegacion.salirAlInicio(this);
    }

    private void salir() {
        Datos.sesion(user);
        Hilos.cerrar();
        System.exit(0);
    }
}