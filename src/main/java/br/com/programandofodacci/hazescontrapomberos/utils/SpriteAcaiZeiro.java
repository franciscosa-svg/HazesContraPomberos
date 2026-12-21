package br.com.programandofodacci.hazescontrapomberos.utils;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;

/** Carrega o açaizeiro sem a fruta de demonstração desenhada no sprite original. */
public final class SpriteAcaiZeiro {
    private static final String CAMINHO =
            "/br/com/programandofodacci/hazescontrapomberos/imagens/acaiZeiro.png";
    private static final Image PLANTA = criarImagemDaPlanta();

    private SpriteAcaiZeiro() { }

    public static Image imagem() {
        return PLANTA;
    }

    private static Image criarImagemDaPlanta() {
        Image original = new Image(SpriteAcaiZeiro.class.getResourceAsStream(CAMINHO));
        PixelReader leitor = original.getPixelReader();
        WritableImage planta = new WritableImage(leitor,
                (int) original.getWidth(), (int) original.getHeight());
        for (int y = 125; y < 154; y++) {
            for (int x = 49; x < 76; x++) {
                planta.getPixelWriter().setArgb(x, y, 0x00000000);
            }
        }
        return planta;
    }
}
