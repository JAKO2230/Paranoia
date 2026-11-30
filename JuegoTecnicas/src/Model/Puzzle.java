package Model;

public class Puzzle {

    private String pregunta;
    private String respuesta;
    private String[] opciones;

    public Puzzle(String pregunta, String respuesta, String[] opciones) {
        this.pregunta = pregunta;
        this.respuesta = respuesta;
        this.opciones = opciones;
    }

    public String getPregunta() {
        return pregunta;
    }

    public void setPregunta(String pregunta) {
        this.pregunta = pregunta;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }

    public String[] getOpciones() {
        return opciones;
    }

    public void setOpciones(String[] opciones) {
        this.opciones = opciones;
    }

    public boolean esCorrecta(String intento) {
        if (intento == null) {
            return false;
        }
        return respuesta.equalsIgnoreCase(intento.trim());
    }

    public static Puzzle[] crearPuzzles() {
        Puzzle[] lista = new Puzzle[6];
        lista[0] = new Puzzle("¿Cuánto es 7 + 8?", "15", new String[]{"13", "15", "16"});
        lista[1] = new Puzzle("Tengo hojas y no soy un árbol. ¿Qué soy?", "libro", new String[]{"libro", "cuaderno", "periódico"});
        lista[2] = new Puzzle("2, 4, 8, 16, ¿qué número sigue?", "32", new String[]{"24", "30", "32"});
        lista[3] = new Puzzle("¿Cuánto es 25 - 9?", "16", new String[]{"14", "16", "17"});
        lista[4] = new Puzzle("Tengo teclas pero no abro puertas. ¿Qué soy?", "piano", new String[]{"teclado", "piano", "acordeón"});
        lista[5] = new Puzzle("1, 1, 2, 3, 5, 8, ¿qué número sigue?", "13", new String[]{"11", "12", "13"});
        return lista;
    }

    public static String[] obtenerOpcionesPorPregunta(String pregunta) {
        for (Puzzle p : crearPuzzles()) {
            if (p.getPregunta().equals(pregunta)) {
                return p.getOpciones();
            }
        }
        return new String[]{"Opción A", "Opción B", "Opción C"};
    }
}
