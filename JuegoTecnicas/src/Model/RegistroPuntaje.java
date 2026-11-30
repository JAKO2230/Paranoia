package Model;

public class RegistroPuntaje {

    private final String nombre;
    private final int puntaje;
    private final int segundos;
    private final int nivel;

    public RegistroPuntaje(String nombre, int puntaje, int segundos, int nivel) {
        this.nombre = nombre;
        this.puntaje = puntaje;
        this.segundos = segundos;
        this.nivel = nivel;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getSegundos() {
        return segundos;
    }

    public int getNivel() {
        return nivel;
    }

    public String getTiempoFormateado() {
        int min = segundos / 60;
        int seg = segundos % 60;
        return String.format("%02d:%02d", min, seg);
    }

    public String aLineaArchivo() {
        return nombre.replace(";", ",") + ";" + puntaje + ";" + segundos + ";" + nivel;
    }

    public static RegistroPuntaje desdeLineaArchivo(String linea) {
        try {
            String[] partes = linea.split(";");
            if (partes.length < 4) {
                return null;
            }
            String nom = partes[0].trim();
            int pts = Integer.parseInt(partes[1].trim());
            int seg = Integer.parseInt(partes[2].trim());
            int nvl = Integer.parseInt(partes[3].trim());
            return new RegistroPuntaje(nom, pts, seg, nvl);
        } catch (Exception e) {
            return null;
        }
    }
}
