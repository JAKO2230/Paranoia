package View;

import Controller.GestorAudio;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class DialogoNombre extends JDialog {

    private static final Color FONDO = new Color(18, 22, 30);
    private static final Color BORDE = new Color(105, 118, 145);
    private static final Color DORADO = new Color(235, 185, 80);

    private String nombreIngresado = null;
    private final JTextField campoNombre;

    public DialogoNombre(JFrame padre, Font fuenteBase) {
        super(padre, "Jugador", true);
        setUndecorated(true);
        setSize(400, 220);
        setLocationRelativeTo(padre);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(FONDO);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDE);
                g2.setStroke(new BasicStroke(2));
                g2.drawRect(1, 1, getWidth() - 3, getHeight() - 3);
            }
        };
        panel.setLayout(null);
        setContentPane(panel);

        JLabel titulo = new JLabel("INGRESA TU NOMBRE", SwingConstants.CENTER);
        titulo.setFont(fuenteBase.deriveFont(Font.PLAIN, 14f));
        titulo.setForeground(DORADO);
        titulo.setBounds(20, 22, 360, 28);
        panel.add(titulo);

        campoNombre = new JTextField();
        campoNombre.setFont(fuenteBase.deriveFont(Font.PLAIN, 14f));
        campoNombre.setBackground(new Color(30, 35, 48));
        campoNombre.setForeground(Color.WHITE);
        campoNombre.setCaretColor(DORADO);
        campoNombre.setHorizontalAlignment(JTextField.CENTER);
        campoNombre.setBorder(BorderFactory.createLineBorder(BORDE, 2));
        campoNombre.setBounds(50, 72, 300, 40);
        campoNombre.addActionListener(e -> confirmar());
        panel.add(campoNombre);

        JButton btnJugar = new JButton("CONTINUAR");
        btnJugar.setFont(fuenteBase.deriveFont(Font.PLAIN, 12f));
        btnJugar.setBackground(new Color(45, 78, 52));
        btnJugar.setForeground(new Color(145, 240, 160));
        btnJugar.setFocusPainted(false);
        btnJugar.setBorder(BorderFactory.createLineBorder(new Color(95, 190, 115), 2));
        btnJugar.setBounds(50, 138, 140, 40);
        btnJugar.addActionListener(e -> confirmar());
        panel.add(btnJugar);

        JButton btnCancelar = new JButton("CANCELAR");
        btnCancelar.setFont(fuenteBase.deriveFont(Font.PLAIN, 12f));
        btnCancelar.setBackground(new Color(72, 34, 38));
        btnCancelar.setForeground(new Color(235, 130, 135));
        btnCancelar.setFocusPainted(false);
        btnCancelar.setBorder(BorderFactory.createLineBorder(new Color(175, 85, 90), 2));
        btnCancelar.setBounds(210, 138, 140, 40);
        btnCancelar.addActionListener(e -> {
            GestorAudio.reproducirEfecto("sfx_clic_boton.wav", -2.0f);
            nombreIngresado = null;
            dispose();
        });
        panel.add(btnCancelar);
    }

    private void confirmar() {
        GestorAudio.reproducirEfecto("sfx_clic_boton.wav", -2.0f);
        String texto = campoNombre.getText().trim();
        if (texto.isEmpty()) {
            campoNombre.setBorder(BorderFactory.createLineBorder(new Color(235, 80, 80), 2));
            campoNombre.requestFocus();
            return;
        }
        if (texto.length() > 12) {
            texto = texto.substring(0, 12);
        }
        nombreIngresado = texto;
        dispose();
    }

    public static String pedirNombre(JFrame padre, Font fuenteBase) {
        DialogoNombre dialogo = new DialogoNombre(padre, fuenteBase);
        dialogo.setVisible(true);
        return dialogo.nombreIngresado;
    }
}
