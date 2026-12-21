package br.com.programandofodacci.hazescontrapomberos.controllers;

import java.util.prefs.Preferences;
import javafx.scene.input.KeyCode;

/** Preferencias locais do menu e dos comandos do jogo. */
public final class OpcoesDeJogo {
    private static final String TECLA_PREFIXO = "tecla.";
    private final Preferences preferencias = Preferences.userNodeForPackage(OpcoesDeJogo.class)
        .node("controles");

    public KeyCode getTecla(AcaoTeclado acao) {
        String valor = preferencias.get(TECLA_PREFIXO + acao.name(), acao.teclaPadrao.name());
        try {
            return KeyCode.valueOf(valor);
        } catch (IllegalArgumentException erro) {
            return acao.teclaPadrao;
        }
    }

    public void setTecla(AcaoTeclado acao, KeyCode tecla) {
        for (AcaoTeclado outraAcao : AcaoTeclado.values()) {
            if (outraAcao != acao && getTecla(outraAcao) == tecla) {
                throw new IllegalArgumentException("Essa tecla ja esta atribuida a "
                    + outraAcao.getDescricao().toLowerCase() + ".");
            }
        }
        preferencias.put(TECLA_PREFIXO + acao.name(), tecla.name());
    }

    public boolean isBotaoDireitoVoltar() {
        return preferencias.getBoolean("mouse.botaoDireitoVoltar", true);
    }

    public void setBotaoDireitoVoltar(boolean ativo) {
        preferencias.putBoolean("mouse.botaoDireitoVoltar", ativo);
    }

    public double getZonaMortaControle() {
        return preferencias.getDouble("controle.zonaMorta", 0.65);
    }

    public void setZonaMortaControle(double valor) {
        preferencias.putDouble("controle.zonaMorta", Math.max(0.2, Math.min(0.9, valor)));
    }

    public double getGradeInicioY() {
        return preferencias.getDouble("debug.gradeInicioY.v3", 445);
    }

    public void setGradeInicioY(double y) {
        double anterior = getGradeInicioY();
        double novo = Math.max(400, Math.min(620, y));
        preferencias.putDouble("debug.gradeInicioY.v3", novo);
        double fim = Math.max(novo + 20, Math.min(720, getGradeFimY() + novo - anterior));
        preferencias.putDouble("debug.gradeFimY.v3", fim);
    }

    public double getGradeFimY() {
        return preferencias.getDouble("debug.gradeFimY.v3", 703);
    }

    public double getGradeLarguraTopo() {
        return preferencias.getDouble("debug.gradeLarguraTopo", 0.55);
    }

    public void setGradeLarguraTopo(double largura) {
        preferencias.putDouble("debug.gradeLarguraTopo",
                Math.max(0.35, Math.min(getGradeLarguraBase(), largura)));
    }

    public double getGradeLarguraBase() {
        return preferencias.getDouble("debug.gradeLarguraBase", 1.0);
    }

    public void setGradeLarguraBase(double largura) {
        preferencias.putDouble("debug.gradeLarguraBase",
                Math.max(getGradeLarguraTopo(), Math.min(1.0, largura)));
    }

    public double getVolumeMusica() {
        return preferencias.getDouble("audio.volumeMusica", 0.5);
    }

    public void setVolumeMusica(double volume) {
        preferencias.putDouble("audio.volumeMusica", Math.max(0, Math.min(1, volume)));
    }

    public boolean isMusicaMutada() {
        return preferencias.getBoolean("audio.musicaMutada", false);
    }

    public void setMusicaMutada(boolean mutada) {
        preferencias.putBoolean("audio.musicaMutada", mutada);
    }

    public boolean isTelaCheia() {
        return preferencias.getBoolean("video.telaCheia", false);
    }

    public void setTelaCheia(boolean telaCheia) {
        preferencias.putBoolean("video.telaCheia", telaCheia);
    }

    public enum AcaoTeclado {
        CIMA("Cima", KeyCode.UP),
        BAIXO("Baixo", KeyCode.DOWN),
        CONFIRMAR("Confirmar", KeyCode.ENTER),
        VOLTAR("Voltar", KeyCode.ESCAPE);

        private final String descricao;
        private final KeyCode teclaPadrao;

        AcaoTeclado(String descricao, KeyCode teclaPadrao) {
            this.descricao = descricao;
            this.teclaPadrao = teclaPadrao;
        }

        public String getDescricao() {
            return descricao;
        }

        public KeyCode getTeclaPadrao() {
            return teclaPadrao;
        }
    }
}
