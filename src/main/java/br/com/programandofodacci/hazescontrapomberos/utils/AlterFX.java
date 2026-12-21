package br.com.programandofodacci.hazescontrapomberos.utils;

import br.com.programandofodacci.hazescontrapomberos.controllers.OpcoesDeJogo;
import br.com.programandofodacci.hazescontrapomberos.controllers.OpcoesDeJogo.AcaoTeclado;
import com.studiohartman.jamepad.ControllerState;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import fr.brouillard.oss.cssfx.CSSFX;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class AlterFX {
    private static final String IMGS = "/br/com/programandofodacci/hazescontrapomberos/imagens/";

    private VBox menuPrincipal;
    private ImageView titulo;
    private Label aviso;
    private Pane camadaFumaca;
    private Timeline emissorFumaca;
    private List<Button> botoesMenu = List.of();
    private int indiceSelecionado;
    private Pagina pagina = Pagina.MENU;
    private OpcoesDeJogo preferencias;
    private Controle controle;
    private AcaoTeclado teclaCaptura;
    private Label estadoControle;
    private HBox visualControle;
    private final Map<String, Label> indicadoresControle = new HashMap<>();

    public Button botaoDinamico(String image, String texto) {
        Image img = new Image(getClass().getResourceAsStream(IMGS + image));
        Canvas fundo = criarFundoBotao(img, 250, 64);

        Text textoBtn = new Text(texto);
        textoBtn.setFill(Color.BLACK);
        textoBtn.setFont(Font.font("ARIAL", FontWeight.BOLD, 24));

        StackPane conteudo = new StackPane(fundo, textoBtn);
        conteudo.setPrefSize(300, 64);
        conteudo.setAlignment(Pos.CENTER);

        Button btn = new Button();
        btn.setGraphic(conteudo);
        btn.setPadding(Insets.EMPTY);
        btn.setGraphicTextGap(0);
        btn.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        btn.setPrefSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
        btn.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        btn.setStyle("""
            -fx-background-color: transparent;
            -fx-background-insets: 0;
            -fx-border-color: transparent;
        """);
        return btn;
    }



    public void configurarMenu(VBox menuPrincipal, ImageView titulo, Label aviso,
            OpcoesDeJogo preferencias, Controle controle) {
        this.menuPrincipal = menuPrincipal;
        this.titulo = titulo;
        this.aviso = aviso;
        this.preferencias = preferencias;
        this.controle = controle;
        this.controle.setZonaMorta(preferencias.getZonaMortaControle());
        menuPrincipal.setFocusTraversable(true);
        menuPrincipal.addEventFilter(KeyEvent.KEY_PRESSED, this::tratarTecla);
        menuPrincipal.addEventFilter(MouseEvent.MOUSE_PRESSED, this::tratarMouse);
        mostrarMenu();
    }

    private void tratarTecla(KeyEvent evento) {
        if (teclaCaptura != null) {
            String mensagem;
            try {
                preferencias.setTecla(teclaCaptura, evento.getCode());
                mensagem = teclaCaptura.getDescricao() + " definido como " + evento.getCode().getName();
            } catch (IllegalArgumentException erro) {
                mensagem = erro.getMessage();
            }
            teclaCaptura = null;
            mostrarTecladoMouse();
            aviso.setText(mensagem);
            evento.consume();
            return;
        }

        KeyCode tecla = evento.getCode();
        if (tecla == preferencias.getTecla(AcaoTeclado.CIMA)) {
            moverSelecao(-1);
            evento.consume();
        } else if (tecla == preferencias.getTecla(AcaoTeclado.BAIXO)) {
            moverSelecao(1);
            evento.consume();
        } else if (tecla == preferencias.getTecla(AcaoTeclado.CONFIRMAR)) {
            confirmarSelecao();
            evento.consume();
        } else if (tecla == preferencias.getTecla(AcaoTeclado.VOLTAR)) {
            voltarPagina();
            evento.consume();
        }
    }

    private void tratarMouse(MouseEvent evento) {
        if (evento.getButton() == MouseButton.SECONDARY
                && preferencias.isBotaoDireitoVoltar() && pagina != Pagina.MENU) {
            voltarPagina();
            evento.consume();
        }
    }

    public void iniciarCSSFX() {
        CSSFX.start();
    }

    public Pane criarCenario(double largura, double altura) {
        Pane cenario = new Pane();
        cenario.setPrefSize(largura, altura);

        camadaFumaca = new Pane();
        camadaFumaca.setMouseTransparent(true);
        ImageView aviao = imagemCenaria("aviao.png", 310, 9, 83, 43, 0, 0, 166, 86);
        Pane grupoAviao = new Pane(aviao, criarFogoAviao(), camadaFumaca);
        grupoAviao.setLayoutX(875);
        grupoAviao.setLayoutY(95);
        grupoAviao.setMouseTransparent(true);

        cenario.getChildren().addAll(
            imagemCenaria("montanhasMenu.png", 0, 0, 500, 170, 0, 300, 1280, 174),
            grupoAviao,
            imagemCenaria("gramado.png", 0, 74, 500, 96, 0, 474, 1_280, 246),
            imagemCenaria("arvores.png", 107, 0, 55, 51, 235, 370, 160, 148),
            imagemCenaria("arvores.png", 218, 0, 25, 50, 625, 393, 75, 150),
            imagemCenaria("arvores.png", 415, 0, 50, 51, 890, 331, 165, 168),
            imagemCenaria("cerca.png", 0, 40, 487, 34, 0, 408, 1280, 90),
            imagemCenaria("celeiro.png", 0, 0, 77, 143, 0, 385, 175, 289)
        );
        iniciarRastroFumaca();
        cenario.setMouseTransparent(true);
        return cenario;
    }

    private void iniciarRastroFumaca() {
        emissorFumaca = new Timeline(
            new KeyFrame(Duration.millis(300), evento -> criarNuvemFumaca())
        );
        emissorFumaca.setCycleCount(Timeline.INDEFINITE);
        emissorFumaca.play();
    }

    private void criarNuvemFumaca() {
        Group nuvem = new Group(
            criarPuff(-4, 0, 8, 7, 0.65),
            criarPuff(3, -2, 9, 8, 0.72),
            criarPuff(10, 2, 7, 6, 0.55),
            criarPuff(1, 7, 6, 5, 0.5)
        );
        // A fumaça nasce na asa em chamas e sobe a partir dela.
        nuvem.setLayoutX(80);
        nuvem.setLayoutY(20);
        camadaFumaca.getChildren().add(nuvem);

        Duration duracao = Duration.millis(1800);
        TranslateTransition movimento = new TranslateTransition(duracao, nuvem);
        movimento.setByX(-16);
        movimento.setByY(-125);
        movimento.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition sumir = new FadeTransition(duracao, nuvem);
        sumir.setFromValue(0.8);
        sumir.setToValue(0);

        ParallelTransition animacao = new ParallelTransition(movimento, sumir);
        animacao.setOnFinished(evento -> camadaFumaca.getChildren().remove(nuvem));
        animacao.play();
    }

    private Ellipse criarPuff(double x, double y, double raioX, double raioY, double opacidade) {
        Ellipse puff = new Ellipse(0, 0, raioX, raioY);
        puff.setFill(Color.rgb(238, 242, 242, opacidade));
        puff.setTranslateX(x);
        puff.setTranslateY(y);
        return puff;
    }

    private Pane criarFogoAviao() {
        Pane fogo = new Pane();
        fogo.setMouseTransparent(true);
        // O fogo fica sobre a asa quebrada, junto ao encontro dela com a fuselagem.
        adicionarChama(fogo, 78, 39, 0.48, 380);
        adicionarChama(fogo, 88, 42, 0.34, 470);
        return fogo;
    }

    private void adicionarChama(Pane camada, double x, double y, double escala, double duracao) {
        Polygon externa = new Polygon(
            -15, 2, -20, -8, -13, -18, -10, -31, -4, -23,
            1, -43, 7, -27, 13, -36, 16, -19, 21, -8, 15, 2
        );
        externa.setFill(Color.ORANGERED);

        Polygon interna = new Polygon(
            -9, 1, -12, -8, -5, -18, -2, -29, 3, -18,
            8, -24, 11, -10, 7, 1
        );
        interna.setFill(Color.ORANGE);

        Polygon centro = new Polygon(-4, 1, -6, -7, -1, -15, 3, -8, 5, 1);
        centro.setFill(Color.YELLOW);

        Group chama = new Group(externa, interna, centro);
        chama.setLayoutX(x);
        chama.setLayoutY(y);
        chama.setScaleX(escala);
        chama.setScaleY(escala);
        camada.getChildren().add(chama);

        ScaleTransition animacao = new ScaleTransition(Duration.millis(duracao), chama);
        animacao.setFromX(escala * 0.92);
        animacao.setToX(escala * 1.08);
        animacao.setFromY(escala * 0.88);
        animacao.setToY(escala * 1.12);
        animacao.setAutoReverse(true);
        animacao.setCycleCount(Timeline.INDEFINITE);
        animacao.play();
    }

    private ImageView imagemCenaria(String arquivo, double xOrigem, double yOrigem,
            double larguraOrigem, double alturaOrigem, double x, double y,
            double largura, double altura) {
        Image imagem = new Image(getClass().getResourceAsStream(IMGS + arquivo));
        ImageView view = new ImageView(imagem);
        view.setViewport(new Rectangle2D(xOrigem, yOrigem, larguraOrigem, alturaOrigem));
        view.setFitWidth(largura);
        view.setFitHeight(altura);
        view.setPreserveRatio(false);
        view.setSmooth(false);
        view.setLayoutX(x);
        view.setLayoutY(y);
        view.setMouseTransparent(true);
        return view;
    }

    private void mostrarMenu() {
        pagina = Pagina.MENU;
        menuPrincipal.setSpacing(18);
        Button jogar = botaoDinamico("BotaoGenerico.png", "JOGAR");
        Button opcoes = botaoDinamico("BotaoGenerico.png", "OP\u00C7\u00D5ES");
        Button sair = botaoDinamico("BotaoGenerico.png", "SAIR");

        aviso.setText("Controle: direcional/anal\u00F3gico | A/Cross: escolher | B/Circle: voltar");
        jogar.setOnAction(evento -> aviso.setText("A fase do jogo ainda est\u00E1 sendo criada!"));
        opcoes.setOnAction(evento -> mostrarOpcoes());
        sair.setOnAction(evento -> javafx.application.Platform.exit());
        registrarBotoes(jogar, opcoes, sair);
        menuPrincipal.getChildren().setAll(titulo, jogar, opcoes, sair, aviso);
    }

    private void mostrarOpcoes() {
        pagina = Pagina.CATEGORIAS;
        menuPrincipal.setSpacing(8);
        Label cabecalho = criarTituloSecao("CONFIGURA\u00C7\u00D5ES");
        Button teclado = botaoDinamico("BotaoGenerico.png", "TECLADO E MOUSE");
        Button controles = botaoDinamico("BotaoGenerico.png", "CONTROLES");
        Button conta = botaoDinamico("BotaoGenerico.png", "CONTA E PVP");
        Button ranking = botaoDinamico("BotaoGenerico.png", "RANKING INFINITO");
        Button voltar = botaoDinamico("BotaoGenerico.png", "VOLTAR");
        teclado.setOnAction(evento -> mostrarTecladoMouse());
        controles.setOnAction(evento -> mostrarControles());
        conta.setOnAction(evento -> mostrarConta());
        ranking.setOnAction(evento -> mostrarRanking());
        voltar.setOnAction(evento -> mostrarMenu());
        registrarBotoes(teclado, controles, conta, ranking, voltar);
        VBox opcoes = new VBox(3, teclado, controles, conta, ranking, voltar);
        opcoes.setAlignment(Pos.CENTER);
        menuPrincipal.getChildren().setAll(titulo, cabecalho, criarPainel(opcoes));
        registrarBotoes(teclado, controles, conta, ranking, voltar);
    }

    private void mostrarTecladoMouse() {
        pagina = Pagina.TECLADO_MOUSE;
        menuPrincipal.setSpacing(7);
        Label cabecalho = criarTituloSecao("TECLADO E MOUSE");
        Label dicaMouse = criarTexto("Clique esquerdo seleciona. Clique direito pode voltar.");
        Button cima = botaoTecla(AcaoTeclado.CIMA);
        Button baixo = botaoTecla(AcaoTeclado.BAIXO);
        Button confirmar = botaoTecla(AcaoTeclado.CONFIRMAR);
        Button voltarTecla = botaoTecla(AcaoTeclado.VOLTAR);
        Button botaoDireito = botaoDinamico("BotaoGenerico.png",
            "DIREITO VOLTA: " + (preferencias.isBotaoDireitoVoltar() ? "SIM" : "NAO"));
        Button voltar = botaoDinamico("BotaoGenerico.png", "VOLTAR");
        botaoDireito.setOnAction(evento -> {
            preferencias.setBotaoDireitoVoltar(!preferencias.isBotaoDireitoVoltar());
            mostrarTecladoMouse();
        });
        voltar.setOnAction(evento -> voltarPagina());
        aviso.setText("Clique num comando e pressione a nova tecla.");
        registrarBotoes(cima, baixo, confirmar, voltarTecla, botaoDireito, voltar);
        menuPrincipal.getChildren().setAll(titulo, cabecalho, cima, baixo, confirmar,
            voltarTecla, dicaMouse, botaoDireito, aviso, voltar);
    }

    private Button botaoTecla(AcaoTeclado acao) {
        Button botao = botaoDinamico("BotaoGenerico.png",
            acao.getDescricao() + ": " + preferencias.getTecla(acao).getName());
        botao.setOnAction(evento -> {
            teclaCaptura = acao;
            aviso.setText("Pressione uma tecla para " + acao.getDescricao().toLowerCase() + ".");
        });
        return botao;
    }

    private void mostrarControles() {
        pagina = Pagina.CONTROLES;
        menuPrincipal.setSpacing(6);
        Label cabecalho = criarTituloSecao("CONTROLES");
        estadoControle = criarTexto("Conectando ao leitor de controles...");
        Label comandos = criarTexto("Direcional/analógico navega  |  A/Cross escolhe  |  B/Circle volta");
        comandos.setWrapText(true);
        Button menos = botaoDinamico("BotaoGenerico.png", "ZONA MORTA -");
        Button mais = botaoDinamico("BotaoGenerico.png", "ZONA MORTA +");
        Button voltar = botaoDinamico("BotaoGenerico.png", "VOLTAR");
        menos.setOnAction(evento -> ajustarZonaMorta(-0.05));
        mais.setOnAction(evento -> ajustarZonaMorta(0.05));
        voltar.setOnAction(evento -> voltarPagina());
        Label zona = criarTexto("Zona morta do analógico: "
                + Math.round(preferencias.getZonaMortaControle() * 100) + "%");
        registrarBotoes(menos, mais, voltar);
        VBox ajustes = new VBox(2, zona, menos, mais);
        ajustes.setAlignment(Pos.CENTER);
        visualControle = criarVisualControle();
        HBox conteudo = new HBox(22, visualControle, ajustes);
        conteudo.setAlignment(Pos.CENTER);
        VBox painel = criarPainel(estadoControle, comandos, conteudo);
        menuPrincipal.getChildren().setAll(titulo, cabecalho, painel, voltar);
        atualizarEstadoControle(null);
    }

    private HBox criarVisualControle() {
        indicadoresControle.clear();
        GridPane grade = new GridPane();
        grade.setAlignment(Pos.CENTER);
        grade.setHgap(5);
        grade.setVgap(5);
        String[][] mapa = {
            {"", "LB", "", "RB", ""},
            {"", "", "", "", ""},
            {"", "UP", "", "Y", "B"},
            {"LEFT", "DOWN", "RIGHT", "X", "A"},
            {"", "", "", "", ""},
            {"", "BACK", "START", "", ""}
        };
        for (int row = 0; row < mapa.length; row++) {
            for (int col = 0; col < mapa[row].length; col++) {
                String nome = mapa[row][col];
                if (nome.isEmpty()) continue;
                Label tecla = criarTexto(nome);
                tecla.getStyleClass().add("gamepad-button");
                tecla.setMinSize(48, 36);
                tecla.setAlignment(Pos.CENTER);
                indicadoresControle.put(nome, tecla);
                grade.add(tecla, col, row);
            }
        }
        Label legenda = criarTexto("BOTÕES DO CONTROLE");
        legenda.getStyleClass().add("menu-section-title");
        VBox caixa = new VBox(8, legenda, grade);
        caixa.setAlignment(Pos.CENTER);
        caixa.getStyleClass().add("config-subpanel");
        return new HBox(caixa);
    }

    public void atualizarEstadoControle(ControllerState estado) {
        if (estadoControle == null) return;
        boolean conectado = estado != null && estado.isConnected;
        estadoControle.setText(conectado
                ? "Conectado: " + estado.controllerType
                : "Nenhum controle conectado — conecte um controle USB ou Bluetooth.");
        if (visualControle != null) visualControle.setVisible(conectado);
        if (estado == null) return;
        marcar("UP", estado.dpadUp || estado.leftStickY < -0.65);
        marcar("DOWN", estado.dpadDown || estado.leftStickY > 0.65);
        marcar("LEFT", estado.dpadLeft || estado.leftStickX < -0.65);
        marcar("RIGHT", estado.dpadRight || estado.leftStickX > 0.65);
        marcar("A", estado.a); marcar("B", estado.b); marcar("X", estado.x); marcar("Y", estado.y);
        marcar("LB", estado.lb); marcar("RB", estado.rb);
        marcar("BACK", estado.back); marcar("START", estado.start);
    }

    private void marcar(String nome, boolean pressionado) {
        Label tecla = indicadoresControle.get(nome);
        if (tecla != null) tecla.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("pressed"), pressionado);
    }

    private void ajustarZonaMorta(double alteracao) {
        preferencias.setZonaMortaControle(preferencias.getZonaMortaControle() + alteracao);
        controle.setZonaMorta(preferencias.getZonaMortaControle());
        mostrarControles();
    }

    private void mostrarConta() {
        pagina = Pagina.CONTA;
        menuPrincipal.setSpacing(12);
        Label cabecalho = criarTituloSecao("CONTA E PVP");
        Label estado = criarTexto("Conta online ainda n\u00E3o conectada.");
        Label detalhe = criarTexto("O servidor de contas ainda não foi configurado. Este formulário não envia nem salva credenciais.");
        detalhe.setWrapText(true);
        TextField usuario = new TextField();
        usuario.setPromptText("Nome de usuário ou e-mail");
        usuario.setMaxWidth(340);
        PasswordField senha = new PasswordField();
        senha.setPromptText("Senha");
        senha.setMaxWidth(340);
        Button conectar = botaoDinamico("BotaoGenerico.png", "CONECTAR CONTA");
        conectar.setOnAction(evento -> aviso.setText("Servidor não configurado; nenhum dado foi enviado."));
        Button criar = botaoDinamico("BotaoGenerico.png", "CRIAR CONTA");
        criar.setOnAction(evento -> aviso.setText("Cadastro ficará disponível quando houver um servidor de contas."));
        Button voltar = botaoDinamico("BotaoGenerico.png", "VOLTAR");
        voltar.setOnAction(evento -> voltarPagina());
        registrarBotoes(conectar, criar, voltar);
        VBox formulario = new VBox(8, estado, usuario, senha, new HBox(5, conectar, criar), detalhe,
                criarTexto("A conta poderá identificar seu perfil no PvP e no ranking online."));
        formulario.setAlignment(Pos.CENTER);
        menuPrincipal.getChildren().setAll(titulo, cabecalho, criarPainel(formulario), voltar, aviso);
    }

    private void mostrarRanking() {
        pagina = Pagina.RANKING;
        menuPrincipal.setSpacing(12);
        Label cabecalho = criarTituloSecao("RANKING INFINITO");
        Label estado = criarTexto("Ranking online ainda n\u00E3o dispon\u00EDvel.");
        Label detalhe = criarTexto("Ele poder\u00E1 comparar a pontua\u00E7\u00E3o da fase infinita.");
        Label servidor = criarTexto("A fase e o servidor de contas ainda precisam ser criados.");
        Button voltar = botaoDinamico("BotaoGenerico.png", "VOLTAR");
        voltar.setOnAction(evento -> voltarPagina());
        registrarBotoes(voltar);
        menuPrincipal.getChildren().setAll(titulo, cabecalho,
                criarPainel(estado, detalhe, servidor), voltar);
    }

    private VBox criarPainel(Node... conteudo) {
        VBox painel = new VBox(8, conteudo);
        painel.setAlignment(Pos.CENTER);
        painel.setMaxWidth(780);
        painel.setPadding(new Insets(12, 18, 12, 18));
        painel.getStyleClass().add("config-panel");
        return painel;
    }

    private Label criarTituloSecao(String texto) {
        Label label = criarTexto(texto);
        label.getStyleClass().add("menu-section-title");
        return label;
    }

    private Label criarTexto(String texto) {
        Label label = new Label(texto);
        label.getStyleClass().add("menu-options-text");
        return label;
    }

    private void voltarPagina() {
        teclaCaptura = null;
        if (pagina == Pagina.CATEGORIAS) {
            mostrarMenu();
        } else if (pagina != Pagina.MENU) {
            mostrarOpcoes();
        }
    }

    private void registrarBotoes(Button... botoes) {
        botoesMenu = List.of(botoes);
        indiceSelecionado = 0;
        for (int i = 0; i < botoes.length; i++) {
            final int indice = i;
            botoes[i].setOnMouseEntered(evento -> {
                indiceSelecionado = indice;
                atualizarDestaque();
            });
        }
        atualizarDestaque();
    }

    public void moverSelecao(int direcao) {
        if (botoesMenu.isEmpty()) {
            return;
        }
        indiceSelecionado = Math.floorMod(indiceSelecionado + direcao, botoesMenu.size());
        atualizarDestaque();
    }

    public void confirmarSelecao() {
        if (!botoesMenu.isEmpty()) {
            botoesMenu.get(indiceSelecionado).fire();
        }
    }

    public void voltarComControle() {
        voltarPagina();
    }

    private enum Pagina {
        MENU,
        CATEGORIAS,
        TECLADO_MOUSE,
        CONTROLES,
        CONTA,
        RANKING
    }

    private void atualizarDestaque() {
        for (int i = 0; i < botoesMenu.size(); i++) {
            double escala = i == indiceSelecionado ? 1.06 : 1.0;
            botoesMenu.get(i).setScaleX(escala);
            botoesMenu.get(i).setScaleY(escala);
        }
    }

    private Canvas criarFundoBotao(Image imagem, double largura, double altura) {
        Canvas canvas = new Canvas(largura, altura);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setImageSmoothing(false);

        double[] sx = {5, 9, 53, 57};
        double[] sy = {20, 25, 39, 44};
        double[] dx = {0, 8, largura - 8, largura};
        double[] dy = {0, 10, altura - 10, altura};

        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 3; coluna++) {
                gc.drawImage(imagem,
                    sx[coluna], sy[linha], sx[coluna + 1] - sx[coluna], sy[linha + 1] - sy[linha],
                    dx[coluna], dy[linha], dx[coluna + 1] - dx[coluna], dy[linha + 1] - dy[linha]);
            }
        }
        return canvas;
    }
}
