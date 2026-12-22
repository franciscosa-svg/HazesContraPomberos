package br.com.programandofodacci.hazescontrapomberos.utils;

import javafx.scene.image.Image;

/** Sprites da Noz do Paraná, do estado saudável ao mais danificado. */
public final class SpriteNoz {
    private static final String CAMINHO =
            "/br/com/programandofodacci/hazescontrapomberos/imagens/noz";
    private static final Image[] SPRITES = {
        carregar(1),
        carregar(2),
        carregar(3)
    };

    private SpriteNoz() { }

    public static Image imagem(int estagio) {
        int indice = Math.max(1, Math.min(SPRITES.length, estagio)) - 1;
        return SPRITES[indice];
    }

    private static Image carregar(int estagio) {
        String caminho = CAMINHO + estagio + ".png";
        var recurso = SpriteNoz.class.getResourceAsStream(caminho);
        if (recurso == null) {
            throw new IllegalStateException("Sprite da Noz do Paraná não encontrado: " + caminho);
        }
        return new Image(recurso);
    }
}
