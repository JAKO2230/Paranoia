package Model;

public class Laberinto {

    private char[][] celdas;
    private int filas;
    private int columnas;

    public Laberinto(char[][] celdas) {
        this.celdas = celdas;
        this.filas = celdas.length;
        this.columnas = celdas[0].length;
    }

    public synchronized boolean esPared(int x, int y) {
        // También cuento los bordes como pared
        if (x < 0 || x >= columnas || y < 0 || y >= filas) {
            return true;
        }
        return celdas[y][x] == '#';
    }

    public synchronized boolean esTransitable(int x, int y) {
        if (x < 0 || x >= columnas || y < 0 || y >= filas) {
            return false;
        }
        return celdas[y][x] != '#';
    }

    public synchronized char getCelda(int x, int y) {
        if (x < 0 || x >= columnas || y < 0 || y >= filas) {
            return '#';
        }
        return celdas[y][x];
    }

    public synchronized void setCelda(int x, int y, char valor) {
        if (x >= 0 && x < columnas && y >= 0 && y < filas) {
            celdas[y][x] = valor;
        }
    }

    public boolean esAlcanzable(int origenX, int origenY, int destinoX, int destinoY) {
        if (!esTransitable(origenX, origenY) || !esTransitable(destinoX, destinoY)) {
            return false;
        }
        boolean[][] visitado = new boolean[filas][columnas];
        return buscarCaminoRecursivo(origenX, origenY, destinoX, destinoY, visitado);
    }

    private boolean buscarCaminoRecursivo(int x, int y, int destX, int destY, boolean[][] visitado) {
        if (!esTransitable(x, y) || visitado[y][x]) {
            return false;
        }


        if (x == destX && y == destY) {
            return true;
        }

        visitado[y][x] = true;

        // Llamadas recursivas en las 4 direcciones (arriba, abajo, izquierda, derecha)
        return buscarCaminoRecursivo(x, y - 1, destX, destY, visitado)
                || buscarCaminoRecursivo(x, y + 1, destX, destY, visitado)
                || buscarCaminoRecursivo(x - 1, y, destX, destY, visitado)
                || buscarCaminoRecursivo(x + 1, y, destX, destY, visitado);
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }
}
