package br.com.programandofodacci.hazescontrapomberos.controllers;

import br.com.programandofodacci.hazescontrapomberos.models.Planta;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Regras de seleção e plantio no tabuleiro da fase. */
public final class PlantaController {
    public static final int LINHAS = 5;
    public static final int COLUNAS = 9;

    private final Planta[][] tabuleiro = new Planta[LINHAS][COLUNAS];
    private final Map<String, Long> proximoPlantio = new HashMap<>();
    private Planta selecionada;
    private int recursos;

    public PlantaController() {
        this(150);
    }

    public PlantaController(int recursosIniciais) {
        if (recursosIniciais < 0) {
            throw new IllegalArgumentException("Os recursos iniciais não podem ser negativos.");
        }
        recursos = recursosIniciais;
    }

    public void selecionar(Planta planta) {
        selecionada = planta;
    }

    /** Planta a espécie selecionada na célula indicada, se houver espaço e recursos. */
    public ResultadoPlantio plantarSelecionada(int linha, int coluna) {
        if (linha < 0 || linha >= LINHAS || coluna < 0 || coluna >= COLUNAS) {
            return ResultadoPlantio.POSICAO_INVALIDA;
        }
        if (selecionada == null) {
            return ResultadoPlantio.SEM_PLANTA_SELECIONADA;
        }
        long agora = System.nanoTime();
        long disponivelEm = proximoPlantio.getOrDefault(selecionada.getNome(), 0L);
        if (agora < disponivelEm) {
            return ResultadoPlantio.EM_RECARGA;
        }
        if (tabuleiro[linha][coluna] != null) {
            return ResultadoPlantio.QUADRADO_OCUPADO;
        }
        if (recursos < selecionada.getCusto()) {
            return ResultadoPlantio.SEM_RECURSOS;
        }

        tabuleiro[linha][coluna] = selecionada.novaInstancia();
        recursos -= selecionada.getCusto();
        proximoPlantio.put(selecionada.getNome(), agora
                + TimeUnit.SECONDS.toNanos(selecionada.getCooldownPlantioSegundos()));
        return ResultadoPlantio.SUCESSO;
    }

    public int getSegundosDeRecarga(Planta planta) {
        if (planta == null) return 0;
        long restante = proximoPlantio.getOrDefault(planta.getNome(), 0L) - System.nanoTime();
        if (restante <= 0) return 0;
        return (int) Math.ceil((double) restante / TimeUnit.SECONDS.toNanos(1));
    }

    public Planta getPlanta(int linha, int coluna) {
        validarPosicao(linha, coluna);
        return tabuleiro[linha][coluna];
    }

    public void remover(int linha, int coluna) {
        validarPosicao(linha, coluna);
        tabuleiro[linha][coluna] = null;
    }

    public int getRecursos() {
        return recursos;
    }

    public void adicionarRecursos(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade de recursos não pode ser negativa.");
        }
        recursos += quantidade;
    }

    public Planta getSelecionada() {
        return selecionada;
    }

    private void validarPosicao(int linha, int coluna) {
        if (linha < 0 || linha >= LINHAS || coluna < 0 || coluna >= COLUNAS) {
            throw new IndexOutOfBoundsException("Posição fora do tabuleiro: " + linha + ", " + coluna);
        }
    }

    public enum ResultadoPlantio {
        SUCESSO,
        SEM_PLANTA_SELECIONADA,
        POSICAO_INVALIDA,
        QUADRADO_OCUPADO,
        SEM_RECURSOS,
        EM_RECARGA
    }
}
