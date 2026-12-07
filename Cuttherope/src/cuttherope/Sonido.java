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
import java.awt.AWTEvent;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseEvent;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import javax.sound.sampled.*;
import javax.swing.AbstractButton;

public class Sonido {

    private static final String[] bases = {
        "candy", "bosque", "noche", "fiesta", "estrellas", "victoria"
    };
    private static final int SR = 22050;

    private static Clip clip;
    private static int sonando = -1;
    private static volatile int volumen = 80;
    private static volatile int volEfecto = 80;
    private static boolean oyente;

    public static void fondoPrograma() {
        ponerEfectos(80);
        activarClicks();
        fondo(0, 80, true);
    }

    public static void fondoUsuario(String user) {
        int pista = 0;
        int vol = 80;
        boolean on = true;
        int ef = 80;
        try {
            Preferencia p = user == null ? null : Datos.leerPref(user);
            if (p != null) {
                try {
                    pista = Integer.parseInt(p.pista);
                } catch (Exception ex) {
                    pista = 0;
                }
                vol = p.volumenMusica;
                ef = p.volumenEfectos;
                on = p.musica && vol > 0;
            }
        } catch (Exception ex) {
        }
        ponerEfectos(ef);
        activarClicks();
        fondo(pista, vol, on);
    }

    public static void fondoNivel(String user, int nivel) {
        int vol = 80;
        boolean on = true;
        int ef = 80;
        try {
            Preferencia p = user == null ? null : Datos.leerPref(user);
            if (p != null) {
                vol = p.volumenMusica;
                ef = p.volumenEfectos;
                on = p.musica && vol > 0;
            }
        } catch (Exception ex) {
        }
        ponerEfectos(ef);
        activarClicks();
        fondo(Math.max(0, Math.min(5, nivel)), vol, on);
    }

    public static void ponerEfectos(int vol) {
        volEfecto = Math.max(0, Math.min(100, vol));
    }

    public static void click() {
        ColaSonido.poner("click");
    }

    public static void corte() {
        ColaSonido.poner("corte");
    }

    public static void comer() {
        ColaSonido.poner("comer");
    }

    public static void reproducir(String nombre) {
        int tipo = 1;
        if ("corte".equals(nombre)) {
            tipo = 2;
        } else if ("comer".equals(nombre)) {
            tipo = 3;
        } else if ("estrella".equals(nombre)) {
            tipo = 4;
        } else if ("burbuja".equals(nombre)) {
            tipo = 5;
        } else if ("pico".equals(nombre)) {
            tipo = 6;
        } else if ("tiempo".equals(nombre)) {
            tipo = 7;
        }
        tocarAhora(nombre, tipo, volEfecto);
    }

    public static int duracion(String nombre) {
        if ("corte".equals(nombre)) {
            return 220;
        }
        if ("comer".equals(nombre)) {
            return 550;
        }
        if ("estrella".equals(nombre)) {
            return 180;
        }
        if ("burbuja".equals(nombre)) {
            return 160;
        }
        if ("pico".equals(nombre)) {
            return 200;
        }
        if ("tiempo".equals(nombre)) {
            return 300;
        }
        return 80;
    }

    public static void efecto(int vol) {
        tocarAhora("click", 1, vol);
    }

    public static void pausarMusica(boolean p) {
        if (clip == null || !clip.isOpen()) {
            return;
        }
        try {
            if (p) {
                if (clip.isRunning()) {
                    clip.stop();
                }
            } else if (sonando >= 0) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                clip.start();
            }
        } catch (Exception ex) {
        }
    }

    public static String fondo(int pista, int vol, boolean activa) {
        activarClicks();
        if (!activa || vol <= 0) {
            parar();
            return null;
        }
        pista = Math.max(0, Math.min(5, pista));
        volumen = vol;
        if (sonando == pista && clip != null && clip.isActive()) {
            aplicar(clip, volumen);
            return null;
        }
        parar();
        try {
            AudioInputStream in = abrir(bases[pista]);
            if (in == null) {
                return "No encuentro " + bases[pista] + ".mp3 ni .wav en Sonidos";
            }
            clip = AudioSystem.getClip();
            clip.open(aPcm(in));
            aplicar(clip, volumen);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();
            sonando = pista;
            return null;
        } catch (Exception ex) {
            sonando = -1;
            return "No se pudo reproducir " + bases[pista] + "\n" + ex.getMessage();
        }
    }

    public static String preview(int cual, int vol) {
        return fondo(cual, vol, true);
    }

    public static void volumen(int vol) {
        volumen = Math.max(0, Math.min(100, vol));
        if (volumen <= 0) {
            parar();
            return;
        }
        aplicar(clip, volumen);
    }

    public static void parar() {
        sonando = -1;
        if (clip != null) {
            try {
                clip.stop();
                clip.close();
            } catch (Exception ex) {
            }
            clip = null;
        }
    }

    private static void activarClicks() {
        if (oyente) {
            return;
        }
        oyente = true;
        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            public void eventDispatched(AWTEvent e) {
                if (!(e instanceof MouseEvent)) {
                    return;
                }
                MouseEvent m = (MouseEvent) e;
                if (m.getID() == MouseEvent.MOUSE_PRESSED && m.getSource() instanceof AbstractButton) {
                    click();
                }
            }
        }, AWTEvent.MOUSE_EVENT_MASK);
    }

    private static void tocarAhora(String nombre, int tipo, int vol) {
        if (vol <= 0) {
            return;
        }
        try {
            AudioInputStream listo;
            AudioInputStream archivo = abrir(nombre);
            if (archivo != null) {
                listo = aPcm(archivo);
            } else {
                byte[] pcm = sndClick();
                if (tipo == 2) {
                    pcm = sndCorte();
                } else if (tipo == 3) {
                    pcm = sndComer();
                } else if (tipo == 4) {
                    pcm = sndEstrella();
                } else if (tipo == 5) {
                    pcm = sndBurbuja();
                } else if (tipo == 6) {
                    pcm = sndPico();
                } else if (tipo == 7) {
                    pcm = sndTiempo();
                }
                AudioFormat af = new AudioFormat(SR, 16, 1, true, false);
                listo = new AudioInputStream(new ByteArrayInputStream(pcm), af, pcm.length / 2);
            }
            Clip uno = AudioSystem.getClip();
            uno.open(listo);
            aplicar(uno, vol);
            uno.start();
        } catch (Exception ex) {
        }
    }

    private static byte[] sndClick() {
        int n = (int) (SR * 0.05);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) {
            double e = 1 - (i / (double) n);
            s[i] = (Math.sin(2 * Math.PI * 1400 * i / SR) * 0.7 + (Math.random() * 2 - 1) * 0.3) * e;
        }
        return muestras(s);
    }

    private static byte[] sndCorte() {
        int n = (int) (SR * 0.22);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            double e = Math.pow(1 - t, 1.4);
            double hz = 900 - t * 700;
            s[i] = ((Math.random() * 2 - 1) * 0.65 + Math.sin(2 * Math.PI * hz * i / SR) * 0.35) * e;
        }
        return muestras(s);
    }

    private static byte[] sndComer() {
        int n = (int) (SR * 0.55);
        double[] s = new double[n];
        int[] golpes = {(int) (SR * 0.02), (int) (SR * 0.18), (int) (SR * 0.34)};
        for (int g : golpes) {
            int largo = (int) (SR * 0.11);
            for (int i = 0; i < largo && g + i < n; i++) {
                double e = Math.pow(1 - (i / (double) largo), 1.2);
                s[g + i] += ((Math.random() * 2 - 1) * 0.8 + Math.sin(2 * Math.PI * 180 * i / SR) * 0.4) * e;
            }
        }
        return muestras(s);
    }

    private static byte[] sndEstrella() {
        int n = (int) (SR * 0.16);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) {
            double e = 1 - (i / (double) n);
            s[i] = Math.sin(2 * Math.PI * (880 + i * 4) * i / SR) * e * 0.7;
        }
        return muestras(s);
    }

    private static byte[] sndBurbuja() {
        int n = (int) (SR * 0.14);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) {
            double e = Math.pow(1 - (i / (double) n), 1.5);
            s[i] = Math.sin(2 * Math.PI * (400 + i) * i / SR) * e * 0.6;
        }
        return muestras(s);
    }

    private static byte[] sndPico() {
        int n = (int) (SR * 0.18);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) {
            double e = Math.pow(1 - (i / (double) n), 1.2);
            s[i] = ((Math.random() * 2 - 1) * 0.5 + Math.sin(2 * Math.PI * 180 * i / SR) * 0.5) * e;
        }
        return muestras(s);
    }

    private static byte[] sndTiempo() {
        int n = (int) (SR * 0.28);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) {
            double e = i < n / 2 ? 1 : 1 - ((i - n / 2.0) / (n / 2.0));
            s[i] = Math.sin(2 * Math.PI * 660 * i / SR) * e * 0.5;
        }
        return muestras(s);
    }

    private static byte[] muestras(double[] s) {
        byte[] b = new byte[s.length * 2];
        for (int i = 0; i < s.length; i++) {
            double x = s[i];
            if (x > 1) {
                x = 1;
            }
            if (x < -1) {
                x = -1;
            }
            int v = (int) (x * 26000);
            b[i * 2] = (byte) (v & 255);
            b[i * 2 + 1] = (byte) ((v >> 8) & 255);
        }
        return b;
    }

    private static AudioInputStream abrir(String base) throws Exception {
        String[] nombres = {base + ".mp3", base + ".wav"};
        for (String nombre : nombres) {
            String[] rutas = {"/Sonidos/" + nombre, "/sonidos/" + nombre};
            for (String r : rutas) {
                java.net.URL url = Sonido.class.getResource(r);
                if (url != null) {
                    return AudioSystem.getAudioInputStream(new BufferedInputStream(url.openStream()));
                }
            }
            File a = new File("Sonidos", nombre);
            if (!a.exists()) {
                a = new File("sonidos", nombre);
            }
            if (a.exists()) {
                return AudioSystem.getAudioInputStream(a);
            }
        }
        return null;
    }

    private static AudioInputStream aPcm(AudioInputStream in) throws Exception {
        AudioFormat base = in.getFormat();
        if (base.getEncoding().equals(AudioFormat.Encoding.PCM_SIGNED) && base.getSampleSizeInBits() == 16) {
            return in;
        }
        AudioFormat pcm = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                base.getSampleRate(),
                16,
                base.getChannels(),
                base.getChannels() * 2,
                base.getSampleRate(),
                false);
        AudioInputStream dec = AudioSystem.getAudioInputStream(pcm, in);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = dec.read(buf)) != -1) {
            bos.write(buf, 0, n);
        }
        byte[] datos = bos.toByteArray();
        return new AudioInputStream(new ByteArrayInputStream(datos), pcm, datos.length / pcm.getFrameSize());
    }

    private static void aplicar(Clip c, int vol) {
        if (c == null || !c.isOpen()) {
            return;
        }
        try {
            FloatControl g = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
            float db = vol <= 0 ? g.getMinimum() : (float) (20.0 * Math.log10(vol / 100.0));
            db = Math.max(g.getMinimum(), Math.min(g.getMaximum(), db));
            g.setValue(db);
        } catch (Exception ex) {
        }
    }
}