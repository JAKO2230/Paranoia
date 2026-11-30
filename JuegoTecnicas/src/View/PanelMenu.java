package View;

import util.Recursos;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import Controller.GestorAudio;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.InputStream;
import javax.swing.JButton;
import javax.swing.JPanel;

public class PanelMenu extends JPanel {

    private static final String PANTALLA_BIENVENIDA = "BIENVENIDA";
    private static final String PANTALLA_INSTRUCCIONES = "INSTRUCCIONES";
    private static final String PANTALLA_MODO = "MODO";

    private static final String NOMBRE_JUEGO = "PARANOIA";
    private static final String MATERIA = "Técnicas de Programación";
    private static final String INTEGRANTES = "Sergio Benavides · Jacobo Castañeda";
    private static final String UNIVERSIDAD = "Universidad Autónoma de Manizales";

    private static final Color COLOR_CAJA = new Color(14, 17, 24, 215);
    private static final Color COLOR_BORDE = new Color(75, 85, 105);
    private static final Color COLOR_ACENTO = new Color(235, 185, 80);

    private JButton botonIniciar;
    private JButton botonInstrucciones;
    private JButton botonSalir;
    private JButton botonUnJugador;
    private JButton botonDosJugadores;
    private JButton botonVolver;
    private JButton botonInicio;
    private JButton botonRanking;

    private Image fondo;
    private Image logoUam;
    private Font fuenteBase;

    private String pantallaActual;

    public PanelMenu() {
        setPreferredSize(new Dimension(800, 600));
        setLayout(null);
        setBackground(new Color(12, 14, 20));

        fuenteBase = cargarFuentePersonalizada("assets/fuentes/Silkscreen-Bold.ttf");
        fondo = Recursos.cargarImagen("assets/ui/fondo_menu1.png");
        logoUam = Recursos.cargarImagen("assets/ui/Logo UAM - oficial.png");

        botonIniciar = crearBoton("INICIAR", 275, 315, 250, 42);
        botonRanking = crearBoton("RANKING TOP 3", 275, 367, 250, 42);
        botonInstrucciones = crearBoton("INSTRUCCIONES", 275, 419, 250, 42);
        botonSalir = crearBoton("SALIR", 275, 471, 250, 42);


        botonUnJugador = crearBoton("1 JUGADOR", 285, 225, 230, 44);
        botonDosJugadores = crearBoton("2 JUGADORES", 285, 285, 230, 44);

        botonVolver = crearBoton("VOLVER", 170, 515, 210, 44);
        botonInicio = crearBoton("INICIO", 420, 515, 210, 44);

        mostrarBienvenida();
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
        return new Font("Monospaced", Font.BOLD, 16);
    }


    private Font getFuente(float tamano) {
        return fuenteBase.deriveFont(Font.PLAIN, tamano);
    }


    private JButton crearBoton(String texto, int x, int y, int ancho, int alto) {
        JButton boton = new BotonMenu(texto);
        boton.setBounds(x, y, ancho, alto);
        boton.addActionListener(e -> GestorAudio.reproducirEfecto("sfx_clic_boton.wav", -2.0f));
        add(boton);
        return boton;
    }


    private class BotonMenu extends JButton {

        public BotonMenu(String texto) {
            super(texto);
            setFont(getFuente(15f));
            setForeground(new Color(235, 238, 245));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            boolean presionado = getModel().isPressed();
            boolean encima = getModel().isRollover();

            Color relleno = new Color(24, 28, 38, 235);
            Color borde = COLOR_BORDE;
            Color textoColor = new Color(235, 238, 245);

            if (presionado) {
                relleno = new Color(16, 19, 26);
                borde = COLOR_ACENTO;
                textoColor = COLOR_ACENTO;
            } else if (encima) {
                relleno = new Color(36, 42, 56);
                borde = COLOR_ACENTO;
                textoColor = COLOR_ACENTO;
            }

            g2.setColor(relleno);
            g2.fillRect(0, 0, w, h);

            g2.setColor(borde);
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(1, 1, w - 2, h - 2);

            g2.setFont(getFont());
            FontMetrics medidas = g2.getFontMetrics();
            int textoX = (w - medidas.stringWidth(getText())) / 2;
            int textoY = (h - medidas.getHeight()) / 2 + medidas.getAscent() + (presionado ? 1 : 0);

            g2.setColor(textoColor);
            g2.drawString(getText(), textoX, textoY);

            g2.dispose();
        }
    }

    public void mostrarBienvenida() {
        pantallaActual = PANTALLA_BIENVENIDA;
        botonIniciar.setVisible(true);
        botonInstrucciones.setVisible(true);
        botonRanking.setVisible(true);
        botonSalir.setVisible(true);
        botonUnJugador.setVisible(false);
        botonDosJugadores.setVisible(false);
        botonVolver.setVisible(false);
        botonInicio.setVisible(false);
        repaint();
    }

    public void mostrarInstrucciones() {
        pantallaActual = PANTALLA_INSTRUCCIONES;
        botonIniciar.setVisible(false);
        botonInstrucciones.setVisible(false);
        botonRanking.setVisible(false);
        botonSalir.setVisible(false);
        botonUnJugador.setVisible(false);
        botonDosJugadores.setVisible(false);
        botonVolver.setVisible(true);
        botonInicio.setVisible(true);
        repaint();
    }

    public void mostrarModoJuego() {
        pantallaActual = PANTALLA_MODO;
        botonIniciar.setVisible(false);
        botonInstrucciones.setVisible(false);
        botonRanking.setVisible(false);
        botonSalir.setVisible(false);
        botonUnJugador.setVisible(true);
        botonDosJugadores.setVisible(true);
        botonVolver.setVisible(true);
        botonInicio.setVisible(true);
        repaint();
    }

    public void volverAtras() {
        if (PANTALLA_INSTRUCCIONES.equals(pantallaActual) || PANTALLA_MODO.equals(pantallaActual)) {
            mostrarBienvenida();
        }
    }

    public JButton getBotonIniciar() {
        return botonIniciar;
    }

    public JButton getBotonInstrucciones() {
        return botonInstrucciones;
    }

    public JButton getBotonSalir() {
        return botonSalir;
    }

    public JButton getBotonUnJugador() {
        return botonUnJugador;
    }

    public JButton getBotonDosJugadores() {
        return botonDosJugadores;
    }

    public JButton getBotonVolver() {
        return botonVolver;
    }

    public JButton getBotonInicio() {
        return botonInicio;
    }
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        dibujarFondo(g2);
        dibujarLogo(g2);

        if (PANTALLA_INSTRUCCIONES.equals(pantallaActual)) {
            dibujarInstrucciones(g2);
        } else if (PANTALLA_MODO.equals(pantallaActual)) {
            dibujarModoJuego(g2);
        } else {
            dibujarBienvenida(g2);
        }

        dibujarPie(g2);
    }

    private void dibujarFondo(Graphics2D g) {
        if (fondo != null) {
            g.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
        } else {
            GradientPaint cielo = new GradientPaint(
                    0, 0, new Color(18, 22, 34),
                    0, getHeight(), new Color(8, 10, 16));
            g.setPaint(cielo);
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        g.setColor(new Color(8, 10, 16, 165));
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    private void dibujarCajaSimple(Graphics2D g, int x, int y, int ancho, int alto) {
        g.setColor(COLOR_CAJA);
        g.fillRect(x, y, ancho, alto);

        g.setColor(COLOR_BORDE);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRect(x, y, ancho, alto);
    }

    private void dibujarLogo(Graphics2D g) {
        if (logoUam != null) {
            g.drawImage(logoUam, 24, 15, 110, 110, this);
        } else {
            g.setColor(Color.WHITE);
            g.setFont(getFuente(24f));
            g.drawString("UAM", 24, 48);
        }
    }


    private void dibujarBienvenida(Graphics2D g) {
        dibujarTituloConSombra(g, NOMBRE_JUEGO, 145, getFuente(46f), COLOR_ACENTO);

        dibujarCajaSimple(g, 150, 175, 500, 118);

        dibujarTextoCentrado(g, MATERIA, 205,
                getFuente(14f), Color.WHITE);
        dibujarTextoCentrado(g, INTEGRANTES, 239,
                getFuente(12f), new Color(215, 220, 230));
        dibujarTextoCentrado(g, UNIVERSIDAD, 275,
                getFuente(11f), new Color(165, 175, 195));
    }

    private void dibujarInstrucciones(Graphics2D g) {
        dibujarTituloConSombra(g, "INSTRUCCIONES", 80, getFuente(30f), COLOR_ACENTO);

        dibujarCajaSimple(g, 65, 105, 670, 380);

        int x = 95;
        g.setFont(getFuente(14f));
        g.setColor(COLOR_ACENTO);
        g.drawString("OBJETIVO", x, 140);

        g.setFont(getFuente(11f));
        g.setColor(Color.WHITE);
        g.drawString("Abre el cofre resolviendo el puzzle y llega a la salida.", x, 165);

        g.setFont(getFuente(14f));
        g.setColor(COLOR_ACENTO);
        g.drawString("CONTROLES", x, 205);

        g.setFont(getFuente(11f));
        g.setColor(Color.WHITE);
        g.drawString("Humano: W A S D", x, 230);
        g.drawString("Monstruo (2 jugadores): Flechas", x, 254);
        g.drawString("1 Jugador: el monstruo es controlado por la IA", x, 278);
        g.drawString("ESC: volver al menú", x, 302);

        g.setFont(getFuente(14f));
        g.setColor(COLOR_ACENTO);
        g.drawString("REGLAS", x, 342);

        g.setFont(getFuente(11f));
        g.setColor(Color.WHITE);
        g.drawString("La salida está cerrada hasta abrir el cofre.", x, 367);
        g.drawString("Si el monstruo te atrapa, vuelves al inicio.", x, 391);
        g.drawString("Son 6 niveles, cada uno con un puzzle distinto.", x, 415);
        g.drawString("Si fallas, aléjate del cofre para reintentar.", x, 439);
    }

    private void dibujarModoJuego(Graphics2D g) {
        dibujarTituloConSombra(g, "MODO DE JUEGO", 150, getFuente(30f), COLOR_ACENTO);

        dibujarCajaSimple(g, 155, 355, 490, 95);

        dibujarTextoCentrado(g, "1 JUGADOR: el monstruo te persigue solo.", 386,
                getFuente(11f), Color.WHITE);
        dibujarTextoCentrado(g, "2 JUGADORES: otro jugador controla al monstruo.", 412,
                getFuente(11f), Color.WHITE);
        dibujarTextoCentrado(g, "El humano siempre usa W A S D.", 436,
                getFuente(11f), COLOR_ACENTO);
    }

    private void dibujarPie(Graphics2D g) {
        dibujarTextoCentrado(g, "UAM", 580,
                getFuente(11f), new Color(150, 160, 180));
    }

    private void dibujarTituloConSombra(Graphics g, String texto, int y, Font fuente, Color color) {
        g.setFont(fuente);
        FontMetrics medidas = g.getFontMetrics();
        int x = (getWidth() - medidas.stringWidth(texto)) / 2;

        g.setColor(new Color(8, 10, 15));
        g.drawString(texto, x + 3, y + 3);

        g.setColor(color);
        g.drawString(texto, x, y);
    }

    private void dibujarTextoCentrado(Graphics g, String texto, int y, Font fuente, Color color) {
        g.setFont(fuente);
        g.setColor(color);
        FontMetrics medidas = g.getFontMetrics();
        int x = (getWidth() - medidas.stringWidth(texto)) / 2;
        g.drawString(texto, x, y);
    }

    public JButton getBotonRanking() {
        return botonRanking;
    }

    public Font getFuenteBase() {
        return fuenteBase;
    }

}
