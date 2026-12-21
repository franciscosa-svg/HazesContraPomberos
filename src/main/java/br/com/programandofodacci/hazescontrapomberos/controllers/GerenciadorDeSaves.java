package br.com.programandofodacci.hazescontrapomberos.controllers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.prefs.Preferences;

/** Guarda os cinco slots em um arquivo JSON legível no diretório do projeto. */
public final class GerenciadorDeSaves {
    public static final int TOTAL_SLOTS = 5;
    private static final Path ARQUIVO = Path.of(System.getProperty("user.dir"), "saves.json");
    private static final Path ARQUIVO_TEMPORARIO = ARQUIVO.resolveSibling("saves.json.tmp");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final SaveFile arquivo;

    public GerenciadorDeSaves() {
        arquivo = carregarArquivo();
    }

    public Optional<Instant> getCriadoEm(int slot) {
        SaveSlot dados = obter(slot);
        if (dados.criadoEm == null || dados.criadoEm.isBlank()) return Optional.empty();
        try {
            return Optional.of(Instant.parse(dados.criadoEm));
        } catch (RuntimeException erro) {
            dados.criadoEm = null;
            salvarArquivo();
            return Optional.empty();
        }
    }

    public void criar(int slot) {
        SaveSlot dados = obter(slot);
        if (dados.criadoEm == null || dados.criadoEm.isBlank()) {
            dados.criadoEm = Instant.now().toString();
            salvarArquivo();
        }
    }

    public String getApelido(int slot) {
        String apelido = obter(slot).apelido;
        return apelido == null || apelido.isBlank() ? "Jogador" : apelido;
    }

    public void setApelido(int slot, String apelido) {
        String limpo = apelido == null ? "" : apelido.trim();
        obter(slot).apelido = limpo.isEmpty() ? "Jogador" : limpo;
        salvarArquivo();
    }

    public String getDificuldade(int slot) {
        String dificuldade = obter(slot).dificuldade;
        return dificuldade == null ? "" : dificuldade;
    }

    public void setDificuldade(int slot, String dificuldade) {
        obter(slot).dificuldade = dificuldade == null ? "" : dificuldade;
        salvarArquivo();
    }

    public void salvarProgresso(int slot, int onda, int recursos, String plantas) {
        SaveSlot dados = obter(slot);
        dados.onda = Math.max(1, onda);
        dados.recursos = Math.max(0, recursos);
        dados.plantas = plantas == null ? "" : plantas;
        salvarArquivo();
    }

    public boolean temProgresso(int slot) {
        String plantas = obter(slot).plantas;
        return plantas != null;
    }

    public int getOnda(int slot) {
        return Math.max(1, obter(slot).onda);
    }

    public int getRecursos(int slot, int padrao) {
        SaveSlot dados = obter(slot);
        return Math.max(0, dados.plantas == null ? padrao : dados.recursos);
    }

    /** String de 45 posições, uma por célula do tabuleiro de 5 por 9. */
    public String getPlantas(int slot) {
        String plantas = obter(slot).plantas;
        return plantas == null ? "" : plantas;
    }

    public void excluir(int slot) {
        validarSlot(slot);
        arquivo.slots.set(slot - 1, new SaveSlot(slot));
        salvarArquivo();
    }

    public Path getCaminhoArquivo() {
        return ARQUIVO;
    }

    private SaveSlot obter(int slot) {
        validarSlot(slot);
        SaveSlot dados = arquivo.slots.get(slot - 1);
        if (dados == null) {
            dados = new SaveSlot(slot);
            arquivo.slots.set(slot - 1, dados);
        }
        return dados;
    }

    private SaveFile carregarArquivo() {
        if (Files.exists(ARQUIVO)) {
            try {
                SaveFile carregado = GSON.fromJson(Files.readString(ARQUIVO, StandardCharsets.UTF_8), SaveFile.class);
                if (carregado != null && carregado.slots != null) {
                    List<SaveSlot> slots = new ArrayList<>(TOTAL_SLOTS);
                    for (int i = 1; i <= TOTAL_SLOTS; i++) {
                        final int numero = i;
                        SaveSlot encontrado = carregado.slots.stream()
                                .filter(slot -> slot != null && slot.numero == numero)
                                .findFirst().orElse(null);
                        slots.add(encontrado == null ? new SaveSlot(i) : encontrado);
                    }
                    carregado.slots = slots;
                    return carregado;
                }
                throw new IllegalStateException("O arquivo saves.json não tem a estrutura esperada.");
            } catch (IOException | RuntimeException erro) {
                throw new IllegalStateException("Não foi possível ler " + ARQUIVO + ".", erro);
            }
        }

        SaveFile migrado = migrarPreferenciasAntigas();
        salvarArquivo(migrado);
        return migrado;
    }

    private SaveFile migrarPreferenciasAntigas() {
        SaveFile migrado = novoArquivo();
        Preferences antigas = Preferences.userNodeForPackage(GerenciadorDeSaves.class).node("saves");
        for (int i = 1; i <= TOTAL_SLOTS; i++) {
            SaveSlot slot = migrado.slots.get(i - 1);
            String base = "slot." + i + ".criadoEm";
            slot.criadoEm = antigas.get(base, null);
            slot.apelido = antigas.get(base + ".apelido", "Jogador");
            slot.dificuldade = antigas.get(base + ".dificuldade", "");
            slot.onda = antigas.getInt(base + ".onda", 1);
            slot.recursos = antigas.getInt(base + ".recursos", 0);
            slot.plantas = antigas.get(base + ".plantas", null);
        }
        return migrado;
    }

    private static SaveFile novoArquivo() {
        SaveFile novo = new SaveFile();
        novo.versao = 1;
        novo.slots = new ArrayList<>(TOTAL_SLOTS);
        for (int i = 1; i <= TOTAL_SLOTS; i++) novo.slots.add(new SaveSlot(i));
        return novo;
    }

    private void salvarArquivo() {
        salvarArquivo(arquivo);
    }

    private static void salvarArquivo(SaveFile dados) {
        try {
            Files.createDirectories(ARQUIVO.getParent());
            Files.writeString(ARQUIVO_TEMPORARIO, GSON.toJson(dados), StandardCharsets.UTF_8);
            try {
                Files.move(ARQUIVO_TEMPORARIO, ARQUIVO,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException naoAtomico) {
                Files.move(ARQUIVO_TEMPORARIO, ARQUIVO, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException erro) {
            throw new IllegalStateException("Não foi possível salvar " + ARQUIVO + ".", erro);
        }
    }

    private void validarSlot(int slot) {
        if (slot < 1 || slot > TOTAL_SLOTS) {
            throw new IllegalArgumentException("O slot deve estar entre 1 e " + TOTAL_SLOTS + ".");
        }
    }

    private static final class SaveFile {
        int versao = 1;
        List<SaveSlot> slots = new ArrayList<>();
    }

    private static final class SaveSlot {
        int numero;
        String criadoEm;
        String apelido = "Jogador";
        String dificuldade = "";
        int onda = 1;
        int recursos;
        String plantas;

        SaveSlot() { }

        SaveSlot(int numero) {
            this.numero = numero;
        }
    }
}
