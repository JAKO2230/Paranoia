package util;

import Model.Cofre;
import Model.Humano;
import Model.Juego;
import Model.Laberinto;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import Model.Monstruo;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class CargadorNivel {

    private static final int FILAS = 15;
    private static final int COLUMNAS = 25;

    public static Juego cargarNivel(int numero) {
        String ruta = "../Resources/levels/nivel" + numero + ".txt";
        InputStream entrada = null;
        BufferedReader lector = null;
        char[][] mapa = new char[FILAS][COLUMNAS];

        int humanoX = -1;
        int humanoY = -1;
        int monstruoX = -1;
        int monstruoY = -1;
        int cofreX = -1;
        int cofreY = -1;
        int salidaX = -1;
        int salidaY = -1;

        // primero lleno el mapa con paredes por si falta una fila
        for (int y = 0; y < FILAS; y++) {
            for (int x = 0; x < COLUMNAS; x++) {
                mapa[y][x] = '#';
            }
        }

        try {
            entrada = CargadorNivel.class.getResourceAsStream(ruta);
            if (entrada == null) {
                System.out.println("No se encontró el nivel: " + ruta);
                return null;
            }

            lector = new BufferedReader(new InputStreamReader(entrada, "UTF-8"));

            for (int y = 0; y < FILAS; y++) {
                String linea = lector.readLine();
                if (linea == null) {
                    break;
                }

                for (int x = 0; x < COLUMNAS; x++) {
                    if (x < linea.length()) {
                        mapa[y][x] = linea.charAt(x);
                    }
                }
            }

            // busco las letras importantes del mapa
            for (int y = 0; y < FILAS; y++) {
                for (int x = 0; x < COLUMNAS; x++) {
                    char celda = mapa[y][x];
                    if (celda == 'H') {
                        humanoX = x;
                        humanoY = y;
                    } else if (celda == 'M') {
                        monstruoX = x;
                        monstruoY = y;
                    } else if (celda == 'C') {
                        cofreX = x;
                        cofreY = y;
                    } else if (celda == 'S') {
                        salidaX = x;
                        salidaY = y;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (lector != null) {
                try {
                    lector.close();
                } catch (Exception e) {
                    // nada
                }
            } else if (entrada != null) {
                try {
                    entrada.close();
                } catch (Exception e) {
                    // nada
                }
            }
        }

        // reviso que el mapa tenga todo lo necesario
        if (humanoX == -1 || monstruoX == -1 || cofreX == -1 || salidaX == -1) {
            System.out.println("El nivel " + numero + " no tiene H, M, C o S.");
            return null;
        }


        // Colocar 1 Vida ('V'), 1 Bomba ('B') y 1 Escudo ('E') en celdas libres aleatorias
        List<int[]> celdasLibres = new ArrayList<>();
        for (int y = 1; y < FILAS - 1; y++) {
            for (int x = 1; x < COLUMNAS - 1; x++) {
                if (mapa[y][x] == '.') {
                    celdasLibres.add(new int[]{x, y});
                }
            }
        }
        Collections.shuffle(celdasLibres, new Random());
        if (celdasLibres.size() >= 3) {
            int[] posV = celdasLibres.get(0);
            mapa[posV[1]][posV[0]] = 'V';

            int[] posB = celdasLibres.get(1);
            mapa[posB[1]][posB[0]] = 'B';

            int[] posE = celdasLibres.get(2);
            mapa[posE[1]][posE[0]] = 'E';
        }


        if (!celdasLibres.isEmpty()) {
            int[] elegida = celdasLibres.get(new Random().nextInt(celdasLibres.size()));
            mapa[elegida[1]][elegida[0]] = 'V';
        }

        Laberinto laberinto = new Laberinto(mapa);
        Humano humano = new Humano(humanoX, humanoY);
        Monstruo monstruo = new Monstruo(monstruoX, monstruoY);
        Cofre cofre = new Cofre(cofreX, cofreY);

        Juego juego = new Juego(laberinto, humano, monstruo, cofre, numero);
        juego.setSalida(salidaX, salidaY);
        return juego;
    }
}
