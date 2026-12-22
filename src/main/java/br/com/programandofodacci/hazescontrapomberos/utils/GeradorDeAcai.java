package br.com.programandofodacci.hazescontrapomberos.utils;

import br.com.programandofodacci.hazescontrapomberos.models.AcaiZeiro;
import java.util.function.IntConsumer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

/** Agenda a produção de açaís de um açaizeiro colocado na fase. */
public final class GeradorDeAcai {
    private final AcaiZeiro planta;
    private Timeline geracao;

    public GeradorDeAcai(AcaiZeiro planta) {
        this.planta = planta;
    }

    public void iniciar(Pane camada, double x, double y, IntConsumer aoColetar) {
        iniciar(camada, x, y, aoColetar, true);
    }

    public void iniciar(Pane camada, double x, double y, IntConsumer aoColetar,
            boolean gerarImediatamente) {
        parar();
        if (gerarImediatamente) {
            new AcaiColetavel(camada, x, y, aoColetar, planta.getValorAcaiGerado());
        }
        geracao = new Timeline(new KeyFrame(
                Duration.seconds(planta.getIntervaloGeracaoSegundos()),
                evento -> new AcaiColetavel(camada, x, y, aoColetar, planta.getValorAcaiGerado())));
        geracao.setCycleCount(Timeline.INDEFINITE);
        geracao.play();
    }

    public void parar() {
        if (geracao == null) return;
        geracao.stop();
        geracao = null;
    }
}
