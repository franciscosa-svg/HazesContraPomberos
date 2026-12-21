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
