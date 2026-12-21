package br.com.programandofodacci.hazescontrapomberos.models;

/** Recurso de 25 unidades produzido pelo açaizeiro. */
public final class Acai {
    public static final int VALOR = 25;
    private boolean coletado;

    /** Retorna o valor uma única vez, impedindo coleta duplicada. */
    public int coletar() {
        if (coletado) return 0;
        coletado = true;
        return VALOR;
    }

    public boolean isColetado() {
        return coletado;
    }
}
