package Model;

public class Humano extends Entidad {

    private final int inicioX;
    private final int inicioY;
    private int vidas;
    private int bombas;
    private long escudoHasta;
    private long invulnerableHasta;

    public Humano(int x, int y) {
        super(x, y);
        this.inicioX = x;
        this.inicioY = y;
        this.vidas = 3;
        this.bombas = 0;
        this.escudoHasta = 0;
        this.invulnerableHasta = 0;
    }

    public void reiniciarPosicion() {
        this.x = inicioX;
        this.y = inicioY;
        this.direccion = "abajo";
    }

    public int getVidas() {
        return vidas;
    }

    public void setVidas(int vidas) {
        this.vidas = vidas;
    }

    public void restarVida() {
        if (vidas > 0) {
            vidas--;
        }
    }

    public boolean esInvulnerable() {
        return System.currentTimeMillis() < invulnerableHasta;
    }

    public void activarInvulnerabilidad(long milisegundos) {
        this.invulnerableHasta = System.currentTimeMillis() + milisegundos;
    }

    public int getBombas() {
        return bombas;
    }

    public void setBombas(int bombas) {
        this.bombas = bombas;
    }

    public void agregarBomba() {
        this.bombas++;
    }

    public boolean usarBomba() {
        if (bombas > 0) {
            bombas--;
            return true;
        }
        return false;
    }

    public void activarEscudo(long milisegundos) {
        this.escudoHasta = System.currentTimeMillis() + milisegundos;
    }

    public boolean tieneEscudo() {
        return System.currentTimeMillis() < escudoHasta;
    }


    @Override
    public String getTipo() {
        return "HUMANO";
    }
}
