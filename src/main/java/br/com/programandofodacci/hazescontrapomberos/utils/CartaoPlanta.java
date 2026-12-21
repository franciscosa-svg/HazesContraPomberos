package br.com.programandofodacci.hazescontrapomberos.utils;

import br.com.programandofodacci.hazescontrapomberos.models.Planta;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/** Cartão de seleção desenhado sobre a textura de slot enviada para o jogo. */
public final class CartaoPlanta extends Button {
    private static final String IMGS = "/br/com/programandofodacci/hazescontrapomberos/imagens/";

    public CartaoPlanta(Planta planta, Runnable aoSelecionar) {
        ImageView moldura = new ImageView(new Image(
                getClass().getResourceAsStream(IMGS + "slotPlanta.png")));
        moldura.setFitWidth(64);
        moldura.setFitHeight(64);
        moldura.setSmooth(false);

        Image imagemPlanta = planta instanceof br.com.programandofodacci.hazescontrapomberos.models.AcaiZeiro
                ? SpriteAcaiZeiro.imagem()
                : new Image(getClass().getResourceAsStream(IMGS + planta.getImg()));
        ImageView icone = new ImageView(imagemPlanta);
        icone.setFitWidth(42);
        icone.setFitHeight(42);
        icone.setPreserveRatio(true);
        icone.setSmooth(false);

        Label custo = new Label(String.valueOf(planta.getCusto()));
        custo.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: black;");
        StackPane conteudo = new StackPane(moldura, icone, custo);
        StackPane.setAlignment(icone, Pos.TOP_CENTER);
        icone.setTranslateY(1);
        StackPane.setAlignment(custo, Pos.BOTTOM_CENTER);
        custo.setTranslateY(-1);
        setGraphic(conteudo);
        setAccessibleText(planta.getNome() + ", custo " + planta.getCusto());
        setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        setOnAction(evento -> aoSelecionar.run());
    }
}
