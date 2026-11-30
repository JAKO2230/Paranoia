package View;

import Model.Puzzle;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import Controller.GestorAudio;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.io.InputStream;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

public class DialogoPuzzle extends JDialog {

    private static final Color COLOR_FONDO = new Color(14, 17, 24);
    private static final Color COLOR_BORDE = new Color(75, 85, 105);
    private static final Color COLOR_ACENTO = new Color(235, 185, 80);

    private String respuesta;
    private Font fuenteBase;

    public DialogoPuzzle(Frame padre, String pregunta) {
        this(padre, pregunta, Puzzle.obtenerOpcionesPorPregunta(pregunta));
    }

    public DialogoPuzzle(Frame padre, String pregunta, String[] opciones) {
        super(padre, "Puzzle del cofre", true);
        setUndecorated(true);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(false);
        respuesta = null;

        fuenteBase = cargarFuentePersonalizada("assets/fuentes/Silkscreen-Bold.ttf");

        JPanel contenedor = new JPanel(new BorderLayout(12, 12)) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(COLOR_FONDO);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(COLOR_BORDE);
                g2.setStroke(new BasicStroke(2));
                g2.drawRect(1, 1, getWidth() - 2, getHeight() - 2);
                g2.dispose();
            }
        };
        contenedor.setOpaque(false);
        contenedor.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel titulo = new JLabel("PUZZLE DEL COFRE", SwingConstants.CENTER);
        titulo.setFont(getFuente(15f));
        titulo.setForeground(COLOR_ACENTO);
        contenedor.add(titulo, BorderLayout.NORTH);

        JTextArea areaPregunta = new JTextArea(pregunta);
        areaPregunta.setEditable(false);
        areaPregunta.setFocusable(false);
        areaPregunta.setLineWrap(true);
        areaPregunta.setWrapStyleWord(true);
        areaPregunta.setOpaque(false);
        areaPregunta.setForeground(Color.WHITE);
        areaPregunta.setFont(getFuente(12f));
        areaPregunta.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
        contenedor.add(areaPregunta, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout(0, 12));
        panelInferior.setOpaque(false);

        JPanel panelOpciones = new JPanel(new GridLayout(1, 3, 10, 0));
        panelOpciones.setOpaque(false);

        for (String opcion : opciones) {
            JButton btnOpcion = new BotonDialogo(opcion.toUpperCase(), false);
            btnOpcion.addActionListener(e -> {
                GestorAudio.reproducirEfecto("sfx_clic_boton.wav", -2.0f);
                respuesta = opcion;
                dispose();
            });
            panelOpciones.add(btnOpcion);
        }

        JButton botonCancelar = new BotonDialogo("CANCELAR", true);
        botonCancelar.setPreferredSize(new Dimension(0, 34));
        botonCancelar.addActionListener(e -> {
            GestorAudio.reproducirEfecto("sfx_clic_boton.wav", -2.0f);
            respuesta = null;
            dispose();
        });

        panelInferior.add(panelOpciones, BorderLayout.CENTER);
        panelInferior.add(botonCancelar, BorderLayout.SOUTH);

        contenedor.add(panelInferior, BorderLayout.SOUTH);
        add(contenedor);

        setSize(470, 270);
        setLocationRelativeTo(padre);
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

    private class BotonDialogo extends JButton {

        private final boolean secundario;

        public BotonDialogo(String texto, boolean secundario) {
            super(texto);
            this.secundario = secundario;
            setFont(getFuente(secundario ? 11f : 12f));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setPreferredSize(new Dimension(120, 42));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            boolean presionado = getModel().isPressed();
            boolean encima = getModel().isRollover();

            Color relleno = secundario ? new Color(18, 22, 30) : new Color(26, 31, 44);
            Color borde = COLOR_BORDE;
            Color textoColor = secundario ? new Color(165, 175, 195) : new Color(235, 238, 245);

            if (presionado) {
                relleno = new Color(14, 17, 24);
                borde = COLOR_ACENTO;
                textoColor = COLOR_ACENTO;
            } else if (encima) {
                relleno = new Color(38, 45, 62);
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

    public String mostrarDialogo() {
        setVisible(true);
        return respuesta;
    }
}
