package util;

import java.awt.Image;
import java.net.URL;
import javax.imageio.ImageIO;

public class Recursos {

    public static Image cargarImagen(String ruta) {
        try {
            URL url = Recursos.class.getResource("/Resources/" + ruta);
            if (url == null) {
                return null;
            }
            return ImageIO.read(url);
        } catch (Exception e) {
            return null;
        }
    }
}
