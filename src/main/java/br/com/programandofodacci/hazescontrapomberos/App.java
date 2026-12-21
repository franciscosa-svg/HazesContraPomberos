package br.com.programandofodacci.hazescontrapomberos;

import br.com.programandofodacci.hazescontrapomberos.utils.AlterFX;
import br.com.programandofodacci.hazescontrapomberos.utils.CLADAP;
import br.com.programandofodacci.hazescontrapomberos.utils.Controle;
import br.com.programandofodacci.hazescontrapomberos.utils.MusicaDeJogo;
import br.com.programandofodacci.hazescontrapomberos.utils.CRL;
import br.com.programandofodacci.hazescontrapomberos.controllers.OpcoesDeJogo;
import com.studiohartman.jamepad.ControllerState;
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class App extends GameApplication {
    private static final AlterFX AFX = new AlterFX();
    private static final CLADAP AP = new CLADAP();
    private static final Controle CONTROLE = new Controle();
    private static final OpcoesDeJogo OPCOES = new OpcoesDeJogo();
    private static final MusicaDeJogo MUSICA = new MusicaDeJogo(OPCOES);

    @Override
    protected void initGame() {
        CRL.setInfoLog("INICIANDO JOGO");
    }

    @Override
    protected void initUI() {
        CRL.setDebugLog("INICIANDO MENU PRINCIPAL");

        Image imagemTitulo = new Image(getClass().getResourceAsStream(
            "/br/com/programandofodacci/hazescontrapomberos/imagens/titulo.png"
        ));
        ImageView titulo = new ImageView(imagemTitulo);
        titulo.setFitWidth(440);
        titulo.setFitHeight(160);
        titulo.setPreserveRatio(true);
        titulo.setSmooth(true);

        Label aviso = new Label();
        aviso.getStyleClass().add("game-notice");

        VBox menuPrincipal = new VBox(18);
        menuPrincipal.setAlignment(Pos.CENTER);
        AFX.configurarMenu(menuPrincipal, titulo, aviso, OPCOES, CONTROLE, MUSICA);

        Pane cenario = AFX.criarCenario(getAppWidth(), getAppHeight());
        StackPane fundo = new StackPane(cenario, menuPrincipal);
        fundo.setPrefSize(getAppWidth(), getAppHeight());
        fundo.getStyleClass().add("menu-root");
        fundo.getStylesheets().add(getClass().getResource(
            "/br/com/programandofodacci/hazescontrapomberos/menus/menu.css"
        ).toExternalForm());
        addUINode(fundo, 0, 0);
        AFX.iniciarCSSFX();
        MUSICA.iniciar();
        CONTROLE.iniciar(acao -> {
            switch (acao) {
                case CIMA -> AFX.moverSelecao(-1);
                case BAIXO -> AFX.moverSelecao(1);
                case CONFIRMAR -> AFX.confirmarSelecao();
                case VOLTAR -> AFX.voltarComControle();
            }
        }, AFX::atualizarEstadoControle);
        Runtime.getRuntime().addShutdownHook(
            new Thread(CONTROLE::parar, "encerrar-controle")
        );

        Platform.runLater(() -> getGameScene().setCursor(Cursor.DEFAULT));
    }

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1280);
        settings.setHeight(720);
        settings.setTitle("Hazes Contra Pomberos");
        settings.setVersion("1.0");
        settings.setMainMenuEnabled(false);
    }

    public static void main(String[] args) {
        try {
            for (String arg : args) {
                CRL.setDebugLog(arg);
            }
            CRL.setInfoLog(System.getProperty("user.dir") +  AP.formatarCaminho("/"));
            launch(args);
        } catch (Exception e) {
            CRL.setErrorLog(e.getMessage());
        }
    }
}
