package Controller;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;

public class ReproductorAudio implements Runnable {

    private final String rutaRelativa;
    private final boolean enBucle;
    private final float volumenDb;
    private volatile Clip clip;
    private volatile boolean cancelado = false;

    public ReproductorAudio(String rutaRelativa, boolean enBucle, float volumenDb) {
        this.rutaRelativa = rutaRelativa;
        this.enBucle = enBucle;
        this.volumenDb = volumenDb;
    }

    @Override
    public void run() {
        try {
            if (cancelado) {
                return;
            }

            InputStream is = obtenerStreamAudio(rutaRelativa);
            if (is == null || cancelado) {
                if (is == null) {
                    System.err.println("No se encontró el archivo de audio: " + rutaRelativa);
                }
                return;
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(new BufferedInputStream(is));
            if (cancelado) {
                audioIn.close();
                return;
            }

            Clip nuevoClip = AudioSystem.getClip();
            nuevoClip.open(audioIn);


            if (cancelado) {
                nuevoClip.close();
                return;
            }

            this.clip = nuevoClip;
            ajustarVolumen(volumenDb);

            if (enBucle) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                clip.addLineListener(
                        evento -> {
                            if (evento.getType() == LineEvent.Type.STOP) {
                                detener();
                            }
                        });
            }

            clip.start();

        } catch (Exception e) {
            if (!cancelado) {
                System.err.println("Error al reproducir audio: " + rutaRelativa);
                e.printStackTrace();
            }
        }
    }

    private InputStream obtenerStreamAudio(String ruta) {
        InputStream is = getClass().getResourceAsStream("/Resources/" + ruta);
        if (is == null) {
            is = getClass().getClassLoader().getResourceAsStream(ruta);
        }
        if (is == null) {
            File archivo = new File("src/Resources/" + ruta);
            if (!archivo.exists()) {
                archivo = new File("Resources/" + ruta);
            }
            if (archivo.exists()) {
                try {
                    is = new FileInputStream(archivo);
                } catch (Exception ignored) {
                }
            }
        }
        return is;
    }

    public synchronized void detener() {
        cancelado = true;
        if (clip != null) {
            try {
                if (clip.isRunning()) {
                    clip.stop();
                }
                clip.close();
            } catch (Exception ignored) {
            } finally {
                clip = null;
            }
        }
    }

    private void ajustarVolumen(float db) {
        if (clip != null && clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float valorSeguro = Math.max(control.getMinimum(), Math.min(control.getMaximum(), db));
            control.setValue(valorSeguro);
        }
    }
}
