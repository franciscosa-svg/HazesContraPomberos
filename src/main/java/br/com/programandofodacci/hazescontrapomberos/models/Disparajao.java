package br.com.programandofodacci.hazescontrapomberos.models;

import br.com.programandofodacci.hazescontrapomberos.models.enums.TipoPlanta;

/** Planta de ataque que lança feijões contra os zumbis na mesma fileira. */
public final class Disparajao extends Planta {
    public static final int CUSTO = 100;
    public static final int VIDA_BASE = 100;
    public static final int COOLDOWN_PLANTIO_SEGUNDOS = 25;
    public static final int DANO_FEIJAO = 25;
    private int nivelDisparo;

    public Disparajao() {
        super("Disparajão", VIDA_BASE, CUSTO, "disparajao.png", 0, DANO_FEIJAO,
                TipoPlanta.ATAQUE, COOLDOWN_PLANTIO_SEGUNDOS);
    }

    public void aplicarNivel(int novoNivel) {
        level = Math.max(0, Math.min(levelMAX, novoNivel));
        vida = VIDA_BASE + level * 5;
    }

    public double getIntervaloDisparoSegundos() {
        return Math.max(0.25, 1.25 - nivelDisparo * 0.1);
    }

    public int getNivelDisparo() {
        return nivelDisparo;
    }

    public void aplicarNivelDisparo(int novoNivel) {
        nivelDisparo = Math.max(0, Math.min(levelMAX, novoNivel));
    }

    @Override
    public Planta novaInstancia() {
        Disparajao copia = new Disparajao();
        copia.level = level;
        copia.custoLevel = custoLevel;
        copia.levelMAX = levelMAX;
        copia.vida = VIDA_BASE + level * 5;
        copia.nivelDisparo = nivelDisparo;
        copia.ativa = ativa;
        return copia;
    }
}
