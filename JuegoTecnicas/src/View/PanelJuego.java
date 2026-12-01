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
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.io.InputStream;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanelJuego extends JPanel {

    // Ahora cada casilla es un rombo (vista isometrica)
    private static final int TAM = 45;        // ancho del rombo
    private static final int ALTO_TILE = 20;  // alto del rombo
    private static final int ALTO_PARED = 15; // altura de las paredes

    private static final int TAM_ITEM = 26;

    // El cofre y la puerta usan el mismo tamano de base.
    private static final int ANCHO_OBJETO = 20;
    private static final int FONDO_OBJETO = 10;
    private static final int TAM_OBJETO = 56;

    private static final int ALTO_HUD = 75;

    // Punto de la pantalla donde empieza el mapa
    private static final int ORIGEN_X = 310;
    private static final int ORIGEN_Y = 142;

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
    private Image salida_abierta;
    private Image salida_cerrada;

    private Image escudo;
    private Image bomba;
    private Image vida;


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
        salida_abierta = Recursos.cargarImagen("assets/sprites/objetos/salida_abierta.png");
        salida_cerrada = Recursos.cargarImagen("assets/sprites/objetos/salida_cerrada.png");

        escudo = Recursos.cargarImagen("assets/sprites/objetos/escudo.png");
        bomba = Recursos.cargarImagen("assets/sprites/objetos/bomba.png");
        vida = Recursos.cargarImagen("assets/sprites/objetos/corazon.png");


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
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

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
        int filas = laberinto.getFilas();
        int columnas = laberinto.getColumnas();


        // Primero dibujamos todo el piso para que no tape los objetos.
        for (int y = 0; y < filas; y++) {
            for (int x = 0; x < columnas; x++) {
                if (laberinto.getCelda(x, y) != '#') {
                    dibujarPiso(g2, isoX(x, y), isoY(x, y), x, y);
                }
            }
        }

        // Después dibujamos paredes, objetos y personajes por profundidad.
        for (int suma = 0; suma <= (filas - 1) + (columnas - 1); suma++) {
            for (int y = 0; y < filas; y++) {
                int x = suma - y;
                if (x < 0 || x >= columnas) {
                    continue;
                }

                char celda = laberinto.getCelda(x, y);
                int cx = isoX(x, y);
                int cy = isoY(x, y);

                if (celda == '#') {
                    dibujarPared(g2, cx, cy);
                }

                if (celda == 'C') {
                    dibujarCofre(g2, cx, cy);
                } else if (celda == 'S') {
                    dibujarSalida(g2, cx, cy);
                } else if (celda == 'V') {
                    dibujarItemVida(g2, cx, cy);
                } else if (celda == 'B') {
                    dibujarItemBomba(g2, cx, cy);
                } else if (celda == 'E') {
                    dibujarItemEscudo(g2, cx, cy);
                }


                if (x == juego.getHumanoX() && y == juego.getHumanoY()) {
                    dibujarHumano(g2, cx, cy);
                }
                if (x == juego.getMonstruoX() && y == juego.getMonstruoY()) {
                    dibujarMonstruo(g2, cx, cy);
                }
            }
        }
    }


    private int isoX(int x, int y) {
        return ORIGEN_X + (x - y) * (TAM / 2);
    }

    private int isoY(int x, int y) {
        return ORIGEN_Y + (x + y) * (ALTO_TILE / 2);
    }

    private Polygon crearRombo(int cx, int cy, int subida) {
        Polygon rombo = new Polygon();
        rombo.addPoint(cx, cy - (ALTO_TILE / 2) - subida);
        rombo.addPoint(cx + (TAM / 2), cy - subida);
        rombo.addPoint(cx, cy + (ALTO_TILE / 2) - subida);
        rombo.addPoint(cx - (TAM / 2), cy - subida);
        return rombo;
    }

    private void dibujarTextura(Graphics2D g, Image imagen, Polygon rombo, int cx, int cy, int subida) {
        Shape clipViejo = g.getClip();
        g.setClip(rombo);
        g.drawImage(imagen, cx - (TAM / 2), cy - (ALTO_TILE / 2) - subida, TAM, ALTO_TILE, this);
        g.setClip(clipViejo);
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

    private void dibujarPiso(Graphics2D g, int cx, int cy, int x, int y) {
        boolean variante = esPisoVariante(x, y);
        Image imagen = variante ? piso2 : piso;

        if (imagen == null) {
            imagen = variante ? piso : piso2;
        }

        Polygon rombo = crearRombo(cx, cy, 0);

        if (imagen != null) {
            dibujarTextura(g, imagen, rombo, cx, cy, 0);
        } else {
            g.setColor(variante ? new Color(52, 46, 36) : new Color(38, 35, 33));
            g.fill(rombo);
        }

        g.setColor(new Color(15, 15, 20));
        g.draw(rombo);
    }

    private boolean esPisoVariante(int x, int y) {
        int h = x * 374761393 + y * 668265263 + juego.getNivelActual() * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        h = h ^ (h >>> 16);
        return Math.floorMod(h, 100) < 30;
    }

    private void dibujarPared(Graphics2D g, int cx, int cy) {
        int mitadAncho = TAM / 2;
        int mitadAlto = ALTO_TILE / 2;

        // Cara de la izquierda de la pared
        Polygon caraIzquierda = new Polygon();
        caraIzquierda.addPoint(cx - mitadAncho, cy - ALTO_PARED);
        caraIzquierda.addPoint(cx, cy + mitadAlto - ALTO_PARED);
        caraIzquierda.addPoint(cx, cy + mitadAlto);
        caraIzquierda.addPoint(cx - mitadAncho, cy);
        g.setColor(new Color(46, 56, 80));
        g.fill(caraIzquierda);

        // Cara de la derecha de la pared
        Polygon caraDerecha = new Polygon();
        caraDerecha.addPoint(cx, cy + mitadAlto - ALTO_PARED);
        caraDerecha.addPoint(cx + mitadAncho, cy - ALTO_PARED);
        caraDerecha.addPoint(cx + mitadAncho, cy);
        caraDerecha.addPoint(cx, cy + mitadAlto);
        g.setColor(new Color(70, 84, 115));
        g.fill(caraDerecha);

        // Tapa de la pared (el rombo de arriba)
        Polygon tapa = crearRombo(cx, cy, ALTO_PARED);
        if (pared != null) {
            dibujarTextura(g, pared, tapa, cx, cy, ALTO_PARED);
        } else {
            g.setColor(new Color(90, 105, 145));
            g.fill(tapa);
        }

        // Oscurezco un poco la tapa para que la pared no se confunda con el piso
        g.setColor(new Color(15, 20, 40, 90));
        g.fill(tapa);

        g.setColor(new Color(22, 28, 42));
        g.draw(tapa);
        g.draw(caraIzquierda);
        g.draw(caraDerecha);
    }

    // Dibuja un objeto con su imagen, apoyado sobre la casilla isometrica.
    private void dibujarObjeto(Graphics2D g, Image imagen, int cx, int cy) {
        // Sombra en forma de rombo achatado.
        g.setColor(new Color(0, 0, 0, 110));
        g.fillOval(cx - 22, cy - 4, 44, 10);

        int x = cx - TAM_OBJETO / 2;
        int y = cy - TAM_OBJETO + 6;
        g.drawImage(imagen, x, y, TAM_OBJETO, TAM_OBJETO, this);
    }

    private void dibujarCofre(Graphics2D g, int cx, int cy) {
        Image imagen = cofreCerrado;
        if (juego.isCofreAbierto()) {
            imagen = cofreAbierto;
        }

        // Si las imagenes cargan, se usan tal cual (ya tienen perspectiva 3D).
        if (imagen != null) {
            dibujarObjeto(g, imagen, cx, cy);
            return;
        }

        int ancho = ANCHO_OBJETO;
        int fondo = FONDO_OBJETO;
        int altoCuerpo = 22;
        int altoTapa = 8;

        Color maderaOscura = new Color(82, 50, 27);
        Color maderaClara = new Color(120, 76, 40);
        Color maderaTapa = new Color(145, 96, 52);
        Color metal = new Color(78, 84, 95);
        Color borde = new Color(35, 22, 14);

        g.setColor(new Color(0, 0, 0, 110));
        g.fillOval(cx - 20, cy - 4, 40, 10);

        if (juego.isCofreAbierto()) {
            // La tapa queda levantada atras del cofre.
            Polygon tapa = new Polygon();
            tapa.addPoint(cx - ancho, cy - altoCuerpo);
            tapa.addPoint(cx, cy - fondo - altoCuerpo);
            tapa.addPoint(cx, cy - fondo - altoCuerpo - 18);
            tapa.addPoint(cx - ancho, cy - altoCuerpo - 18);
            g.setColor(new Color(100, 62, 32));
            g.fill(tapa);
            g.setColor(borde);
            g.draw(tapa);

            // Refuerzo de metal de la tapa abierta.
            Polygon banda = new Polygon();
            banda.addPoint(cx - ancho + 4, cy - altoCuerpo - 2);
            banda.addPoint(cx - 4, cy - fondo - altoCuerpo - 2);
            banda.addPoint(cx - 4, cy - fondo - altoCuerpo - 18);
            banda.addPoint(cx - ancho + 4, cy - altoCuerpo - 18);
            g.setColor(metal);
            g.fill(banda);
            g.setColor(borde);
            g.draw(banda);

            // Cuerpo del cofre.
            dibujarCara(g, cx - ancho, cy, cx, cy + fondo, altoCuerpo, maderaOscura, borde);
            dibujarCara(g, cx, cy + fondo, cx + ancho, cy, altoCuerpo, maderaClara, borde);

            // Interior abierto.
            dibujarRombo(g, cx, cy - altoCuerpo, ancho, fondo, new Color(30, 19, 12), borde);

            // Brillo y monedas.
            g.setColor(new Color(255, 200, 80, 60));
            g.fillOval(cx - 14, cy - altoCuerpo - 6, 28, 12);
            g.setColor(new Color(235, 190, 70));
            g.fillOval(cx - 6, cy - altoCuerpo - 1, 6, 3);
            g.fillOval(cx + 1, cy - altoCuerpo - 4, 5, 3);
            g.fillOval(cx - 1, cy - altoCuerpo + 2, 4, 2);
        } else {
            // Cuerpo del cofre cerrado.
            dibujarCara(g, cx - ancho, cy, cx, cy + fondo, altoCuerpo, maderaOscura, borde);
            dibujarCara(g, cx, cy + fondo, cx + ancho, cy, altoCuerpo, maderaClara, borde);

            dibujarBanda(g, cx - ancho, cy, cx, cy + fondo, altoCuerpo, 0.32, 0.44, metal);
            dibujarBanda(g, cx, cy + fondo, cx + ancho, cy, altoCuerpo, 0.56, 0.68, metal);

            // Tapa cerrada.
            dibujarCara(g, cx - ancho, cy - altoCuerpo, cx, cy + fondo - altoCuerpo, altoTapa, maderaOscura, borde);
            dibujarCara(g, cx, cy + fondo - altoCuerpo, cx + ancho, cy - altoCuerpo, altoTapa, maderaClara, borde);

            dibujarBanda(g, cx - ancho, cy - altoCuerpo, cx, cy + fondo - altoCuerpo, altoTapa, 0.32, 0.44, metal);
            dibujarBanda(g, cx, cy + fondo - altoCuerpo, cx + ancho, cy - altoCuerpo, altoTapa, 0.56, 0.68, metal);

            // Parte de arriba de la tapa.
            dibujarRombo(g, cx, cy - altoCuerpo - altoTapa, ancho, fondo, maderaTapa, borde);

            // Candado dorado en la esquina de adelante.
            int lx = cx;
            int ly = cy + fondo - altoCuerpo;
            g.setColor(new Color(235, 190, 70));
            g.fillRect(lx - 4, ly - 9, 8, 9);
            g.setColor(new Color(80, 60, 20));
            g.drawRect(lx - 4, ly - 9, 8, 9);
            g.fillOval(lx - 1, ly - 6, 2, 3);
        }
    }

    private void dibujarSalida(Graphics2D g, int cx, int cy) {
        Image imagen = salida_cerrada;
        if (juego.isCofreAbierto()) {
            imagen = salida_abierta;
        }

        // La puerta usa su imagen y queda del mismo tamano que el cofre.
        if (imagen != null) {
            dibujarObjeto(g, imagen, cx, cy);
            return;
        }

        int ancho = ANCHO_OBJETO;
        int fondo = FONDO_OBJETO;
        int alto = 36;

        Color metalOscuro = new Color(38, 47, 70);
        Color metalMedio = new Color(55, 68, 96);
        Color metalClaro = new Color(125, 140, 175);
        Color dorado = new Color(240, 190, 70);
        Color borde = new Color(20, 26, 40);
        Color hueco = new Color(8, 10, 18);

        g.setColor(new Color(0, 0, 0, 110));
        g.fillOval(cx - 20, cy - 4, 40, 10);

        // Caras del bloque de la puerta.
        dibujarCara(g, cx - ancho, cy, cx, cy + fondo, alto, metalOscuro, borde);
        dibujarCara(g, cx, cy + fondo, cx + ancho, cy, alto, metalMedio, borde);

        // Detalles de la cara izquierda.
        g.setColor(new Color(30, 38, 58));
        g.drawLine(cx - ancho + 4, cy - 10, cx - 2, cy + fondo - 10);
        g.drawLine(cx - ancho + 4, cy - 22, cx - 2, cy + fondo - 22);

        // Techo.
        dibujarRombo(g, cx, cy - alto, ancho, fondo, metalClaro, borde);

        // Marco de la puerta sobre la cara derecha.
        dibujarPanelCara(g, cx, cy + fondo, cx + ancho, cy, 0.06, 0.94, 0, 3, alto, metalClaro);

        if (juego.isCofreAbierto()) {
            // Hueco abierto con una luz al fondo.
            dibujarPanelCara(g, cx, cy + fondo, cx + ancho, cy, 0.12, 0.88, 3, 8, alto, hueco);

            // Umbral iluminado.
            dibujarPanelCara(g, cx, cy + fondo, cx + ancho, cy, 0.12, 0.88, 3, alto - 6, alto,
                    new Color(255, 170, 60, 170));
        } else {
            // Dos hojas cerradas.
            dibujarPanelCara(g, cx, cy + fondo, cx + ancho, cy, 0.12, 0.49, 3, 8, alto,
                    new Color(85, 115, 165), dorado);
            dibujarPanelCara(g, cx, cy + fondo, cx + ancho, cy, 0.51, 0.88, 3, 8, alto,
                    new Color(85, 115, 165), dorado);

            // Linea del medio y candado.
            int mx = cx + ancho / 2;
            int my = cy + fondo / 2;
            g.setColor(new Color(20, 26, 40));
            g.drawLine(mx, my - 3, mx, my - (alto - 8));

            g.setColor(dorado);
            g.fillRect(mx - 4, my - 10, 8, 7);
            g.setColor(new Color(80, 60, 20));
            g.drawRect(mx - 4, my - 10, 8, 7);
        }

        // Luz de arriba de la puerta.
        dibujarPanelCara(g, cx, cy + fondo, cx + ancho, cy, 0.24, 0.76, alto - 8, 4, alto, dorado);
    }

    // Dibuja una cara vertical de un objeto isometrico.
    private void dibujarCara(Graphics2D g, int x1, int y1, int x2, int y2,
                             int alto, Color color, Color borde) {
        Polygon cara = new Polygon();
        cara.addPoint(x1, y1);
        cara.addPoint(x2, y2);
        cara.addPoint(x2, y2 - alto);
        cara.addPoint(x1, y1 - alto);

        g.setColor(color);
        g.fill(cara);
        g.setColor(borde);
        g.draw(cara);
    }

    // Dibuja un rombo (la tapa de arriba de un objeto).
    private void dibujarRombo(Graphics2D g, int cx, int cy, int ancho, int fondo,
                              Color color, Color borde) {
        Polygon rombo = new Polygon();
        rombo.addPoint(cx, cy - fondo);
        rombo.addPoint(cx + ancho, cy);
        rombo.addPoint(cx, cy + fondo);
        rombo.addPoint(cx - ancho, cy);

        g.setColor(color);
        g.fill(rombo);
        g.setColor(borde);
        g.draw(rombo);
    }

    // Dibuja una banda de metal sobre una cara.
    private void dibujarBanda(Graphics2D g, int x1, int y1, int x2, int y2,
                              int alto, double desde, double hasta, Color color) {
        int bx1 = (int) (x1 + (x2 - x1) * desde);
        int by1 = (int) (y1 + (y2 - y1) * desde);
        int bx2 = (int) (x1 + (x2 - x1) * hasta);
        int by2 = (int) (y1 + (y2 - y1) * hasta);

        Polygon banda = new Polygon();
        banda.addPoint(bx1, by1);
        banda.addPoint(bx2, by2);
        banda.addPoint(bx2, by2 - alto);
        banda.addPoint(bx1, by1 - alto);

        g.setColor(color);
        g.fill(banda);
    }

    // Dibuja un panel recortado sobre una cara (para la puerta).
    private void dibujarPanelCara(Graphics2D g, int x1, int y1, int x2, int y2,
                                  double desde, double hasta, int abajo, int arriba,
                                  int altoTotal, Color color) {
        dibujarPanelCara(g, x1, y1, x2, y2, desde, hasta, abajo, arriba, altoTotal,
                color, new Color(20, 26, 40));
    }

    private void dibujarPanelCara(Graphics2D g, int x1, int y1, int x2, int y2,
                                  double desde, double hasta, int abajo, int arriba,
                                  int altoTotal, Color color, Color borde) {
        int ax = (int) (x1 + (x2 - x1) * desde);
        int ay = (int) (y1 + (y2 - y1) * desde) - abajo;
        int bx = (int) (x1 + (x2 - x1) * hasta);
        int by = (int) (y1 + (y2 - y1) * hasta) - abajo;
        int altoPanel = altoTotal - arriba - abajo;

        Polygon panel = new Polygon();
        panel.addPoint(ax, ay);
        panel.addPoint(bx, by);
        panel.addPoint(bx, by - altoPanel);
        panel.addPoint(ax, ay - altoPanel);

        g.setColor(color);
        g.fill(panel);
        g.setColor(borde);
        g.draw(panel);
    }

    private void dibujarItemVida(Graphics g, int cxTile, int cyTile) {
        dibujarItem(g, vida, cxTile, cyTile);
    }

    private void dibujarItemBomba(Graphics g, int cxTile, int cyTile) {
        dibujarItem(g, bomba, cxTile, cyTile);
    }

    private void dibujarItemEscudo(Graphics g, int cxTile, int cyTile) {
        dibujarItem(g, escudo, cxTile, cyTile);
    }

    private void dibujarItem(Graphics g, Image imagen, int cx, int cy) {
        if (imagen == null) {
            return;
        }

        // Pequeño movimiento hacia arriba y hacia abajo.
        int movimiento = (int) (Math.sin(frameActual * 0.5) * 3);
        int px = cx - TAM_ITEM / 2;
        int py = cy - TAM_ITEM + 4 + movimiento;

        g.setColor(new Color(0, 0, 0, 100));
        g.fillOval(cx - 8, cy - 3, 16, 6);
        g.drawImage(imagen, px, py, TAM_ITEM, TAM_ITEM, this);
    }

    private void dibujarHumano(Graphics g, int cx, int cy) {
        int px = cx - (TAM / 2);
        int py = cy - TAM + (ALTO_TILE / 2);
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
            // Sombra en el piso para que no parezca que flota
            g.setColor(new Color(0, 0, 0, 90));
            g.fillOval(cx - 12, cy - 4, 24, 8);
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

    private void dibujarMonstruo(Graphics g, int cx, int cy) {
        int px = cx - (TAM / 2);
        int py = cy - TAM + (ALTO_TILE / 2);
        String direccion = juego.getDireccionMonstruo();
        Image imagen = animMonstruo.getFrame(direccion, frameActual);

        if (imagen != null) {
            g.setColor(new Color(0, 0, 0, 90));
            g.fillOval(cx - 12, cy - 4, 24, 8);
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
