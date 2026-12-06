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
        tocar("click", 1, volEfecto);
    }

    public static void corte() {
        tocar("corte", 2, volEfecto);
    }

    public static void comer() {
        tocar("comer", 3, volEfecto);
    }

    public static void efecto(int vol) {
        tocar("click", 1, vol);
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

    private static void tocar(String nombre, int tipo, int vol) {
        if (vol <= 0) {
            return;
        }
        final int v = vol;
        new Thread(() -> {
            try {
                AudioInputStream listo;
                AudioInputStream archivo = abrir(nombre);
                if (archivo != null) {
                    listo = aPcm(archivo);
                } else {
                    byte[] pcm = tipo == 1 ? sndClick() : tipo == 2 ? sndCorte() : sndComer();
                    AudioFormat af = new AudioFormat(SR, 16, 1, true, false);
                    listo = new AudioInputStream(new ByteArrayInputStream(pcm), af, pcm.length / 2);
                }
                Clip uno = AudioSystem.getClip();
                uno.open(listo);
                aplicar(uno, v);
                uno.start();
            } catch (Exception ex) {
            }
        }).start();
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