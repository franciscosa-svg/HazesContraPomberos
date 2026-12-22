package br.com.programandofodacci.hazescontrapomberos.utils;

import br.com.programandofodacci.hazescontrapomberos.models.Acai;
import java.util.function.IntConsumer;
import javafx.animation.Interpolator;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

/** Açaí recortado do sprite original; cresce, cai e pode ser coletado. */
public final class AcaiColetavel extends ImageView {
    private static final String IMAGEM =
            "/br/com/programandofodacci/hazescontrapomberos/imagens/acaiZeiro.png";
    private static final double ALTURA_QUEDA = 54;
    private final Acai acai;
    private SequentialTransition ciclo;

    public AcaiColetavel(Pane camada, double x, double y, IntConsumer aoColetar) {
        this(camada, x, y, aoColetar, Acai.VALOR);
    }

    public AcaiColetavel(Pane camada, double x, double y, IntConsumer aoColetar, int valor) {
        super(new Image(AcaiColetavel.class.getResourceAsStream(IMAGEM)));
        acai = new Acai(valor);
        setViewport(new Rectangle2D(51, 132, 21, 20));
        setFitWidth(34);
        setFitHeight(32);
        setPreserveRatio(false);
        setSmooth(false);
        setLayoutX(x);
        setLayoutY(y + ALTURA_QUEDA);
        setOnMouseClicked(evento -> coletar(camada, aoColetar, evento));
        camada.getChildren().add(this);

        ScaleTransition crescer = new ScaleTransition(Duration.millis(300), this);
        crescer.setFromX(0.25);
        crescer.setFromY(0.25);
        crescer.setToX(1);
        crescer.setToY(1);
        crescer.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition surgir = new TranslateTransition(Duration.millis(400), this);
        surgir.setByY(-ALTURA_QUEDA);
        surgir.setInterpolator(Interpolator.EASE_OUT);

        PauseTransition tempoParaColetar = new PauseTransition(Duration.seconds(15));
        FadeTransition desaparecer = new FadeTransition(Duration.seconds(1.5), this);
        desaparecer.setToValue(0);
        desaparecer.setOnFinished(fim -> camada.getChildren().remove(this));
        ciclo = new SequentialTransition(crescer, surgir, tempoParaColetar, desaparecer);
        ciclo.play();
    }

    private void coletar(Pane camada, IntConsumer aoColetar, MouseEvent evento) {
        int valor = acai.coletar();
        if (valor > 0) aoColetar.accept(valor);
        if (ciclo != null) ciclo.stop();
        camada.getChildren().remove(this);
        evento.consume();
    }
}
