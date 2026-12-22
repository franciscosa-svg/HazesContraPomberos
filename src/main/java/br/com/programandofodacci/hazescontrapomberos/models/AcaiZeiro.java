package br.com.programandofodacci.hazescontrapomberos.models;

import br.com.programandofodacci.hazescontrapomberos.models.enums.TipoPlanta;

/** Planta de utilidade que gera açaís para o jogador. */
public final class AcaiZeiro extends Planta {
    public static final int CUSTO = 50;
    public static final int VIDA_BASE = 100;
    public static final int COOLDOWN_PLANTIO_SEGUNDOS = 20;
    public static final int INTERVALO_GERACAO_SEGUNDOS = 24;
    private int nivelProducao;

    public AcaiZeiro() {
        super("Açaizeiro", VIDA_BASE, CUSTO, "acaiZeiro.png", 0, 0,
                TipoPlanta.UTILIDADE, COOLDOWN_PLANTIO_SEGUNDOS);
    }

    public Acai gerarAcai() {
        return new Acai(getValorAcaiGerado());
    }

    public int getIntervaloGeracaoSegundos() {
        return INTERVALO_GERACAO_SEGUNDOS;
    }

    public int getValorAcaiGerado() {
        return Acai.VALOR + nivelProducao * 5;
    }

    public void aplicarNivel(int novoNivel) {
        level = Math.max(0, Math.min(levelMAX, novoNivel));
        vida = VIDA_BASE + level * 5;
    }

    public int getNivelProducao() {
        return nivelProducao;
    }

    public void aplicarNivelProducao(int novoNivel) {
        nivelProducao = Math.max(0, Math.min(levelMAX, novoNivel));
    }

    @Override
    public Planta novaInstancia() {
        AcaiZeiro copia = new AcaiZeiro();
        copia.level = level;
        copia.custoLevel = custoLevel;
        copia.levelMAX = levelMAX;
        copia.vida = VIDA_BASE + level * 5;
        copia.nivelProducao = nivelProducao;
        copia.ativa = ativa;
        return copia;
    }
}
