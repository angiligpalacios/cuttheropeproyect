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
import cuttherope.datos.Preferencia;
import cuttherope.excepciones.ArchivoDanado;
import cuttherope.excepciones.CamposVacios;
import cuttherope.excepciones.ContrasenaIncorrecta;
import cuttherope.excepciones.ContrasenaInvalida;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class Configuracion extends Pantalla {
    private String user;
    private Preferencia pref;
    private int[] guardado = {0, 0, 0, 0};
    private int[] editor = {0, 0, 0, 0};
    private int elegido = -1;
    private boolean ingles, cargando = true, ver1, ver2;

    private JPanel cara, vista, pDatos, pAvatar, pAudio, pIdioma;
    private JButton[] presets = new JButton[10];
    private JTextField nombreCompleto;
    private JPasswordField actual, nueva;
    private JButton ojo1, ojo2, tabDatos, tabAvatar, tabAudio, tabIdioma;
    private JButton guardarNombre, cambiar, guardarAvatar;
    private ImageIcon normal, tachado;
    private JLabel lblUsuario, lblFecha, lblUltima;
    private JLabel c8, cMay, cMin, cNum, cSim;
    private JLabel titulo, tUsuario, tFecha, tUltima, tNombre, tActual, tNueva, tReq;
    private JLabel tAvatar, tColor, tRopa, tGorro, tExp, tMusica, tVolM, tVolE, tIdioma;
    private JComboBox<String> color, ropa, gorro, expresion, musicaBox, idiomaBox;
    private JSlider volMusica, volEfecto;
    private JCheckBox musicaOn, silencio;

    private final Color cafe = new Color(141, 94, 52);
    private final Color oro = new Color(232, 210, 80);
    private final Color verde = new Color(30, 160, 40);
    private final int[][] base = {
        {0, 0, 0, 1}, {1, 3, 3, 1}, {2, 0, 2, 2}, {0, 1, 1, 1}, {6, 0, 3, 3},
        {3, 2, 0, 2}, {4, 0, 1, 0}, {4, 1, 2, 1}, {2, 3, 0, 2}, {5, 0, 3, 1}
    };

    public Configuracion(String user) {
        this.user = user;
        pref = Datos.leerPref(user);
        ingles = "en".equals(pref.idioma);
        Idioma.entrar(user);
        Idioma.cambiar(ingles);
        Perfil perfil = Datos.leer(user);
        String codigo = "0|0|0|1";
        if (perfil != null && perfil.avatar != null && !perfil.avatar.isEmpty()) {
            codigo = perfil.avatar;
        } else if (pref.avatar != null) {
            codigo = pref.avatar;
        }
        guardado = AvatarDibujo.partes(codigo);
        editor = guardado.clone();

        setTitle("Cut the Rope");
        setSize(900, 760);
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
        caja.setBounds(175, 8, 550, 720);
        fondo.add(caja);

        titulo = new JLabel("", SwingConstants.CENTER);
        titulo.setOpaque(true);
        titulo.setBackground(cafe);
        titulo.setForeground(oro);
        titulo.setFont(new Font("Arial", Font.BOLD, 32));
        titulo.setBounds(0, 0, 550, 62);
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

        tabDatos = tab(10, 150);
        tabAvatar = tab(165, 110);
        tabAudio = tab(280, 110);
        tabIdioma = tab(395, 110);
        tabDatos.addActionListener(e -> mostrar(pDatos, tabDatos));
        tabAvatar.addActionListener(e -> mostrar(pAvatar, tabAvatar));
        tabAudio.addActionListener(e -> mostrar(pAudio, tabAudio));
        tabIdioma.addActionListener(e -> mostrar(pIdioma, tabIdioma));
        caja.add(tabDatos);
        caja.add(tabAvatar);
        caja.add(tabAudio);
        caja.add(tabIdioma);

        pDatos = panel();
        pAvatar = panel();
        pAudio = panel();
        pIdioma = panel();
        caja.add(pDatos);
        caja.add(pAvatar);
        caja.add(pAudio);
        caja.add(pIdioma);

        armarDatos(perfil);
        armarAvatar();
        armarAudio();
        armarIdioma();
        textos();
        mostrar(pDatos, tabDatos);
        cargando = false;
        setVisible(true);
    }

    public String nombrePantalla() {
        return "config";
    }

    private JPanel panel() {
        JPanel p = new JPanel(null);
        p.setOpaque(false);
        p.setBounds(0, 108, 550, 600);
        return p;
    }

    private JButton tab(int x, int w) {
        JButton b = new JButton();
        b.setBounds(x, 68, w, 34);
        estilo(b, 13);
        return b;
    }

    private void armarDatos(Perfil perfil) {
        cara = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                AvatarDibujo.pintar(g, 4, 4, 92, guardado[0], guardado[1], guardado[2], guardado[3]);
            }
        };
        cara.setOpaque(false);
        cara.setBounds(24, 8, 100, 100);
        pDatos.add(cara);

        tUsuario = etiqueta(pDatos, 140, 10, 360, 22);
        lblUsuario = etiqueta(pDatos, 140, 32, 360, 22);
        lblUsuario.setText(user);
        tFecha = etiqueta(pDatos, 140, 58, 180, 20);
        lblFecha = etiqueta(pDatos, 140, 78, 180, 20);
        tUltima = etiqueta(pDatos, 320, 58, 200, 20);
        lblUltima = etiqueta(pDatos, 320, 78, 200, 20);
        if (perfil != null) {
            lblFecha.setText(fecha(perfil.fechaRegistro));
            lblUltima.setText(fecha(perfil.ultimaSesion));
        } else {
            lblFecha.setText("MM/DD/AAAA");
            lblUltima.setText("MM/DD/AAAA");
        }

        tNombre = etiqueta(pDatos, 24, 118, 250, 22);
        nombreCompleto = new JTextField(perfil == null || perfil.nombre == null ? "" : perfil.nombre);
        nombreCompleto.setBounds(24, 142, 300, 32);
        campo(nombreCompleto);
        pDatos.add(nombreCompleto);
        guardarNombre = new JButton();
        guardarNombre.setBounds(334, 142, 180, 32);
        estilo(guardarNombre, 13);
        guardarNombre.addActionListener(e -> guardarNombre());
        pDatos.add(guardarNombre);

        tActual = etiqueta(pDatos, 24, 184, 300, 22);
        actual = new JPasswordField();
        actual.setBounds(24, 208, 430, 32);
        campo(actual);
        actual.setEchoChar('•');
        pDatos.add(actual);

        tNueva = etiqueta(pDatos, 24, 248, 300, 22);
        nueva = new JPasswordField();
        nueva.setBounds(24, 272, 430, 32);
        campo(nueva);
        nueva.setEchoChar('•');
        pDatos.add(nueva);

        cargarOjo();
        ojo1 = ojo(460, 208);
        ojo2 = ojo(460, 272);
        ojo1.addActionListener(e -> ver(1));
        ojo2.addActionListener(e -> ver(2));
        pDatos.add(ojo1);
        pDatos.add(ojo2);

        tReq = etiqueta(pDatos, 24, 314, 300, 22);
        tReq.setForeground(Color.RED);
        c8 = req(336);
        cMay = req(356);
        cMin = req(376);
        cNum = req(396);
        cSim = req(416);
        pDatos.add(c8);
        pDatos.add(cMay);
        pDatos.add(cMin);
        pDatos.add(cNum);
        pDatos.add(cSim);
        nueva.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { requisitos(); }
            public void removeUpdate(DocumentEvent e) { requisitos(); }
            public void changedUpdate(DocumentEvent e) { requisitos(); }
        });

        cambiar = new JButton();
        cambiar.setBounds(150, 460, 250, 44);
        estilo(cambiar, 16);
        cambiar.addActionListener(e -> cambiar());
        pDatos.add(cambiar);
    }

    private void armarAvatar() {
        tAvatar = new JLabel("", SwingConstants.CENTER);
        tAvatar.setFont(new Font("Arial", Font.BOLD, 18));
        tAvatar.setForeground(Color.WHITE);
        tAvatar.setBounds(0, 0, 550, 28);
        pAvatar.add(tAvatar);

        for (int i = 0; i < base.length; i++) {
            final int n = i;
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    AvatarDibujo.pintar(g, 14, 8, 40, base[n][0], base[n][1], base[n][2], base[n][3]);
                }
            };
            int fila = i / 5;
            int col = i % 5;
            b.setBounds(30 + col * 102, 34 + fila * 68, 70, 58);
            b.setBackground(cafe);
            b.setFocusPainted(false);
            b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
            b.addActionListener(e -> elegir(n));
            presets[i] = b;
            pAvatar.add(b);
            if (igual(base[i], guardado)) {
                elegido = i;
            }
        }

        tColor = etiqueta(pAvatar, 30, 186, 200, 22);
        tRopa = etiqueta(pAvatar, 290, 186, 220, 22);
        tGorro = etiqueta(pAvatar, 30, 262, 200, 22);
        tExp = etiqueta(pAvatar, 290, 262, 220, 22);
        color = combo(pAvatar, new String[]{"Verde", "Rosa", "Rojo", "Naranja", "Azul", "Morado", "Amarillo", "Cafe"}, 30, 210, 220);
        ropa = combo(pAvatar, new String[]{"Ninguna", "Bufanda", "Capa", "Lazo"}, 290, 210, 220);
        gorro = combo(pAvatar, new String[]{"Ninguno", "Gorro", "Corona", "Fiesta"}, 30, 286, 220);
        expresion = combo(pAvatar, new String[]{"Normal", "Feliz", "Enojado", "Sorpresa"}, 290, 286, 220);
        ponerCombos();
        color.addActionListener(e -> cambioCombo());
        ropa.addActionListener(e -> cambioCombo());
        gorro.addActionListener(e -> cambioCombo());
        expresion.addActionListener(e -> cambioCombo());
        marcar();

        vista = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                AvatarDibujo.pintar(g, 8, 0, 140, editor[0], editor[1], editor[2], editor[3]);
            }
        };
        vista.setOpaque(false);
        vista.setBounds(195, 322, 160, 148);
        pAvatar.add(vista);

        guardarAvatar = new JButton();
        guardarAvatar.setBounds(165, 478, 220, 42);
        estilo(guardarAvatar, 16);
        guardarAvatar.addActionListener(e -> guardarAvatar());
        pAvatar.add(guardarAvatar);
    }

    private void armarAudio() {
        tMusica = etiqueta(pAudio, 30, 8, 460, 24);
        musicaBox = combo(pAudio, new String[]{"Candy", "Bosque", "Noche", "Fiesta", "Estrellas", "Victoria"}, 30, 36, 490);
        int pista = 0;
        try {
            pista = Integer.parseInt(pref.pista);
        } catch (Exception ex) {
            pista = 0;
        }
        musicaBox.setSelectedIndex(Math.max(0, Math.min(5, pista)));
        musicaBox.addActionListener(e -> guardarAudio());

        tVolM = etiqueta(pAudio, 30, 84, 460, 24);
        volMusica = barra(114, pref.volumenMusica);
        tVolE = etiqueta(pAudio, 30, 196, 460, 24);
        volEfecto = barra(226, pref.volumenEfectos);

        musicaOn = check(30, 320);
        silencio = check(30, 356);
        boolean silenciadoInicial = pref.volumenMusica == 0 && pref.volumenEfectos == 0 && !pref.musica;
        silencio.setSelected(silenciadoInicial);
        musicaOn.setSelected(!silenciadoInicial && pref.musica);

        actualizarEstadoAudio();

        musicaOn.addActionListener(e -> guardarAudio());
        silencio.addActionListener(e -> {
            if (silencio.isSelected()) {
                volMusica.setValue(0);
                volEfecto.setValue(0);
                musicaOn.setSelected(false);
            }
            actualizarEstadoAudio();
            guardarAudio();
        });
        volMusica.addChangeListener(e -> {
            if (silencio.isSelected()) {
                return;
            }
            if (volMusica.getValue() > 0 && volMusica.getValueIsAdjusting()) {
                musicaOn.setSelected(true);
            }
            guardarAudio();
        });
        volEfecto.addChangeListener(e -> {
            if (silencio.isSelected()) {
                return;
            }
            guardarAudio();
            if (!volEfecto.getValueIsAdjusting()) {
                Sonido.efecto(volEfecto.getValue());
            }
        });
    }

    private void actualizarEstadoAudio() {
        boolean bloqueado = silencio != null && silencio.isSelected();
        if (bloqueado && musicaOn != null) {
            musicaOn.setSelected(false);
        }
        if (musicaOn != null) {
            musicaOn.setEnabled(!bloqueado);
        }
        if (volMusica != null) {
            volMusica.setEnabled(!bloqueado);
        }
        if (volEfecto != null) {
            volEfecto.setEnabled(!bloqueado);
        }
        if (musicaBox != null) {
            musicaBox.setEnabled(!bloqueado);
        }
    }

    private void armarIdioma() {
        tIdioma = etiqueta(pIdioma, 30, 16, 460, 28);
        idiomaBox = combo(pIdioma, new String[]{"Español", "English"}, 30, 52, 490);
        idiomaBox.setSelectedIndex(ingles ? 1 : 0);
        idiomaBox.addActionListener(e -> {
            if (cargando) {
                return;
            }
            ingles = idiomaBox.getSelectedIndex() == 1;
            pref.idioma = ingles ? "en" : "es";
            Datos.guardarPref(user, pref);
            Idioma.entrar(user);
            Idioma.cambiar(ingles);
            textos();
        });
    }

    private void textos() {
        titulo.setText(ingles ? "Settings." : "Configuración.");
        tabDatos.setText(ingles ? "Personal data" : "Datos Personales");
        tabAvatar.setText("Avatar");
        tabAudio.setText("Audio");
        tabIdioma.setText(ingles ? "Language" : "Idioma");
        tUsuario.setText(ingles ? "Username" : "Nombre Usuario");
        tFecha.setText(ingles ? "Register date" : "Fecha Registro");
        tUltima.setText(ingles ? "Last session" : "Ultima Sesión");
        tNombre.setText(ingles ? "Full name:" : "Nombre completo:");
        guardarNombre.setText(ingles ? "Save name." : "Guardar nombre.");
        tActual.setText(ingles ? "Current password:" : "Contraseña Actual:");
        tNueva.setText(ingles ? "New password:" : "Contraseña Nueva:");
        tReq.setText(ingles ? "Requirements:" : "Requisitos:");
        c8.setText(ingles ? "At least 8 characters." : "Mínimo 8 caracteres.");
        cMay.setText(ingles ? "At least one uppercase letter." : "Mínimo una letra mayúscula.");
        cMin.setText(ingles ? "At least one lowercase letter." : "Mínimo una letra minúscula.");
        cNum.setText(ingles ? "At least one number." : "Mínimo un número.");
        cSim.setText(ingles ? "At least one symbol." : "Mínimo un símbolo.");
        cambiar.setText(ingles ? "Change password." : "Cambiar Contraseña.");
        tAvatar.setText(ingles ? "DEFAULT AVATARS" : "AVATAR PREDEFINIDOS");
        tColor.setText("Color:");
        tRopa.setText(ingles ? "Outfit" : "Ropita/ Accesorio");
        tGorro.setText(ingles ? "Hat" : "Gorrito");
        tExp.setText(ingles ? "Expression" : "Expresión");
        guardarAvatar.setText(ingles ? "Save avatar." : "Guardar avatar.");
        tMusica.setText(ingles ? "Select the music." : "Seleccione la música.");
        tVolM.setText(ingles ? "Music volume." : "Volumen de la Música.");
        tVolE.setText(ingles ? "Sound effect volume:" : "Volumen de Efecto de Sonido:");
        musicaOn.setText(ingles ? "Music on." : "Musica activada.");
        silencio.setText(ingles ? "Mute all." : "Silenciar Todo.");
        tIdioma.setText(ingles ? "Select a language:" : "Selecciona un idioma:");
        requisitos();
    }

    private void mostrar(JPanel panel, JButton activo) {
        pDatos.setVisible(panel == pDatos);
        pAvatar.setVisible(panel == pAvatar);
        pAudio.setVisible(panel == pAudio);
        pIdioma.setVisible(panel == pIdioma);
        for (JButton b : new JButton[]{tabDatos, tabAvatar, tabAudio, tabIdioma}) {
            b.setBorder(BorderFactory.createLineBorder(b == activo ? oro : Color.BLACK, b == activo ? 3 : 2));
        }
    }

    private void elegir(int i) {
        elegido = i;
        editor = base[i].clone();
        cargando = true;
        ponerCombos();
        cargando = false;
        marcar();
        vista.repaint();
    }

    private void ponerCombos() {
        color.setSelectedIndex(Math.max(0, Math.min(editor[0], color.getItemCount() - 1)));
        ropa.setSelectedIndex(Math.max(0, Math.min(editor[1], ropa.getItemCount() - 1)));
        gorro.setSelectedIndex(Math.max(0, Math.min(editor[2], gorro.getItemCount() - 1)));
        expresion.setSelectedIndex(Math.max(0, Math.min(editor[3], expresion.getItemCount() - 1)));
    }

    private void cambioCombo() {
        if (cargando) {
            return;
        }
        editor[0] = color.getSelectedIndex();
        editor[1] = ropa.getSelectedIndex();
        editor[2] = gorro.getSelectedIndex();
        editor[3] = expresion.getSelectedIndex();
        elegido = -1;
        marcar();
        vista.repaint();
    }

    private void marcar() {
        for (int i = 0; i < presets.length; i++) {
            presets[i].setBorder(BorderFactory.createLineBorder(i == elegido ? oro : Color.BLACK, i == elegido ? 3 : 2));
        }
    }

    private boolean igual(int[] a, int[] b) {
        return a[0] == b[0] && a[1] == b[1] && a[2] == b[2] && a[3] == b[3];
    }

    private void guardarAvatar() {
        guardado = editor.clone();
        Datos.guardarAvatar(user, editor[0] + "|" + editor[1] + "|" + editor[2] + "|" + editor[3]);
        cara.repaint();
        aviso(ingles ? "Avatar saved" : "Avatar guardado");
    }

    private void guardarNombre() {
        String nom = nombreCompleto.getText().trim();
        if (nom.isEmpty()) {
            aviso(ingles ? "Empty fields" : "Campos vacíos");
            return;
        }
        Datos.guardarNombre(user, nom);
        aviso(ingles ? "Name saved" : "Nombre guardado");
    }

    private void guardarAudio() {
        if (cargando) {
            return;
        }
        pref.volumenMusica = volMusica.getValue();
        pref.volumenEfectos = volEfecto.getValue();
        pref.musica = musicaOn.isSelected() && !silencio.isSelected();
        pref.pista = String.valueOf(musicaBox.getSelectedIndex());
        Datos.guardarPref(user, pref);
        Sonido.ponerEfectos(pref.volumenEfectos);
        Sonido.fondo(musicaBox.getSelectedIndex(), pref.musica ? pref.volumenMusica : 0, pref.musica);
    }

    private void requisitos() {
        String p = nueva == null ? "" : new String(nueva.getPassword());
        c8.setForeground(p.length() >= 8 ? verde : Color.RED);
        cMay.setForeground(tiene(p, 1) ? verde : Color.RED);
        cMin.setForeground(tiene(p, 2) ? verde : Color.RED);
        cNum.setForeground(tiene(p, 3) ? verde : Color.RED);
        cSim.setForeground(tiene(p, 4) ? verde : Color.RED);
    }

    private boolean tiene(String p, int tipo) {
        for (int i = 0; i < p.length(); i++) {
            char c = p.charAt(i);
            if (tipo == 1 && Character.isUpperCase(c)) {
                return true;
            }
            if (tipo == 2 && Character.isLowerCase(c)) {
                return true;
            }
            if (tipo == 3 && Character.isDigit(c)) {
                return true;
            }
            if (tipo == 4 && !Character.isLetterOrDigit(c)) {
                return true;
            }
        }
        return false;
    }

    private boolean claveValida(String p) {
        return p.length() >= 8 && tiene(p, 1) && tiene(p, 2) && tiene(p, 3) && tiene(p, 4);
    }

    private void cambiar() {
        try {
            String a = new String(actual.getPassword());
            String n = new String(nueva.getPassword());
            if (a.isEmpty() || n.isEmpty()) {
                throw new CamposVacios();
            }
            if (!Datos.correcta(user, a)) {
                throw new ContrasenaIncorrecta();
            }
            if (!claveValida(n)) {
                throw new ContrasenaInvalida();
            }
            Datos.cambiarClave(user, n);
            actual.setText("");
            nueva.setText("");
            requisitos();
            aviso(ingles ? "Password changed" : "Contraseña cambiada");
        } catch (CamposVacios ex) {
            aviso(ingles ? "Empty fields" : "Campos vacíos");
        } catch (ContrasenaIncorrecta ex) {
            aviso(ingles ? "Wrong password" : "Contraseña incorrecta");
        } catch (ContrasenaInvalida ex) {
            aviso(ingles ? "Password does not meet the requirements" : "La contraseña no cumple los requisitos");
        } catch (ArchivoDanado ex) {
            aviso(ingles ? "Could not save the file" : "No se pudo leer el archivo");
        }
    }

    private void volver() {
        if (Navegacion.hayAtras()) {
            Navegacion.regresar(this, user);
            return;
        }
        new Menu(user);
        dispose();
    }

    private void ver(int cual) {
        if (cual == 1) {
            ver1 = !ver1;
            actual.setEchoChar(ver1 ? (char) 0 : '•');
            ojo1.setIcon(ver1 ? normal : tachado);
        } else {
            ver2 = !ver2;
            nueva.setEchoChar(ver2 ? (char) 0 : '•');
            ojo2.setIcon(ver2 ? normal : tachado);
        }
    }

    private void cargarOjo() {
        try {
            BufferedImage original = ImageIO.read(getClass().getResource("/cuttherope/imagenes/ver.png"));
            BufferedImage listo = new BufferedImage(22, 22, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = listo.createGraphics();
            g.drawImage(original, 0, 0, 22, 22, null);
            g.dispose();
            normal = new ImageIcon(listo);
            BufferedImage cruz = new BufferedImage(22, 22, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = cruz.createGraphics();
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

    private JButton ojo(int x, int y) {
        JButton b = new JButton(tachado);
        b.setBounds(x, y, 46, 32);
        b.setBackground(cafe);
        b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        b.setFocusPainted(false);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        return b;
    }

    private void campo(JTextField txt) {
        txt.setBackground(cafe);
        txt.setForeground(Color.WHITE);
        txt.setCaretColor(Color.WHITE);
        txt.setFont(new Font("Arial", Font.PLAIN, 15));
        txt.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
    }

    private JLabel etiqueta(JPanel padre, int x, int y, int w, int h) {
        JLabel lb = new JLabel();
        lb.setFont(new Font("Arial", Font.BOLD, 15));
        lb.setForeground(Color.WHITE);
        lb.setBounds(x, y, w, h);
        padre.add(lb);
        return lb;
    }

    private JLabel req(int y) {
        JLabel lb = new JLabel();
        lb.setFont(new Font("Arial", Font.BOLD, 14));
        lb.setForeground(Color.RED);
        lb.setBounds(24, y, 460, 20);
        return lb;
    }

    private JComboBox<String> combo(JPanel padre, String[] items, int x, int y, int w) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setBounds(x, y, w, 32);
        c.setBackground(cafe);
        c.setForeground(oro);
        c.setFont(new Font("Arial", Font.BOLD, 14));
        padre.add(c);
        return c;
    }

    private JSlider barra(int y, int valor) {
        JSlider s = new JSlider(0, 100, valor);
        s.setBounds(30, y, 490, 50);
        s.setOpaque(false);
        s.setMajorTickSpacing(20);
        s.setPaintTicks(true);
        s.setPaintLabels(true);
        s.setForeground(Color.WHITE);
        pAudio.add(s);
        return s;
    }

    private JCheckBox check(int x, int y) {
        JCheckBox c = new JCheckBox();
        c.setBounds(x, y, 320, 28);
        c.setOpaque(false);
        c.setForeground(Color.WHITE);
        c.setFont(new Font("Arial", Font.BOLD, 16));
        pAudio.add(c);
        return c;
    }

    private void estilo(JButton b, int tam) {
        b.setFont(new Font("Arial", Font.BOLD, tam));
        b.setForeground(oro);
        b.setBackground(cafe);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
    }

    private String fecha(String iso) {
        if (iso == null || iso.length() < 10) {
            return "MM/DD/AAAA";
        }
        String[] p = iso.substring(0, 10).split("-");
        if (p.length < 3) {
            return iso;
        }
        return p[1] + "/" + p[2] + "/" + p[0];
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }
}