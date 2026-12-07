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
import cuttherope.datos.Preferencia;
import cuttherope.excepciones.CamposVacios;
import cuttherope.excepciones.ContrasenaInvalida;
import cuttherope.excepciones.ContrasenasNoCoinciden;
import cuttherope.excepciones.ErrorJuego;
import cuttherope.excepciones.UsuarioConEspacios;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class Registro extends Pantalla {

    private JTextField nombre;
    private JTextField usuario;
    private JPasswordField contrasena;
    private JPasswordField confirmar;
    private JButton ojo1;
    private JButton ojo2;
    private ImageIcon normal;
    private ImageIcon tachado;
    private boolean ver1 = false;
    private boolean ver2 = false;
    private JLabel c8;
    private JLabel cMay;
    private JLabel cMin;
    private JLabel cNum;
    private JLabel cSim;

    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);
    private final Color verde = new Color(30, 160, 40);

    public Registro() {
        Idioma.cargar();
        Sonido.fondoPrograma();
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
                g.drawImage(img.getImage(), 0, 0, getWidth(), getHeight(), this);
            }
        };
        fondo.setLayout(null);
        setContentPane(fondo);

        JButton idioma = new JButton(Idioma.ingles ? "Español" : "English");
        idioma.setBounds(700, 18, 160, 42);
        idioma.setFont(new Font("Arial", Font.BOLD, 16));
        idioma.setForeground(oro);
        idioma.setBackground(cafe);
        idioma.setOpaque(true);
        idioma.setFocusPainted(false);
        idioma.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        idioma.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        idioma.addActionListener(e -> {
            Idioma.cambiar(!Idioma.ingles);
            dispose();
            new Registro();
        });
        fondo.add(idioma);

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
        caja.setBounds(205, 70, 490, 590);
        fondo.add(caja);

        JLabel titulo = new JLabel(Idioma.t("CREAR CUENTA", "CREATE ACCOUNT"), SwingConstants.CENTER);
        titulo.setOpaque(true);
        titulo.setBackground(cafe);
        titulo.setForeground(oro);
        titulo.setFont(new Font("Arial", Font.BOLD, 32));
        titulo.setBounds(0, 0, 490, 64);
        caja.add(titulo);

        JButton atras = new JButton("←");
        atras.setBounds(12, 12, 44, 40);
        atras.setFont(new Font("Arial", Font.BOLD, 22));
        atras.setForeground(Color.BLACK);
        atras.setBackground(cafe);
        atras.setFocusPainted(false);
        atras.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        atras.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        atras.addActionListener(e -> volver());
        caja.add(atras);

        JLabel lblNombre = new JLabel(Idioma.t("Nombre Completo:", "Full name:"));
        lblNombre.setFont(new Font("Arial", Font.BOLD, 16));
        lblNombre.setForeground(Color.WHITE);
        lblNombre.setBounds(32, 74, 220, 24);
        caja.add(lblNombre);

        nombre = new JTextField();
        nombre.setBounds(32, 98, 426, 34);
        campo(nombre);
        caja.add(nombre);

        JLabel lblUsuario = new JLabel(Idioma.t("Usuario:", "User:"));
        lblUsuario.setFont(new Font("Arial", Font.BOLD, 16));
        lblUsuario.setForeground(Color.WHITE);
        lblUsuario.setBounds(32, 138, 140, 24);
        caja.add(lblUsuario);

        usuario = new JTextField();
        usuario.setBounds(32, 162, 426, 34);
        campo(usuario);
        caja.add(usuario);

        JLabel lblPass = new JLabel(Idioma.t("Contraseña:", "Password:"));
        lblPass.setFont(new Font("Arial", Font.BOLD, 16));
        lblPass.setForeground(Color.WHITE);
        lblPass.setBounds(32, 202, 180, 24);
        caja.add(lblPass);

        contrasena = new JPasswordField();
        contrasena.setBounds(32, 226, 368, 34);
        campo(contrasena);
        contrasena.setEchoChar('•');
        caja.add(contrasena);

        JLabel lblConf = new JLabel(Idioma.t("Confirmar Contraseña:", "Confirm password:"));
        lblConf.setFont(new Font("Arial", Font.BOLD, 16));
        lblConf.setForeground(Color.WHITE);
        lblConf.setBounds(32, 266, 260, 24);
        caja.add(lblConf);

        confirmar = new JPasswordField();
        confirmar.setBounds(32, 290, 368, 34);
        campo(confirmar);
        confirmar.setEchoChar('•');
        caja.add(confirmar);

        cargarOjo();
        ojo1 = new JButton(tachado);
        ojo1.setBounds(408, 226, 50, 34);
        botonOjo(ojo1);
        ojo1.addActionListener(e -> ver(1));
        caja.add(ojo1);

        ojo2 = new JButton(tachado);
        ojo2.setBounds(408, 290, 50, 34);
        botonOjo(ojo2);
        ojo2.addActionListener(e -> ver(2));
        caja.add(ojo2);

        JLabel lblReq = new JLabel(Idioma.t("Requisitos de Contraseña:", "Password requirements:"));
        lblReq.setFont(new Font("Arial", Font.BOLD, 14));
        lblReq.setForeground(Color.RED);
        lblReq.setBounds(32, 334, 360, 22);
        caja.add(lblReq);

        c8 = requisito(Idioma.t("Mínimo 8 caracteres.", "At least 8 characters."), 356);
        cMay = requisito(Idioma.t("Mínimo una letra mayúscula.", "At least one uppercase letter."), 376);
        cMin = requisito(Idioma.t("Mínimo una letra minúscula.", "At least one lowercase letter."), 396);
        cNum = requisito(Idioma.t("Mínimo un número.", "At least one number."), 416);
        cSim = requisito(Idioma.t("Mínimo un símbolo.", "At least one symbol."), 436);
        caja.add(c8);
        caja.add(cMay);
        caja.add(cMin);
        caja.add(cNum);
        caja.add(cSim);

        contrasena.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { requisitos(); }
            public void removeUpdate(DocumentEvent e) { requisitos(); }
            public void changedUpdate(DocumentEvent e) { requisitos(); }
        });

        JButton crear = new JButton(Idioma.t("Crear Cuenta", "Create Account"));
        crear.setBounds(145, 478, 200, 44);
        estilo(crear);
        crear.addActionListener(e -> crear());
        caja.add(crear);

        setVisible(true);
    }

    public String nombrePantalla() {
        return "registro";
    }

    private void campo(JTextField txt) {
        txt.setBackground(cafe);
        txt.setForeground(Color.WHITE);
        txt.setCaretColor(Color.WHITE);
        txt.setFont(new Font("Arial", Font.PLAIN, 16));
        txt.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
    }

    private JLabel requisito(String texto, int y) {
        JLabel lb = new JLabel(texto);
        lb.setFont(new Font("Arial", Font.BOLD, 14));
        lb.setForeground(Color.RED);
        lb.setBounds(32, y, 420, 20);
        return lb;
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

    private void botonOjo(JButton b) {
        b.setBackground(cafe);
        b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        b.setFocusPainted(false);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
    }

    private void cargarOjo() {
        try {
            BufferedImage original = ImageIO.read(getClass().getResource("/cuttherope/imagenes/ver.png"));
            BufferedImage listo = new BufferedImage(22, 22, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = listo.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(original, 0, 0, 22, 22, null);
            g.dispose();
            normal = new ImageIcon(listo);

            BufferedImage cruz = new BufferedImage(22, 22, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = cruz.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(listo, 0, 0, null);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(3f));
            g2.drawLine(1, 1, 21, 21);
            g2.dispose();
            tachado = new ImageIcon(cruz);
        } catch (Exception ex) {
            normal = new ImageIcon();
            tachado = new ImageIcon();
        }
    }

    private void ver(int cual) {
        if (cual == 1) {
            ver1 = !ver1;
            contrasena.setEchoChar(ver1 ? (char) 0 : '•');
            ojo1.setIcon(ver1 ? normal : tachado);
        } else {
            ver2 = !ver2;
            confirmar.setEchoChar(ver2 ? (char) 0 : '•');
            ojo2.setIcon(ver2 ? normal : tachado);
        }
    }

    private void requisitos() {
        String p = new String(contrasena.getPassword());
        c8.setForeground(p.length() >= 8 ? verde : Color.RED);
        cMay.setForeground(mayus(p) ? verde : Color.RED);
        cMin.setForeground(minus(p) ? verde : Color.RED);
        cNum.setForeground(numero(p) ? verde : Color.RED);
        cSim.setForeground(simbolo(p) ? verde : Color.RED);
    }

    private boolean mayus(String p) {
        for (int i = 0; i < p.length(); i++) {
            if (Character.isUpperCase(p.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean minus(String p) {
        for (int i = 0; i < p.length(); i++) {
            if (Character.isLowerCase(p.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean numero(String p) {
        for (int i = 0; i < p.length(); i++) {
            if (Character.isDigit(p.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean simbolo(String p) {
        for (int i = 0; i < p.length(); i++) {
            if (!Character.isLetterOrDigit(p.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean claveValida(String p) {
        return p.length() >= 8 && mayus(p) && minus(p) && numero(p) && simbolo(p);
    }

    private void crear() {
        try {
            String nom = nombre.getText().trim();
            String user = usuario.getText().trim();
            String pass = new String(contrasena.getPassword());
            String conf = new String(confirmar.getPassword());

            if (nom.isEmpty() || user.isEmpty() || pass.isEmpty() || conf.isEmpty()) {
                throw new CamposVacios();
            }
            if (user.contains(" ")) {
                throw new UsuarioConEspacios();
            }
            if (!claveValida(pass)) {
                throw new ContrasenaInvalida();
            }
            if (!pass.equals(conf)) {
                throw new ContrasenasNoCoinciden();
            }

            Datos.crear(user, nom, pass);
            boolean elegido = Idioma.ingles;
            try {
                Preferencia pref = Datos.leerPref(user);
                if (pref != null) {
                    pref.idioma = elegido ? "en" : "es";
                    Datos.guardarPref(user, pref);
                }
            } catch (Exception ex) {
            }
            Idioma.entrar(user);
            Idioma.cambiar(elegido);
            JOptionPane.showMessageDialog(this, Idioma.t("Cuenta creada", "Account created"));
            volver();
        } catch (ErrorJuego ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void volver() {
        if (Navegacion.hayAtras()) {
            Navegacion.regresar(this, "");
            return;
        }
        dispose();
        new Login();
    }
}