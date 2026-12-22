package br.com.programandofodacci.hazescontrapomberos.utils;

import br.com.programandofodacci.hazescontrapomberos.models.Planta;
import br.com.programandofodacci.hazescontrapomberos.models.Disparajao;
import br.com.programandofodacci.hazescontrapomberos.models.NozDoParana;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.layout.StackPane;

/** Cartão de seleção desenhado sobre a textura de slot enviada para o jogo. */
public final class CartaoPlanta extends Button {
    private static final String IMGS = "/br/com/programandofodacci/hazescontrapomberos/imagens/";
    private final Rectangle preenchimentoRecarga = new Rectangle(64, 0,
            Color.color(0.75, 0.08, 0.05, 0.68));
    private final Rectangle preenchimentoSemRecursos = new Rectangle(64, 64,
            Color.color(0.03, 0.04, 0.03, 0.48));

    public CartaoPlanta(Planta planta, Runnable aoSelecionar) {
        ImageView moldura = new ImageView(new Image(
                getClass().getResourceAsStream(IMGS + "slotPlanta.png")));
        moldura.setFitWidth(64);
        moldura.setFitHeight(64);
        moldura.setSmooth(false);

        Image imagemPlanta;
        if (planta instanceof br.com.programandofodacci.hazescontrapomberos.models.AcaiZeiro) {
            imagemPlanta = SpriteAcaiZeiro.imagem();
        } else if (planta instanceof Disparajao) {
            imagemPlanta = SpriteDisparajao.planta();
        } else if (planta instanceof NozDoParana noz) {
            imagemPlanta = SpriteNoz.imagem(noz.getEstagioSprite());
        } else {
            imagemPlanta = new Image(getClass().getResourceAsStream(IMGS + planta.getImg()));
        }
        ImageView icone = new ImageView(imagemPlanta);
        icone.setFitWidth(42);
        icone.setFitHeight(42);
        icone.setPreserveRatio(true);
        icone.setSmooth(false);

        Label custo = new Label(String.valueOf(planta.getCusto()));
        custo.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: black;");
        preenchimentoRecarga.setMouseTransparent(true);
        preenchimentoRecarga.setVisible(false);
        preenchimentoSemRecursos.setMouseTransparent(true);
        preenchimentoSemRecursos.setVisible(false);
        StackPane conteudo = new StackPane(moldura, icone, preenchimentoSemRecursos,
                preenchimentoRecarga, custo);
        StackPane.setAlignment(icone, Pos.TOP_CENTER);
        icone.setTranslateY(1);
        StackPane.setAlignment(custo, Pos.BOTTOM_CENTER);
        custo.setTranslateY(-1);
        setGraphic(conteudo);
        setAccessibleText(planta.getNome() + ", custo " + planta.getCusto());
        setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        setOnAction(evento -> aoSelecionar.run());
    }

    /** Escurece o cartão durante a recarga e revela a planta de baixo para cima. */
    public void setProgressoRecarga(double progresso) {
        double altura = 64 * (1 - Math.max(0, Math.min(1, progresso)));
        preenchimentoRecarga.setHeight(altura);
        preenchimentoRecarga.setTranslateY(altura / 2 - 32);
        preenchimentoRecarga.setVisible(altura > 0);
    }

    /** Escurece o cartÃ£o quando faltam recursos para plantar a espÃ©cie. */
    public void setRecursosSuficientes(boolean suficientes) {
        preenchimentoSemRecursos.setVisible(!suficientes);
    }
}
