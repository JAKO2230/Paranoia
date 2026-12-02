package Model;
public class Juego {

    private final Laberinto laberinto;
    private final Humano humano;
    private final Monstruo monstruo;
    private final Cofre cofre;
    private final Puzzle puzzle;

    private final int nivelActual;
    private int salidaX;
    private int salidaY;

    private int puntaje;
    private boolean itemRecogidoReciente;
    private boolean cofreAbierto;
    private boolean puzzlePendiente;
    private boolean humanoAtrapado;
    private boolean danoReciente;
    private boolean nivelCompletado;
    private boolean juegoGanado;

    public Juego(Laberinto laberinto, Humano humano, Monstruo monstruo, Cofre cofre, int nivelActual) {
        this.laberinto = laberinto;
        this.humano = humano;
        this.monstruo = monstruo;
        this.puntaje = 0;
        this.itemRecogidoReciente = false;
        this.cofre = cofre;
        this.nivelActual = nivelActual;
        this.cofreAbierto = false;
        this.puzzlePendiente = false;
        this.humanoAtrapado = false;
        this.nivelCompletado = false;
        this.juegoGanado = false;

        Puzzle[] puzzles = Puzzle.crearPuzzles();
        if (nivelActual >= 1 && nivelActual <= 6) {
            this.puzzle = puzzles[nivelActual - 1];
        } else {
            this.puzzle = puzzles[0];
        }
    }

    public void setSalida(int x, int y) {
        this.salidaX = x;
        this.salidaY = y;
    }

    public synchronized boolean moverHumano(int dx, int dy) {
        if (humanoAtrapado || nivelCompletado || juegoGanado) {
            return false;
        }

        int nuevaX = humano.getX() + dx;
        int nuevaY = humano.getY() + dy;

        if (laberinto.esPared(nuevaX, nuevaY)) {
            return false;
        }

        humano.setX(nuevaX);
        humano.setY(nuevaY);

        if (dx == 1) {
            humano.setDireccion("derecha");
        } else if (dx == -1) {
            humano.setDireccion("izquierda");
        } else if (dy == 1) {
            humano.setDireccion("abajo");
        } else if (dy == -1) {
            humano.setDireccion("arriba");
        }

        char celdaActual = laberinto.getCelda(nuevaX, nuevaY);
        if (celdaActual == 'V') {
            laberinto.setCelda(nuevaX, nuevaY, '.');
            if (humano.getVidas() < 3) {
                humano.setVidas(humano.getVidas() + 1);
            }
            puntaje += 100;
            itemRecogidoReciente = true;
        } else if (celdaActual == 'B') {
            laberinto.setCelda(nuevaX, nuevaY, '.');
            humano.agregarBomba();
            puntaje += 50;
            itemRecogidoReciente = true;
        } else if (celdaActual == 'E') {
            laberinto.setCelda(nuevaX, nuevaY, '.');
            humano.activarEscudo(4000);
            puntaje += 50;
            itemRecogidoReciente = true;
        }



        if (nuevaX == cofre.getX() && nuevaY == cofre.getY() && !cofreAbierto) {
            puzzlePendiente = true;
        }

        revisarChoque();

        if (humanoAtrapado) {
            return true;
        }

        if (nuevaX == salidaX && nuevaY == salidaY && cofreAbierto) {
            nivelCompletado = true;
            puntaje += 300;
            if (nivelActual == 6) {
                juegoGanado = true;
            }
        }

        return true;
    }

    public synchronized boolean moverMonstruo(int dx, int dy) {
        if (humanoAtrapado || nivelCompletado || juegoGanado) {
            return false;
        }

        int nuevaX = monstruo.getX() + dx;
        int nuevaY = monstruo.getY() + dy;

        if (laberinto.esPared(nuevaX, nuevaY)) {
            return false;
        }

        monstruo.setX(nuevaX);
        monstruo.setY(nuevaY);

        if (dx == 1) {
            monstruo.setDireccion("derecha");
        } else if (dx == -1) {
            monstruo.setDireccion("izquierda");
        } else if (dy == 1) {
            monstruo.setDireccion("abajo");
        } else if (dy == -1) {
            monstruo.setDireccion("arriba");
        }

        revisarChoque();
        return true;
    }

    public synchronized void moverMonstruoAuto() {
        if (humanoAtrapado || nivelCompletado || juegoGanado) {
            return;
        }

        int[] paso = buscarSiguientePaso();
        if (paso != null) {
            int pasoX = paso[0] - monstruo.getX();
            int pasoY = paso[1] - monstruo.getY();
            moverMonstruo(pasoX, pasoY);
        }
    }

    private synchronized int[] buscarSiguientePaso() {
        int filas = laberinto.getFilas();
        int columnas = laberinto.getColumnas();

        boolean[][] visitado = new boolean[filas][columnas];
        int[][] primerX = new int[filas][columnas];
        int[][] primerY = new int[filas][columnas];

        int[] colaX = new int[filas * columnas];
        int[] colaY = new int[filas * columnas];
        int inicio = 0;
        int fin = 0;

        int monstruoX = monstruo.getX();
        int monstruoY = monstruo.getY();

        int humanoX = humano.getX();
        int humanoY = humano.getY();

        colaX[fin] = monstruoX;
        colaY[fin] = monstruoY;
        fin = fin + 1;
        visitado[monstruoY][monstruoX] = true;

        int[] moverX = {1, -1, 0, 0};
        int[] moverY = {0, 0, 1, -1};

        while (inicio < fin) {
            int x = colaX[inicio];
            int y = colaY[inicio];
            inicio = inicio + 1;

            if (x == humanoX && y == humanoY) {
                return new int[]{primerX[y][x], primerY[y][x]};
            }

            for (int i = 0; i < 4; i++) {
                int nuevaX = x + moverX[i];
                int nuevaY = y + moverY[i];

                if (nuevaX < 0 || nuevaX >= columnas || nuevaY < 0 || nuevaY >= filas) {
                    continue;
                }
                if (visitado[nuevaY][nuevaX]) {
                    continue;
                }
                if (laberinto.esPared(nuevaX, nuevaY)) {
                    continue;
                }

                visitado[nuevaY][nuevaX] = true;

                if (x == monstruoX && y == monstruoY) {
                    primerX[nuevaY][nuevaX] = nuevaX;
                    primerY[nuevaY][nuevaX] = nuevaY;
                } else {
                    primerX[nuevaY][nuevaX] = primerX[y][x];
                    primerY[nuevaY][nuevaX] = primerY[y][x];
                }

                colaX[fin] = nuevaX;
                colaY[fin] = nuevaY;
                fin = fin + 1;
            }
        }

        return null;
    }

    private synchronized void revisarChoque() {
        if (humano.getX() == monstruo.getX() && humano.getY() == monstruo.getY()) {
            if (humano.esInvulnerable() || humano.tieneEscudo()) {
                return;
            }
            humano.restarVida();
            puntaje = Math.max(0, puntaje - 100);
            danoReciente = true;

            if (humano.getVidas() <= 0) {
                humanoAtrapado = true;
            } else {
                humano.reiniciarPosicion();
                humano.activarInvulnerabilidad(2500);
            }
        }
    }


    public synchronized boolean consumirDanoReciente() {
        if (!danoReciente) {
            return false;
        }
        danoReciente = false;
        return true;
    }

    public synchronized int getVidas() {
        return humano.getVidas();
    }

    public synchronized void setVidas(int vidas) {
        humano.setVidas(vidas);
    }

    public synchronized boolean isHumanoInvulnerable() {
        return humano.esInvulnerable();
    }


    public synchronized void abrirCofre() {
        cofreAbierto = true;
        puntaje += 150;
        puzzlePendiente = false;
    }

    public synchronized boolean consumirPuzzlePendiente() {
        if (!puzzlePendiente) {
            return false;
        }
        puzzlePendiente = false;
        return true;
    }

    public synchronized boolean isCofreAbierto() {
        return cofreAbierto;
    }

    public synchronized boolean isPuzzlePendiente() {
        return puzzlePendiente;
    }

    public synchronized boolean isHumanoAtrapado() {
        return humanoAtrapado;
    }

    public synchronized boolean isNivelCompletado() {
        return nivelCompletado;
    }

    public synchronized boolean isJuegoGanado() {
        return juegoGanado;
    }

    public synchronized int getNivelActual() {
        return nivelActual;
    }

    public synchronized int getHumanoX() {
        return humano.getX();
    }

    public synchronized int getHumanoY() {
        return humano.getY();
    }

    public synchronized String getDireccionHumano() {
        return humano.getDireccion();
    }

    public synchronized int getMonstruoX() {
        return monstruo.getX();
    }

    public synchronized int getMonstruoY() {
        return monstruo.getY();
    }

    public synchronized String getDireccionMonstruo() {
        return monstruo.getDireccion();
    }






    public synchronized Puzzle getPuzzle() {
        return puzzle;
    }

    public Laberinto getLaberinto() {
        return laberinto;
    }
    public synchronized int getPuntaje() {
        return puntaje;
    }

    public synchronized void setPuntaje(int puntaje) {
        this.puntaje = puntaje;
    }

    public synchronized boolean consumirItemRecogido() {
        if (!itemRecogidoReciente) {
            return false;
        }
        itemRecogidoReciente = false;
        return true;
    }

    public synchronized boolean detonarBomba() {
        if (!humano.usarBomba()) {
            return false;
        }

        int hx = humano.getX();
        int hy = humano.getY();
        int murosRotos = 0;

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int tx = hx + dx;
                int ty = hy + dy;
                if (tx > 0 && tx < laberinto.getColumnas() - 1
                        && ty > 0 && ty < laberinto.getFilas() - 1) {
                    if (laberinto.getCelda(tx, ty) == '#') {
                        laberinto.setCelda(tx, ty, '.');
                        murosRotos++;
                    }
                }
            }
        }

        puntaje += (murosRotos * 25);
        return true;
    }

    public synchronized int getBombas() {
        return humano.getBombas();
    }

    public synchronized void setBombas(int bombas) {
        humano.setBombas(bombas);
    }

    public synchronized boolean isEscudoActivo() {
        return humano.tieneEscudo();
    }


}
