package util;

import Model.RegistroPuntaje;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class GestorRanking {

    private static final String ARCHIVO_RANKING = "ranking_paranoia.txt";

    public static void guardarPuntaje(RegistroPuntaje nuevo) {
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(ARCHIVO_RANKING, true))) {
            escritor.write(nuevo.aLineaArchivo());
            escritor.newLine();
        } catch (Exception e) {
            System.err.println("Error guardando puntaje: " + e.getMessage());
        }
    }

    public static List<RegistroPuntaje> cargarTodos() {
        List<RegistroPuntaje> lista = new ArrayList<>();
        File archivo = new File(ARCHIVO_RANKING);
        if (!archivo.exists()) {
            return lista;
        }

        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                RegistroPuntaje reg = RegistroPuntaje.desdeLineaArchivo(linea);
                if (reg != null) {
                    lista.add(reg);
                }
            }
        } catch (Exception e) {
            System.err.println("Error leyendo ranking: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Ordena los puntajes usando el algoritmo Ordenamiento Burbuja (Bubble Sort)
     * de mayor a menor puntaje (y menor tiempo como desempate) y retorna el Top 3.
     */
    public static List<RegistroPuntaje> obtenerTop3() {
        List<RegistroPuntaje> registros = cargarTodos();
        int n = registros.size();

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                RegistroPuntaje a = registros.get(j);
                RegistroPuntaje b = registros.get(j + 1);

                boolean debeIntercambiar = false;
                if (a.getPuntaje() < b.getPuntaje()) {
                    debeIntercambiar = true;
                } else if (a.getPuntaje() == b.getPuntaje() && a.getSegundos() > b.getSegundos()) {
                    debeIntercambiar = true;
                }

                if (debeIntercambiar) {
                    registros.set(j, b);
                    registros.set(j + 1, a);
                }
            }
        }

        List<RegistroPuntaje> top3 = new ArrayList<>();
        for (int i = 0; i < Math.min(3, registros.size()); i++) {
            top3.add(registros.get(i));
        }
        return top3;
    }

    public static String obtenerTextoTop3() {
        List<RegistroPuntaje> top3 = obtenerTop3();
        if (top3.isEmpty()) {
            return "AÚN NO HAY PARTIDAS REGISTRADAS.\n¡JUEGA Y MARCA EL PRIMER RÉCORD!";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < top3.size(); i++) {
            RegistroPuntaje r = top3.get(i);
            sb.append("#").append(i + 1).append("  ")
                    .append(r.getNombre().toUpperCase())
                    .append("  -  ").append(r.getPuntaje()).append(" PTS")
                    .append("  (").append(r.getTiempoFormateado()).append(")")
                    .append("\n");
        }
        return sb.toString().trim();
    }
}
