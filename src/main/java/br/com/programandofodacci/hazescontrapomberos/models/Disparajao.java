package br.com.programandofodacci.hazescontrapomberos.models;

import br.com.programandofodacci.hazescontrapomberos.models.enums.TipoPlanta;

/** Planta de ataque que lança feijões contra os zumbis na mesma fileira. */
public final class Disparajao extends Planta {
    public static final int CUSTO = 125;
    public static final int VIDA_BASE = 100;
    public static final int COOLDOWN_PLANTIO_SEGUNDOS = 25;
    public static final int DANO_FEIJAO = 25;

    public Disparajao() {
        super("Disparajão", VIDA_BASE, CUSTO, "disparajao.png", 0, DANO_FEIJAO,
                TipoPlanta.ATAQUE, COOLDOWN_PLANTIO_SEGUNDOS);
    }

    @Override
    public Planta novaInstancia() {
        Disparajao copia = new Disparajao();
        copia.level = level;
        copia.custoLevel = custoLevel;
        copia.levelMAX = levelMAX;
        copia.ativa = ativa;
        return copia;
    }
}
