package Controller;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class TecladoListener implements KeyListener {

    private JuegoController controlador;

    public TecladoListener(JuegoController controlador) {
        this.controlador = controlador;
    }

    public void keyPressed(KeyEvent e) {
        int tecla = e.getKeyCode();

        if (tecla == KeyEvent.VK_ESCAPE) {
            controlador.volverAlMenu();
            return;
        }

        if (tecla == KeyEvent.VK_SPACE) {
            controlador.usarBombaJugador();
        }

        if (!controlador.isJugando() || controlador.isPuzzleAbierto()) {
            return;
        }

        if (tecla == KeyEvent.VK_W) {
            controlador.moverHumano(0, -1);
        } else if (tecla == KeyEvent.VK_S) {
            controlador.moverHumano(0, 1);
        } else if (tecla == KeyEvent.VK_A) {
            controlador.moverHumano(-1, 0);
        } else if (tecla == KeyEvent.VK_D) {
            controlador.moverHumano(1, 0);
        }

        if (controlador.isDosJugadores()) {
            if (tecla == KeyEvent.VK_UP) {
                controlador.moverMonstruo(0, -1);
            } else if (tecla == KeyEvent.VK_DOWN) {
                controlador.moverMonstruo(0, 1);
            } else if (tecla == KeyEvent.VK_LEFT) {
                controlador.moverMonstruo(-1, 0);
            } else if (tecla == KeyEvent.VK_RIGHT) {
                controlador.moverMonstruo(1, 0);
            }
        }
    }

    public void keyReleased(KeyEvent e) {
        controlador.soltarTecla();
    }

    public void keyTyped(KeyEvent e) {
    }
}
