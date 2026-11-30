package Model;

public class Monstruo extends Entidad {

    public Monstruo(int x, int y) {
        super(x, y);
    }

    @Override
    public String getTipo() {
        return "MONSTRUO";
    }
}
