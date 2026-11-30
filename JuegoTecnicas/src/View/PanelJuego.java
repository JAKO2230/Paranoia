package View;

import Model.Juego;
import Model.Laberinto;
import util.AnimacionEntidad;
import util.Recursos;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.InputStream;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanelJuego extends JPanel {

    private static final int TAM = 32;
    private static final int ALTO_HUD = 60;

    private static final Color COLOR_HUD = new Color(14, 17, 24);
    private static final Color COLOR_BORDE = new Color(75, 85, 105);
    private static final Color COLOR_ACENTO = new Color(235, 185, 80);

    private Juego juego;
    private JLabel labelTiempo;
    private String textoModo;
    private Font fuenteBase;

    private Image piso;
    private Image piso2;
    private Image pared;
    private Image cofreCerrado;
    private Image cofreAbierto;
    private Image salida;

    private AnimacionEntidad animHumano;
    private AnimacionEntidad animMonstruo;
    private volatile int frameActual = 0;

    public PanelJuego() {


        fuenteBase = cargarFuentePersonalizada("assets/fuentes/Silkscreen-Bold.ttf");
        textoModo = "";

        labelTiempo = new JLabel("TIEMPO 00:00");
        labelTiempo.setForeground(COLOR_ACENTO);
        labelTiempo.setFont(getFuente(12f));
        labelTiempo.setBounds(635, 18, 155, 25);
        add(labelTiempo);



        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.BLACK);
        setLayout(null);
        setFocusable(true);


        piso = Recursos.cargarImagen("assets/tiles/pisow3.JPG");
        piso2 = Recursos.cargarImagen("assets/tiles/pisow4.JPG");
        pared = Recursos.cargarImagen("assets/tiles/tile_pared2.JPG");
        cofreCerrado = Recursos.cargarImagen("assets/sprites/objetos/cofre_cerrado.png");
        cofreAbierto = Recursos.cargarImagen("assets/sprites/objetos/cofre_abierto.png");
        salida = Recursos.cargarImagen("assets/sprites/objetos/salida.png");

        animHumano = new AnimacionEntidad("assets/spritesjugador");
        animMonstruo = new AnimacionEntidad("assets/spritesenemigo");

        iniciarHiloAnimacion();
    }

    private Font cargarFuentePersonalizada(String ruta) {
        try {
            InputStream is = getClass().getResourceAsStream("../Resources/" + ruta);
            if (is == null) {
                is = getClass().getClassLoader().getResourceAsStream(ruta);
            }
            if (is == null) {
                java.io.File archivo = new java.io.File("Resources/" + ruta);
                if (archivo.exists()) {
                    is = new java.io.FileInputStream(archivo);
                }
            }
            if (is != null) {
                Font fuente = Font.createFont(Font.TRUETYPE_FONT, is);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(fuente);
                is.close();
                return fuente;
            }
        } catch (Exception e) {
            System.err.println("Error cargando fuente: " + e.getMessage());
        }
        return new Font("Monospaced", Font.BOLD, 14);
    }

    private Font getFuente(float tamano) {
        return fuenteBase.deriveFont(Font.PLAIN, tamano);
    }

    private void iniciarHiloAnimacion() {
        Thread hiloAnimacion = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(130);
                    frameActual++;
                    repaint();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        hiloAnimacion.setDaemon(true);
        hiloAnimacion.start();
    }
    public void setJuego(Juego juego) {
        this.juego = juego;
        repaint();
    }

    public void setModo(String texto) {
        textoModo = texto;
        repaint();
    }

    public void actualizarTiempo(int segundos) {
        int minutos = segundos / 60;
        int resto = segundos % 60;
        labelTiempo.setText("TIEMPO " + String.format("%02d:%02d", minutos, resto));
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);


        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getWidth(), getHeight());

        if (juego == null) {
            g2.setColor(Color.WHITE);
            g2.setFont(getFuente(16f));
            g2.drawString("CARGANDO NIVEL...", 290, 300);
            return;
        }

        dibujarHud(g2);

        Laberinto laberinto = juego.getLaberinto();
        for (int y = 0; y < laberinto.getFilas(); y++) {
            for (int x = 0; x < laberinto.getColumnas(); x++) {
                char celda = laberinto.getCelda(x, y);
                int px = x * TAM;
                int py = y * TAM + ALTO_HUD;

                if (celda == '#') {
                    dibujarPared(g2, px, py, x, y);
                } else {
                    dibujarPiso(g2, px, py, x, y);
                }


                if (celda == 'C') {
                    dibujarCofre(g2, px, py);
                } else if (celda == 'S') {
                    dibujarSalida(g2, px, py);
                } else if (celda == 'V') {
                    dibujarItemVida(g2, px, py);
                } else if (celda == 'B') {
                    dibujarItemBomba(g2, px, py);
                } else if (celda == 'E') {
                    dibujarItemEscudo(g2, px, py);
                }

            }
        }

        dibujarMonstruo(g2);
        dibujarHumano(g2);
    }


    private void dibujarHud(Graphics2D g) {
        g.setColor(COLOR_HUD);
        g.fillRect(0, 0, getWidth(), ALTO_HUD);
        g.fillRect(0, 540, getWidth(), 60);

        g.setColor(COLOR_BORDE);
        g.setStroke(new BasicStroke(2));
        g.drawLine(0, ALTO_HUD - 1, getWidth(), ALTO_HUD - 1);
        g.drawLine(0, 540, getWidth(), 540);

        // --- BARRA SUPERIOR ---
        g.setFont(getFuente(12f));
        g.setColor(Color.WHITE);
        g.drawString("NVL " + juego.getNivelActual() + "/6", 16, 35);

        int vidas = juego.getVidas();
        for (int i = 0; i < 3; i++) {
            int cx = 112 + (i * 22);
            int cy = 23;
            g.setColor(i < vidas ? new Color(235, 65, 75) : new Color(55, 60, 72));
            g.fillRect(cx + 2, cy, 5, 4);
            g.fillRect(cx + 9, cy, 5, 4);
            g.fillRect(cx, cy + 3, 16, 5);
            g.fillRect(cx + 2, cy + 8, 12, 3);
            g.fillRect(cx + 5, cy + 11, 6, 3);
            g.fillRect(cx + 7, cy + 14, 2, 2);
        }

        if (juego.isCofreAbierto()) {
            g.setColor(new Color(120, 235, 135));
            g.drawString("COFRE: OK", 198, 35);
        } else {
            g.setColor(COLOR_ACENTO);
            g.drawString("COFRE: NO", 198, 35);
        }


        g.setColor(Color.WHITE);
        g.drawString("PTS " + String.format("%04d", juego.getPuntaje()), 365, 35);



        // --- BARRA INFERIOR ---
        g.setFont(getFuente(11f));
        g.setColor(new Color(175, 185, 205));
        g.drawString("[ESC] MENU", 16, 575);

        if (juego.getBombas() > 0) {
            g.setColor(new Color(255, 140, 60));
            g.drawString("[ESPACIO] BOMBA:" + juego.getBombas(), 155, 575);
        } else {
            g.setColor(new Color(100, 110, 125));
            g.drawString("BOMBA:0", 155, 575);
        }

        // Controles y Modo abajo a la derecha
        g.setColor(new Color(220, 225, 235));
        g.drawString("MOV: WASD  |  " + textoModo.toUpperCase(), 470, 575);

    }




    private void dibujarPiso(Graphics g, int px, int py, int x, int y) {
        boolean variante = esPisoVariante(x, y);
        Image imagen = variante ? piso2 : piso;

        if (imagen == null) {
            imagen = variante ? piso : piso2;
        }

        if (imagen != null) {
            g.drawImage(imagen, px, py, TAM, TAM, this);
            return;
        }

        g.setColor(variante ? new Color(52, 46, 36) : new Color(38, 35, 33));
        g.fillRect(px, py, TAM, TAM);
        g.setColor(new Color(60, 55, 50));
        g.drawRect(px, py, TAM - 1, TAM - 1);

        if (variante) {
            g.setColor(new Color(80, 72, 58));
            g.fillOval(px + 7, py + 9, 4, 3);
            g.fillOval(px + 20, py + 19, 5, 4);
        }
    }

    private boolean esPisoVariante(int x, int y) {
        int h = x * 374761393 + y * 668265263 + juego.getNivelActual() * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        h = h ^ (h >>> 16);
        return Math.floorMod(h, 100) < 30;
    }

    private void dibujarPared(Graphics g, int px, int py, int x, int y) {
        if (pared != null) {
            g.drawImage(pared, px, py, TAM, TAM, this);
        } else {
            g.setColor(new Color(45, 55, 80));
            g.fillRect(px, py, TAM, TAM);
            g.setColor(new Color(80, 95, 130));
            g.drawRect(px + 1, py + 1, TAM - 3, TAM - 3);
            g.drawLine(px + 4, py + TAM / 2, px + TAM - 5, py + TAM / 2);
        }
    }

    private void dibujarCofre(Graphics g, int px, int py) {
        if (juego.isCofreAbierto() && cofreAbierto != null) {
            g.drawImage(cofreAbierto, px, py, TAM, TAM, this);
            return;
        }

        if (!juego.isCofreAbierto() && cofreCerrado != null) {
            g.drawImage(cofreCerrado, px, py, TAM, TAM, this);
            return;
        }

        if (juego.isCofreAbierto()) {
            g.setColor(new Color(120, 75, 30));
            g.fillRect(px + 5, py + 15, 22, 13);
            g.setColor(new Color(80, 45, 20));
            g.fillRect(px + 4, py + 5, 24, 7);
            g.setColor(new Color(240, 210, 90));
            g.fillRect(px + 14, py + 17, 4, 6);
        } else {
            g.setColor(new Color(120, 75, 30));
            g.fillRect(px + 5, py + 10, 22, 18);
            g.setColor(new Color(80, 45, 20));
            g.fillRect(px + 4, py + 7, 24, 7);
            g.setColor(new Color(240, 210, 90));
            g.fillRect(px + 14, py + 16, 4, 6);
        }
    }

    private void dibujarSalida(Graphics g, int px, int py) {
        if (salida != null) {
            g.drawImage(salida, px, py, TAM, TAM, this);
        } else {
            g.setColor(new Color(70, 70, 80));
            g.fillRect(px + 3, py + 3, 26, 29);
            g.setColor(new Color(150, 150, 160));
            g.drawRect(px + 5, py + 5, 22, 25);
        }


        if (juego.isCofreAbierto()) {
            g.setColor(new Color(80, 255, 100));
            g.drawRect(px + 1, py + 1, TAM - 3, TAM - 3);
        } else {
            g.setColor(new Color(180, 30, 30));
            g.fillRect(px + 10, py + 14, 12, 13);
            g.setColor(new Color(230, 200, 70));
            g.fillOval(px + 14, py + 18, 4, 4);
        }
    }

    private void dibujarItemVida(Graphics g, int px, int py) {
        int cx = px + 8;
        int cy = py + 9 + (frameActual % 2);
        g.setColor(new Color(240, 60, 80));
        g.fillRect(cx + 2, cy, 5, 4);
        g.fillRect(cx + 9, cy, 5, 4);
        g.fillRect(cx, cy + 3, 16, 5);
        g.fillRect(cx + 2, cy + 8, 12, 3);
        g.fillRect(cx + 5, cy + 11, 6, 3);
        g.fillRect(cx + 7, cy + 14, 2, 2);
    }

    private void dibujarItemBomba(Graphics g, int px, int py) {
        int offset = frameActual % 2;
        // Cuerpo negro de la bomba
        g.setColor(new Color(30, 35, 45));
        g.fillOval(px + 8, py + 10 + offset, 16, 16);
        g.setColor(new Color(90, 100, 120));
        g.drawOval(px + 8, py + 10 + offset, 16, 16);
        // Mecha y chispa naranja
        g.setColor(new Color(220, 180, 110));
        g.fillRect(px + 15, py + 6 + offset, 3, 5);
        g.setColor(frameActual % 2 == 0 ? new Color(255, 120, 30) : new Color(255, 230, 80));
        g.fillRect(px + 14, py + 3 + offset, 5, 4);
    }

    private void dibujarItemEscudo(Graphics g, int px, int py) {
        int cy = py + 7 + (frameActual % 2);
        int cx = px + 8;
        g.setColor(new Color(60, 180, 255));
        g.fillRect(cx, cy, 16, 10);
        g.fillRect(cx + 2, cy + 10, 12, 4);
        g.fillRect(cx + 5, cy + 14, 6, 3);
        g.setColor(new Color(180, 240, 255));
        g.drawRect(cx + 2, cy + 2, 11, 7);
    }

    private void dibujarHumano(Graphics g) {
        int px = juego.getHumanoX() * TAM;
        int py = juego.getHumanoY() * TAM + ALTO_HUD;
        String direccion = juego.getDireccionHumano();
        Image imagen = animHumano.getFrame(direccion, frameActual);

        if (juego.isHumanoInvulnerable() && (frameActual % 2 == 0)) {
            return;
        }


        if (juego.isEscudoActivo()) {
            g.setColor(new Color(70, 200, 255, 110));
            g.fillOval(px + 2, py + 2, TAM - 4, TAM - 4);
            g.setColor(new Color(140, 235, 255));
            g.drawOval(px + 2, py + 2, TAM - 4, TAM - 4);
        }


        if (imagen != null) {
            g.drawImage(imagen, px, py, TAM, TAM, this);
        } else {
            g.setColor(new Color(0, 0, 0, 120));
            g.fillOval(px + 5, py + 24, 22, 7);

            g.setColor(new Color(70, 130, 230));
            g.fillOval(px + 5, py + 5, 22, 24);

            g.setColor(new Color(255, 220, 180));
            g.fillOval(px + 10, py + 7, 12, 12);

            g.setColor(Color.WHITE);
            if (direccion.equals("izquierda")) {
                g.fillOval(px + 10, py + 11, 3, 3);
            } else if (direccion.equals("derecha")) {
                g.fillOval(px + 19, py + 11, 3, 3);
            } else if (direccion.equals("arriba")) {
                g.fillOval(px + 13, py + 9, 3, 3);
                g.fillOval(px + 18, py + 9, 3, 3);
            } else {
                g.fillOval(px + 12, py + 13, 3, 3);
                g.fillOval(px + 17, py + 13, 3, 3);
            }
        }
    }

    private void dibujarMonstruo(Graphics g) {
        int px = juego.getMonstruoX() * TAM;
        int py = juego.getMonstruoY() * TAM + ALTO_HUD;
        String direccion = juego.getDireccionMonstruo();
        Image imagen = animMonstruo.getFrame(direccion, frameActual);

        if (imagen != null) {
            g.drawImage(imagen, px, py, TAM, TAM, this);
        } else {
            g.setColor(new Color(0, 0, 0, 120));
            g.fillOval(px + 5, py + 24, 22, 7);

            g.setColor(new Color(150, 30, 150));
            g.fillOval(px + 4, py + 6, 24, 23);

            g.setColor(new Color(90, 20, 90));
            g.fillRect(px + 7, py + 2, 5, 8);
            g.fillRect(px + 20, py + 2, 5, 8);

            g.setColor(new Color(255, 230, 40));
            g.fillOval(px + 10, py + 13, 5, 5);
            g.fillOval(px + 18, py + 13, 5, 5);
        }


    }
}
