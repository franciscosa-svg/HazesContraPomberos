package br.com.programandofodacci.hazescontrapomberos.utils;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;

/** Separa o disparajão e o feijão a partir do sprite enviado como folha única. */
public final class SpriteDisparajao {
    private static final String CAMINHO =
            "/br/com/programandofodacci/hazescontrapomberos/imagens/disparajao.png";
    private static final Image ORIGINAL = new Image(
            SpriteDisparajao.class.getResourceAsStream(CAMINHO));
    private static final Image PLANTA = criarPlanta();
    private static final Image FEIJAO = criarFeijao();

    private SpriteDisparajao() { }

    public static Image planta() {
        return PLANTA;
    }

    public static Image feijao() {
        return FEIJAO;
    }

    private static Image criarPlanta() {
        int largura = (int) ORIGINAL.getWidth();
        int altura = (int) ORIGINAL.getHeight();
        PixelReader leitor = ORIGINAL.getPixelReader();
        WritableImage semFeijao = new WritableImage(leitor, largura, altura);
        for (int y = 110; y < Math.min(175, altura); y++) {
            for (int x = 225; x < Math.min(290, largura); x++) {
                semFeijao.getPixelWriter().setArgb(x, y, 0);
            }
        }
        // Recorta o espaço transparente da folha para o disparador ficar centralizado
        // no quadrado do terreno, com a base do caule alinhada ao chão.
        return new WritableImage(semFeijao.getPixelReader(), 18, 38, 198, 290);
    }

    private static Image criarFeijao() {
        return new WritableImage(ORIGINAL.getPixelReader(), 232, 112, 58, 62);
    }
}
