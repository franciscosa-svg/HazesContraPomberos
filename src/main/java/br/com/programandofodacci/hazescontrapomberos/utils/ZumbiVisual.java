package br.com.programandofodacci.hazescontrapomberos.utils;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/** Sprite do zumbi enviado para a primeira fase. */
final class ZumbiVisual extends ImageView {
    private static final Image SPRITE = carregar("zumbi.png");
    private static final Image SPRITE_ESPECIAL = carregar("zumbiEspecial.png");

    ZumbiVisual(boolean especial) {
        super(especial ? SPRITE_ESPECIAL : SPRITE);
        setFitWidth(160);
        setFitHeight(160);
        setPreserveRatio(true);
        setSmooth(false);
        setMouseTransparent(true);
    }

    private static Image carregar(String nome) {
        return new Image(ZumbiVisual.class.getResourceAsStream(
                "/br/com/programandofodacci/hazescontrapomberos/imagens/" + nome));
    }
}
