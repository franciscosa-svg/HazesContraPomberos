package br.com.programandofodacci.hazescontrapomberos.models;

import br.com.programandofodacci.hazescontrapomberos.models.enums.TipoPlanta;

/** Planta defensiva que envenena o zumbi depois de quatro ataques recebidos. */
public final class NozDoParana extends Planta {
    public static final int CUSTO = 50;
    public static final int VIDA_BASE = Disparajao.VIDA_BASE * 6;
    public static final int BONUS_VIDA_POR_NIVEL = 30;
    public static final int DANO_VENENO_BASE = 5;
    public static final int BONUS_VENENO_POR_NIVEL = 2;
    public static final int DURACAO_VENENO_SEGUNDOS = 4;
    public static final int ATAQUES_PARA_ENVENENAR = 4;
    public static final int COOLDOWN_PLANTIO_SEGUNDOS = 25;

    private int nivelVeneno;

    public NozDoParana() {
        super("Noz do Paraná", VIDA_BASE, CUSTO, "noz1.png", 0, 0,
                TipoPlanta.DEFESA, COOLDOWN_PLANTIO_SEGUNDOS);
    }

    public int getVidaMaxima() {
        return VIDA_BASE + level * BONUS_VIDA_POR_NIVEL;
    }

    public void aplicarNivelVida(int novoNivel) {
        level = Math.max(0, Math.min(levelMAX, novoNivel));
        vida = getVidaMaxima();
    }

    public void melhorarVida(int novoNivel) {
        int vidaMaximaAnterior = getVidaMaxima();
        level = Math.max(0, Math.min(levelMAX, novoNivel));
        vida = Math.min(getVidaMaxima(), vida + getVidaMaxima() - vidaMaximaAnterior);
    }

    public int getNivelVeneno() {
        return nivelVeneno;
    }

    public int getDanoVeneno() {
        return DANO_VENENO_BASE + nivelVeneno * BONUS_VENENO_POR_NIVEL;
    }

    public void aplicarNivelVeneno(int novoNivel) {
        nivelVeneno = Math.max(0, Math.min(levelMAX, novoNivel));
    }

    /** Retorna em qual dos três sprites de vida a noz está. */
    public int getEstagioSprite() {
        int porcentagemVida = (int) ((long) Math.max(0, vida) * 100 / getVidaMaxima());
        if (porcentagemVida >= 66) return 1;
        if (porcentagemVida >= 33) return 2;
        return 3;
    }

    @Override
    public Planta novaInstancia() {
        NozDoParana copia = new NozDoParana();
        copia.level = level;
        copia.custoLevel = custoLevel;
        copia.levelMAX = levelMAX;
        copia.vida = vida;
        copia.nivelVeneno = nivelVeneno;
        copia.ativa = ativa;
        return copia;
    }
}
