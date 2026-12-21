package br.com.programandofodacci.hazescontrapomberos.utils;

import br.com.programandofodacci.hazescontrapomberos.controllers.OpcoesDeJogo;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

/** Reproduz e controla a música de fundo do jogo. */
public final class MusicaDeJogo {
    private static final String RECURSO =
            "/br/com/programandofodacci/hazescontrapomberos/audio/musicaJogo.mp3";

    private final OpcoesDeJogo preferencias;
    private MediaPlayer player;

    public MusicaDeJogo(OpcoesDeJogo preferencias) {
        this.preferencias = preferencias;
    }

    public void iniciar() {
        if (player != null) return;
        var url = getClass().getResource(RECURSO);
        if (url == null) {
            CRL.setErrorLog("Arquivo da música não encontrado: " + RECURSO);
            return;
        }

        player = new MediaPlayer(new Media(url.toExternalForm()));
        player.setCycleCount(MediaPlayer.INDEFINITE);
        player.setVolume(preferencias.getVolumeMusica());
        player.setMute(preferencias.isMusicaMutada());
        player.setOnReady(player::play);
        player.setOnError(() -> CRL.setErrorLog("Erro ao reproduzir a música: "
                + player.getError()));
    }

    public void setVolume(double volume) {
        preferencias.setVolumeMusica(volume);
        if (player != null) player.setVolume(preferencias.getVolumeMusica());
    }

    public double getVolume() {
        return preferencias.getVolumeMusica();
    }

    public void setMutada(boolean mutada) {
        preferencias.setMusicaMutada(mutada);
        if (player != null) player.setMute(mutada);
    }

    public boolean isMutada() {
        return preferencias.isMusicaMutada();
    }

    public void reiniciar() {
        if (player == null) return;
        player.seek(Duration.ZERO);
        player.play();
    }

    public void parar() {
        if (player == null) return;
        player.stop();
        player.dispose();
        player = null;
    }
}
