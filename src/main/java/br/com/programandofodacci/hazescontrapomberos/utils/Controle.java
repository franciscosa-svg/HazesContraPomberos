package br.com.programandofodacci.hazescontrapomberos.utils;

import com.studiohartman.jamepad.Configuration;
import com.studiohartman.jamepad.ControllerManager;
import com.studiohartman.jamepad.ControllerState;
import java.util.function.Consumer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/** Lê os comandos do primeiro controle reconhecido pelo SDL/Jamepad. */
public class Controle {
    private ControllerManager gerenciador;
    private Timeline leitura;
    private boolean iniciado;
    private boolean analogoCimaPressionado;
    private boolean analogoBaixoPressionado;
    private double zonaMorta = 0.65;

    public boolean iniciar(Consumer<ControllerAcao> aoLer,
            Consumer<ControllerState> aoAtualizarEstado) {
        if (iniciado) {
            return true;
        }

        try {
            gerenciador = new ControllerManager(new Configuration());
            gerenciador.initSDLGamepad();
            iniciado = true;
        } catch (IllegalStateException | LinkageError erro) {
            CRL.setWarnLog("Controle nao iniciado: " + erro.getMessage());
            return false;
        }

        leitura = new Timeline(new KeyFrame(Duration.millis(40), evento -> {
            ControllerState estado = gerenciador.getState(0);
            aoAtualizarEstado.accept(estado);
            if (!estado.isConnected) {
                analogoCimaPressionado = false;
                analogoBaixoPressionado = false;
                return;
            }

            boolean analogoCima = estado.leftStickY < -zonaMorta;
            boolean analogoBaixo = estado.leftStickY > zonaMorta;
            boolean cima = estado.dpadUpJustPressed || analogoCima && !analogoCimaPressionado;
            boolean baixo = estado.dpadDownJustPressed || analogoBaixo && !analogoBaixoPressionado;

            analogoCimaPressionado = analogoCima;
            analogoBaixoPressionado = analogoBaixo;

            if (cima) {
                aoLer.accept(ControllerAcao.CIMA);
            }
            if (baixo) {
                aoLer.accept(ControllerAcao.BAIXO);
            }
            if (estado.aJustPressed || estado.startJustPressed) {
                aoLer.accept(ControllerAcao.CONFIRMAR);
            }
            if (estado.bJustPressed || estado.backJustPressed) {
                aoLer.accept(ControllerAcao.VOLTAR);
            }
        }));
        leitura.setCycleCount(Timeline.INDEFINITE);
        leitura.play();
        return true;
    }

    public void parar() {
        if (leitura != null) {
            leitura.stop();
            leitura = null;
        }
        if (iniciado && gerenciador != null) {
            gerenciador.quitSDLGamepad();
            iniciado = false;
        }
    }

    public void setZonaMorta(double valor) {
        zonaMorta = Math.max(0.2, Math.min(0.9, valor));
    }

    public String getNomeControle() {
        if (!iniciado || gerenciador == null) {
            return "Leitor de controle indisponivel";
        }
        ControllerState estado = gerenciador.getState(0);
        return estado.isConnected ? estado.controllerType : "Nenhum controle conectado";
    }

    public enum ControllerAcao {
        CIMA,
        BAIXO,
        CONFIRMAR,
        VOLTAR
    }
}
