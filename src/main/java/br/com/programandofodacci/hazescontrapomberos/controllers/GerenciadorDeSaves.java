package br.com.programandofodacci.hazescontrapomberos.controllers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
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
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Object TRAVA_SALVAMENTO = new Object();
    private static final int TENTATIVAS_DE_SALVAMENTO = 3;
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
        salvarProgresso(slot, onda, recursos, plantas, null, null, null);
    }

    public void salvarProgresso(int slot, int onda, int recursos, String plantas,
            Integer dinheiro, Integer nivelAcai, Integer nivelDisparajao) {
        SaveSlot dados = obter(slot);
        dados.onda = Math.max(1, onda);
        dados.recursos = Math.max(0, recursos);
        dados.plantas = plantas == null ? "" : plantas;
        if (dinheiro != null) dados.dinheiro = Math.max(0, dinheiro);
        if (nivelAcai != null) dados.nivelAcai = limitarNivel(nivelAcai);
        if (nivelDisparajao != null) dados.nivelDisparajao = limitarNivel(nivelDisparajao);
        salvarArquivo();
    }

    public void salvarProgresso(int slot, int onda, int recursos, String plantas,
            int dinheiro, String niveisVida, String niveisProducao, String niveisDisparo) {
        salvarProgresso(slot, onda, recursos, plantas, dinheiro, null, null);
        SaveSlot dados = obter(slot);
        dados.niveisVida = niveisVida;
        dados.niveisProducao = niveisProducao;
        dados.niveisDisparo = niveisDisparo;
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

    public int getDinheiro(int slot, int padrao) {
        Integer dinheiro = obter(slot).dinheiro;
        return Math.max(0, dinheiro == null ? padrao : dinheiro);
    }

    public int getNivelAcai(int slot) {
        return limitarNivel(obter(slot).nivelAcai);
    }

    public int getNivelDisparajao(int slot) {
        return limitarNivel(obter(slot).nivelDisparajao);
    }

    public String getNiveisVida(int slot) {
        return obter(slot).niveisVida;
    }

    public String getNiveisProducao(int slot) {
        return obter(slot).niveisProducao;
    }

    public String getNiveisDisparo(int slot) {
        return obter(slot).niveisDisparo;
    }

    public void excluir(int slot) {
        validarSlot(slot);
        arquivo.slots.set(slot - 1, new SaveSlot(slot));
        salvarArquivo();
    }

    public Path getCaminhoArquivo() {
        return ARQUIVO;
    }

    /** Moeda de rebirth compartilhada entre slots e preservada ao excluir um save. */
    public int getMoedasRebirth() {
        return Math.max(0, arquivo.moedasRebirth);
    }

    public void adicionarMoedasRebirth(int quantidade) {
        if (quantidade <= 0) return;
        arquivo.moedasRebirth = Math.max(0, arquivo.moedasRebirth) + quantidade;
        salvarArquivo();
    }

    public int getNivelUpgradeAcai(int slot) { return Math.max(0, Math.min(10, obter(slot).nivelUpgradeAcai)); }
    public int getNivelUpgradeDisparajao(int slot) { return Math.max(0, Math.min(10, obter(slot).nivelUpgradeDisparajao)); }
    public void setNiveisUpgrade(int slot, int acai, int disparajao) {
        SaveSlot dados = obter(slot);
        dados.nivelUpgradeAcai = Math.max(0, Math.min(10, acai));
        dados.nivelUpgradeDisparajao = Math.max(0, Math.min(10, disparajao));
        salvarArquivo();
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
        synchronized (TRAVA_SALVAMENTO) {
            Path temporario = null;
            try {
                Files.createDirectories(ARQUIVO.getParent());
                temporario = Files.createTempFile(ARQUIVO.getParent(), "saves-", ".tmp");
                Files.writeString(temporario, GSON.toJson(dados), StandardCharsets.UTF_8);

                IOException ultimaFalha = null;
                for (int tentativa = 0; tentativa < TENTATIVAS_DE_SALVAMENTO; tentativa++) {
                    try {
                        moverArquivoTemporario(temporario);
                        return;
                    } catch (IOException erro) {
                        ultimaFalha = erro;
                        if (tentativa + 1 < TENTATIVAS_DE_SALVAMENTO) {
                            try {
                                Thread.sleep(100L * (tentativa + 1));
                            } catch (InterruptedException interrompido) {
                                Thread.currentThread().interrupt();
                                throw new IOException("Salvamento interrompido.", interrompido);
                            }
                        }
                    }
                }
                throw ultimaFalha;
            }
            catch (IOException erro) {
                if (temporario != null) {
                    try {
                        Files.deleteIfExists(temporario);
                    } catch (IOException falhaAoLimpar) {
                        erro.addSuppressed(falhaAoLimpar);
                    }
                }
                throw new IllegalStateException("Não foi possível salvar " + ARQUIVO + ".", erro);
            }
        }
    }

    private static void moverArquivoTemporario(Path temporario) throws IOException {
        try {
            Files.move(temporario, ARQUIVO,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException naoSuportado) {
            Files.move(temporario, ARQUIVO, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void validarSlot(int slot) {
        if (slot < 1 || slot > TOTAL_SLOTS) {
            throw new IllegalArgumentException("O slot deve estar entre 1 e " + TOTAL_SLOTS + ".");
        }
    }

    private static int limitarNivel(int nivel) {
        return Math.max(0, Math.min(10, nivel));
    }

    private static final class SaveFile {
        int versao = 1;
        int moedasRebirth;
        List<SaveSlot> slots = new ArrayList<>();
    }

    private static final class SaveSlot {
        int numero;
        String criadoEm;
        String apelido = "Jogador";
        String dificuldade = "";
        int onda = 1;
        int recursos;
        Integer dinheiro;
        int nivelAcai;
        int nivelDisparajao;
        String niveisVida;
        String niveisProducao;
        String niveisDisparo;
        String plantas;
        int nivelUpgradeAcai;
        int nivelUpgradeDisparajao;

        SaveSlot() { }

        SaveSlot(int numero) {
            this.numero = numero;
        }
    }
}
