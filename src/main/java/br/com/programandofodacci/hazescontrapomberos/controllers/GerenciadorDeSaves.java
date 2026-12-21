package br.com.programandofodacci.hazescontrapomberos.controllers;

import java.time.Instant;
import java.util.Optional;
import java.util.prefs.Preferences;

/** Guarda localmente os cinco espaços de save disponíveis no menu. */
public final class GerenciadorDeSaves {
    public static final int TOTAL_SLOTS = 5;
    private final Preferences saves = Preferences.userNodeForPackage(GerenciadorDeSaves.class)
            .node("saves");

    public Optional<Instant> getCriadoEm(int slot) {
        validarSlot(slot);
        String valor = saves.get(chave(slot), null);
        if (valor == null) return Optional.empty();
        try {
            return Optional.of(Instant.parse(valor));
        } catch (RuntimeException erro) {
            saves.remove(chave(slot));
            return Optional.empty();
        }
    }

    public void criar(int slot) {
        validarSlot(slot);
        if (getCriadoEm(slot).isEmpty()) {
            saves.put(chave(slot), Instant.now().toString());
        }
    }

    public String getApelido(int slot) {
        validarSlot(slot);
        return saves.get(chave(slot) + ".apelido", "Jogador");
    }

    public void setApelido(int slot, String apelido) {
        validarSlot(slot);
        String limpo = apelido == null ? "" : apelido.trim();
        saves.put(chave(slot) + ".apelido", limpo.isEmpty() ? "Jogador" : limpo);
    }

    public String getDificuldade(int slot) {
        validarSlot(slot);
        return saves.get(chave(slot) + ".dificuldade", "");
    }

    public void setDificuldade(int slot, String dificuldade) {
        validarSlot(slot);
        saves.put(chave(slot) + ".dificuldade", dificuldade);
    }

    private String chave(int slot) {
        return "slot." + slot + ".criadoEm";
    }

    private void validarSlot(int slot) {
        if (slot < 1 || slot > TOTAL_SLOTS) {
            throw new IllegalArgumentException("O slot deve estar entre 1 e " + TOTAL_SLOTS + ".");
        }
    }
}
