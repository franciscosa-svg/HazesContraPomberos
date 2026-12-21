package br.com.programandofodacci.hazescontrapomberos.utils;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/** Sprite do zumbi enviado para a primeira fase. */
final class ZumbiVisual extends ImageView {
    private static final Image SPRITE = new Image(ZumbiVisual.class.getResourceAsStream(
            "/br/com/programandofodacci/hazescontrapomberos/imagens/zumbi.png"));

    ZumbiVisual() {
        super(SPRITE);
        setFitWidth(160);
        setFitHeight(160);
        setPreserveRatio(true);
        setSmooth(false);
        setMouseTransparent(true);
    }
}
