package Model;

public class Humano extends Entidad {

    private final int inicioX;
    private final int inicioY;
    private int vidas;
    private long invulnerableHasta;

    public Humano(int x, int y) {
        super(x, y);
        this.inicioX = x;
        this.inicioY = y;
        this.vidas = 3;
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

    @Override
    public String getTipo() {
        return "HUMANO";
    }
}
