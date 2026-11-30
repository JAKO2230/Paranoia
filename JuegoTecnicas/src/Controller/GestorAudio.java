package Controller;

public class GestorAudio {

    private static final String CARPETA_SONIDOS = "sounds/";

    private static ReproductorAudio musicaActual;
    private static String musicaActualNombre = "";


    public static synchronized void reproducirMusica(String nombreArchivo, float volumenDb) {
        if (musicaActual != null && musicaActualNombre.equals(nombreArchivo)) {
            return;
        }

        detenerMusica();

        musicaActual = new ReproductorAudio(CARPETA_SONIDOS + nombreArchivo, true, volumenDb);
        musicaActualNombre = nombreArchivo;

        Thread hiloMusica = new Thread(musicaActual, "Hilo-Musica-" + nombreArchivo);
        hiloMusica.setDaemon(true);
        hiloMusica.start();
    }


    public static void reproducirEfecto(String nombreArchivo, float volumenDb) {
        ReproductorAudio efecto = new ReproductorAudio(CARPETA_SONIDOS + nombreArchivo, false, volumenDb);
        Thread hiloEfecto = new Thread(efecto, "Hilo-SFX-" + nombreArchivo);
        hiloEfecto.setDaemon(true);
        hiloEfecto.start();
    }


    public static synchronized void detenerMusica() {
        if (musicaActual != null) {
            musicaActual.detener();
            musicaActual = null;
            musicaActualNombre = "";
        }
    }
}
