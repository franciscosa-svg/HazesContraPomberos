package br.com.programandofodacci.hazescontrapomberos.models;

import br.com.programandofodacci.hazescontrapomberos.models.enums.TipoPlanta;

/** Planta de utilidade que gera açaís para o jogador. */
public final class AcaiZeiro extends Planta {
    public static final int CUSTO = 50;
    public static final int VIDA_BASE = 100;
    public static final int COOLDOWN_PLANTIO_SEGUNDOS = 20;
    public static final int INTERVALO_GERACAO_SEGUNDOS = 24;

    public AcaiZeiro() {
        super("Açaizeiro", VIDA_BASE, CUSTO, "acaiZeiro.png", 0, 0,
                TipoPlanta.UTILIDADE, COOLDOWN_PLANTIO_SEGUNDOS);
    }

    public Acai gerarAcai() {
        return new Acai();
    }

    public int getIntervaloGeracaoSegundos() {
        return INTERVALO_GERACAO_SEGUNDOS;
    }

    public int getValorAcaiGerado() {
        return Acai.VALOR;
    }

    @Override
    public Planta novaInstancia() {
        AcaiZeiro copia = new AcaiZeiro();
        copia.level = level;
        copia.custoLevel = custoLevel;
        copia.levelMAX = levelMAX;
        copia.ativa = ativa;
        return copia;
    }
}
