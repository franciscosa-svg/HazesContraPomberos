package br.com.programandofodacci.hazescontrapomberos.models;

/** Recurso de 25 unidades produzido pelo açaizeiro. */
public final class Acai {
    public static final int VALOR = 25;
    private final int valor;
    private boolean coletado;

    public Acai() {
        this(VALOR);
    }

    public Acai(int valor) {
        this.valor = Math.max(0, valor);
    }

    /** Retorna o valor uma única vez, impedindo coleta duplicada. */
    public int coletar() {
        if (coletado) return 0;
        coletado = true;
        return valor;
    }

    public boolean isColetado() {
        return coletado;
    }
}
