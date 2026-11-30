package util;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class AnimacionEntidad {

    private final List<Image> arriba;
    private final List<Image> abajo;
    private final List<Image> derecha;
    private final List<Image> izquierda;

    public AnimacionEntidad(String carpetaBase) {
        arriba = cargarSecuencia(carpetaBase + "/Arriba/");
        abajo = cargarSecuencia(carpetaBase + "/Abajo/");
        derecha = cargarSecuencia(carpetaBase + "/Lados/");
        izquierda = invertirLista(derecha);
    }

    private List<Image> cargarSecuencia(String rutaCarpeta) {
        List<Image> frames = new ArrayList<>();
        int i = 0;
        while (true) {
            Image img = Recursos.cargarImagen(rutaCarpeta + i + ".png");
            if (img == null) {
                break; // Se detiene automáticamente cuando ya no hay más números consecutivos
            }
            frames.add(img);
            i++;
        }
        return frames;
    }

    private List<Image> invertirLista(List<Image> originales) {
        List<Image> invertidas = new ArrayList<>();
        for (Image img : originales) {
            int w = img.getWidth(null);
            int h = img.getHeight(null);
            if (w > 0 && h > 0) {
                BufferedImage espejo = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = espejo.createGraphics();
                g2d.drawImage(img, w, 0, -w, h, null);
                g2d.dispose();
                invertidas.add(espejo);
            }
        }
        return invertidas;
    }

    public Image getFrame(String direccion, int indiceGlobal) {
        List<Image> listaActual = abajo;

        if ("arriba".equals(direccion)) {
            listaActual = arriba;
        } else if ("izquierda".equals(direccion)) {
            listaActual = izquierda;
        } else if ("derecha".equals(direccion)) {
            listaActual = derecha;
        }

        if (listaActual.isEmpty()) {
            return null;
        }

        return listaActual.get(indiceGlobal % listaActual.size());
    }
}
