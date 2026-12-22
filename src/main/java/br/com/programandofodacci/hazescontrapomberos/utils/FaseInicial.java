package br.com.programandofodacci.hazescontrapomberos.utils;

import br.com.programandofodacci.hazescontrapomberos.controllers.OpcoesDeJogo;
import br.com.programandofodacci.hazescontrapomberos.controllers.PlantaController;
import br.com.programandofodacci.hazescontrapomberos.controllers.GerenciadorDeSaves;
import br.com.programandofodacci.hazescontrapomberos.models.AcaiZeiro;
import br.com.programandofodacci.hazescontrapomberos.models.Disparajao;
import br.com.programandofodacci.hazescontrapomberos.models.NozDoParana;
import br.com.programandofodacci.hazescontrapomberos.models.Planta;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.util.Duration;

/** Primeira tela jogável: plantio e coleta de açaís no cenário da fazenda. */
public final class FaseInicial {
    private final Pane raiz = new Pane();
    private final PlantaController plantas;
    private final AcaiZeiro açaizeiro = new AcaiZeiro();
    private final Label recursos = texto("AÇAÍS: 0");
    private final Label feedback = texto("");
    private final Disparajao disparajao = new Disparajao();
    private final NozDoParana nozDoParana = new NozDoParana();
    private final CartaoPlanta cartaoAcai;
    private final CartaoPlanta cartaoDisparajao;
    private final CartaoPlanta cartaoNoz;
    private final VBox caixaInfoPlanta = new VBox(5);
    private final Label numeroOnda = texto("ONDA 1");
    private final Rectangle preenchimentoOnda = new Rectangle();
    private final List<GeradorDeAcai> geradores = new ArrayList<>();
    private final Map<Integer, ImageView> plantasVisuais = new HashMap<>();
    private final Map<Integer, PauseTransition> restauracoesDano = new HashMap<>();
    private final Map<Integer, GeradorDeAcai> geradoresPorCelula = new HashMap<>();
    private final List<Polygon> celulas = new ArrayList<>();
    private final Runnable aoVoltar;
    private final double largura;
    private final double altura;
    private final OpcoesDeJogo opcoes;
    private final GerenciadorDeSaves saves;
    private final int slotSave;
    private final int recursosIniciais;
    private final String apelidoSave;
    private final String dificuldadeSave;
    private final Label dinheiroHud = texto("$ 0");
    private final Label saldoMoedaRebirth = texto("0");
    private final VBox menuPausa = new VBox(8);
    private final List<ZumbiNaFase> zumbis = new ArrayList<>();
    private final List<Tiro> tiros = new ArrayList<>();
    private final Map<String, Long> proximoDisparo = new HashMap<>();
    private Button botaoPassagem;
    private Timeline atualizador;
    private Timeline geracaoNaturalAcai;
    private long proximoZumbiNanos;
    private int ondaAtual = 1;
    private boolean passagemAutomatica = true;
    private boolean ondaConcluida;
    private boolean fimDeJogo;
    private int totalZumbisOnda;
    private int zumbisGerados;
    private int zumbisDerrotados;
    private int ultimaLinhaZumbi = -1;
    private int checkpointOnda;
    private int checkpointRecursos;
    private int dinheiro;
    private int checkpointDinheiro;
    private String checkpointPlantas;
    private String checkpointNiveisVida;
    private String checkpointNiveisProducao;
    private String checkpointNiveisDisparo;
    private static final int DINHEIRO_INICIAL = 0;
    private static final int NIVEL_MAXIMO_PLANTA = 10;
    private static final double INTERVALO_BASE_ZUMBIS_SEGUNDOS = 8;
    private static final double ATRASO_INICIO_ONDA_SEGUNDOS = 28;
    private static final double INTERVALO_ACAI_NATURAL_SEGUNDOS = 8;
    private static final double PASSO_ATUALIZACAO_SEGUNDOS = 0.05;
    private static final long COOLDOWN_ATAQUE_ZUMBI_NANOS = 900_000_000L;

    public FaseInicial(double largura, double altura, int recursosIniciais,
            OpcoesDeJogo opcoes, GerenciadorDeSaves saves, int slotSave, Runnable aoVoltar) {
        this.largura = largura;
        this.altura = altura;
        this.opcoes = opcoes;
        this.saves = saves;
        this.slotSave = slotSave;
        this.recursosIniciais = recursosIniciais;
        this.apelidoSave = saves.getApelido(slotSave);
        this.dificuldadeSave = saves.getDificuldade(slotSave);
        this.aoVoltar = aoVoltar;
        caixaInfoPlanta.setVisible(false);
        boolean carregarSave = saves.temProgresso(slotSave);
        plantas = new PlantaController(carregarSave
                ? saves.getRecursos(slotSave, recursosIniciais) : recursosIniciais);
        dinheiro = carregarSave ? saves.getDinheiro(slotSave, DINHEIRO_INICIAL) : DINHEIRO_INICIAL;
        if (carregarSave) ondaAtual = saves.getOnda(slotSave);
        checkpointOnda = ondaAtual;
        checkpointRecursos = plantas.getRecursos();
        checkpointDinheiro = dinheiro;
        checkpointPlantas = carregarSave ? saves.getPlantas(slotSave) : "0".repeat(
                PlantaController.LINHAS * PlantaController.COLUNAS);
        int casas = PlantaController.LINHAS * PlantaController.COLUNAS;
        checkpointNiveisVida = carregarSave
                ? normalizarNiveis(saves.getNiveisVida(slotSave), checkpointPlantas,
                        saves.getNivelAcai(slotSave), saves.getNivelDisparajao(slotSave))
                : "0".repeat(casas);
        checkpointNiveisProducao = carregarSave && saves.getNiveisProducao(slotSave) != null
                ? normalizarNiveis(saves.getNiveisProducao(slotSave), checkpointPlantas, 0, 0)
                : "0".repeat(casas);
        checkpointNiveisDisparo = carregarSave && saves.getNiveisDisparo(slotSave) != null
                ? normalizarNiveis(saves.getNiveisDisparo(slotSave), checkpointPlantas, 0, 0)
                : "0".repeat(casas);
        numeroOnda.setText("ONDA " + ondaAtual);
        cartaoAcai = new CartaoPlanta(açaizeiro, () -> selecionarPlanta(açaizeiro));
        cartaoDisparajao = new CartaoPlanta(disparajao, () -> selecionarPlanta(disparajao));
        cartaoNoz = new CartaoPlanta(nozDoParana, () -> selecionarPlanta(nozDoParana));
        configurarRaiz();
        criarTabuleiro();
        if (carregarSave) restaurarPlantas(checkpointPlantas,
                checkpointNiveisVida, checkpointNiveisProducao, checkpointNiveisDisparo);
        criarHud();
        iniciarOnda();
        iniciarGeracaoNaturalDeAcai();
        atualizarHud();
        atualizador = new Timeline(new KeyFrame(Duration.millis(50), evento -> atualizarHud()));
        atualizador.setCycleCount(Timeline.INDEFINITE);
        atualizador.play();
    }

    public Pane getRaiz() {
        return raiz;
    }

    public void encerrar() {
        if (atualizador != null) atualizador.stop();
        if (geracaoNaturalAcai != null) geracaoNaturalAcai.stop();
        geradores.forEach(GeradorDeAcai::parar);
        geradores.clear();
    }

    private void configurarRaiz() {
        raiz.setPrefSize(largura, altura);
        raiz.setMinSize(largura, altura);
        raiz.setMaxSize(largura, altura);
        raiz.setFocusTraversable(true);
    }

    private void criarTabuleiro() {
        double yInicio = opcoes.getGradeInicioY();
        double yFim = Math.max(yInicio + 20, Math.min(altura, opcoes.getGradeFimY()));
        double alturaGrade = yFim - yInicio;
        double[] profundidade = {0, 0.14, 0.31, 0.52, 0.75, 1};
        double larguraTopo = opcoes.getGradeLarguraTopo();
        double larguraBase = opcoes.getGradeLarguraBase();

        for (int linha = 0; linha < PlantaController.LINHAS; linha++) {
            for (int coluna = 0; coluna < PlantaController.COLUNAS; coluna++) {
                double perto = profundidade[linha];
                double longe = profundidade[linha + 1];
                double yPerto = yInicio + alturaGrade * perto;
                double yLonge = yInicio + alturaGrade * longe;
                double wPerto = largura * (larguraTopo + (larguraBase - larguraTopo) * perto);
                double wLonge = largura * (larguraTopo + (larguraBase - larguraTopo) * longe);
                double xLPerto = (largura - wPerto) / 2 + wPerto * coluna / 9.0;
                double xRPerto = (largura - wPerto) / 2 + wPerto * (coluna + 1) / 9.0;
                double xLLonge = (largura - wLonge) / 2 + wLonge * coluna / 9.0;
                double xRLonge = (largura - wLonge) / 2 + wLonge * (coluna + 1) / 9.0;
                Polygon celula = new Polygon(xLPerto, yPerto, xRPerto, yPerto,
                        xRLonge, yLonge, xLLonge, yLonge);
                celula.setFill(Color.TRANSPARENT);
                celula.setStroke(Color.TRANSPARENT);
                celula.setStrokeWidth(2);
                final int l = linha;
                final int c = coluna;
                celula.setOnMouseEntered(evento -> {
                    celula.setFill(Color.color(0.9, 1, 0.55, 0.18));
                    celula.setStroke(Color.color(1, 0.95, 0.65, 0.7));
                });
                celula.setOnMouseExited(evento -> {
                    celula.setFill(Color.TRANSPARENT);
                    celula.setStroke(Color.TRANSPARENT);
                });
                celula.setOnMouseClicked(evento -> {
                    plantar(l, c, celula);
                    evento.consume();
                });
                celulas.add(celula);
                raiz.getChildren().add(celula);
            }
        }
    }

    private void plantar(int linha, int coluna, Polygon celula) {
        Planta jaPlantada = plantas.getPlanta(linha, coluna);
        if (jaPlantada != null) {
            plantas.selecionar(null);
            mostrarCaixaInfoPlanta(jaPlantada, true);
            feedback.setText("");
            return;
        }
        PlantaController.ResultadoPlantio resultado = plantas.plantarSelecionada(linha, coluna);
        switch (resultado) {
            case SUCESSO -> {
                adicionarVisualDaPlanta(celula, plantas.getPlanta(linha, coluna), true);
            }
            case SEM_PLANTA_SELECIONADA -> feedback.setText("");
            case POSICAO_INVALIDA -> feedback.setText("Escolha um quadrado do terreno.");
            case QUADRADO_OCUPADO -> feedback.setText("Esse quadrado já está ocupado.");
            case SEM_RECURSOS -> feedback.setText("Faltam açaís para plantar.");
            case EM_RECARGA -> feedback.setText("Aguarde a recarga do plantio.");
        }
        atualizarHud();
    }

    private void criarHud() {
        criarBarraOnda();

        cartaoAcai.setLayoutX(34);
        cartaoAcai.setLayoutY(18);
        cartaoAcai.setFocusTraversable(false);
        cartaoDisparajao.setLayoutX(105);
        cartaoDisparajao.setLayoutY(18);
        cartaoDisparajao.setFocusTraversable(false);
        cartaoNoz.setLayoutX(176);
        cartaoNoz.setLayoutY(18);
        cartaoNoz.setFocusTraversable(false);

        ImageView iconeDinheiro = new ImageView(new Image(getClass().getResourceAsStream(
                "/br/com/programandofodacci/hazescontrapomberos/imagens/dinheiroUpgrade.png")));
        iconeDinheiro.setFitWidth(34);
        iconeDinheiro.setFitHeight(34);
        iconeDinheiro.setPreserveRatio(true);
        iconeDinheiro.setSmooth(false);
        iconeDinheiro.setLayoutX(390);
        iconeDinheiro.setLayoutY(25);
        iconeDinheiro.setMouseTransparent(true);
        dinheiroHud.setLayoutX(429);
        dinheiroHud.setLayoutY(35);
        dinheiroHud.setMouseTransparent(true);

        recursos.setLayoutX(249);
        recursos.setLayoutY(35);
        recursos.setMouseTransparent(true);

        feedback.setLayoutX(330);
        feedback.setLayoutY(178);
        feedback.setMaxWidth(610);
        feedback.setMouseTransparent(true);

        Button menu = new Button("☰");
        menu.setLayoutX(largura - 72);
        menu.setLayoutY(22);
        menu.setPrefSize(48, 44);
        menu.setStyle("-fx-font-family: 'Segoe UI Symbol'; -fx-font-size: 25px; -fx-font-weight: bold; "
                + "-fx-background-color: #b98243; -fx-border-color: #4b321f; -fx-border-width: 3; "
                + "-fx-text-fill: white;");
        menu.setOnAction(evento -> menuPausa.setVisible(!menuPausa.isVisible()));

        criarMenuPausa();
        raiz.getChildren().addAll(cartaoAcai, cartaoDisparajao, cartaoNoz, recursos, iconeDinheiro,
                dinheiroHud, menu, feedback, caixaInfoPlanta, menuPausa);
    }

    private void criarMenuPausa() {
        botaoPassagem = new Button();
        botaoPassagem.setMaxWidth(Double.MAX_VALUE);
        botaoPassagem.setOnAction(evento -> {
            if (fimDeJogo) {
                reiniciarOnda();
            } else if (ondaConcluida) {
                avancarOnda();
                menuPausa.setVisible(false);
            } else {
                passagemAutomatica = !passagemAutomatica;
                atualizarTextoPassagem();
            }
        });
        Button sair = new Button("SAIR");
        sair.setMaxWidth(Double.MAX_VALUE);
        sair.setOnAction(evento -> {
            encerrar();
            aoVoltar.run();
        });
        String estilo = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-background-color: #b98243; "
                + "-fx-border-color: #4b321f; -fx-border-width: 3; -fx-text-fill: white;";
        botaoPassagem.setStyle(estilo + " -fx-font-size: 14px;");
        sair.setStyle(estilo);
        ImageView iconeRebirth = new ImageView(new Image(getClass().getResourceAsStream(
                "/br/com/programandofodacci/hazescontrapomberos/imagens/moedaRebirth.png")));
        iconeRebirth.setFitWidth(26);
        iconeRebirth.setFitHeight(26);
        iconeRebirth.setPreserveRatio(true);
        iconeRebirth.setSmooth(false);
        saldoMoedaRebirth.setText(String.valueOf(saves.getMoedasRebirth()));
        HBox linhaRebirth = new HBox(8, iconeRebirth, texto("MOEDAS DE REBIRTH:"), saldoMoedaRebirth);
        linhaRebirth.setAlignment(Pos.CENTER);
        linhaRebirth.setPadding(new Insets(3));
        atualizarTextoPassagem();
        menuPausa.getChildren().setAll(linhaRebirth, botaoPassagem, sair);
        menuPausa.setAlignment(Pos.CENTER);
        menuPausa.setPadding(new Insets(12));
        menuPausa.setLayoutX(largura - 270);
        menuPausa.setLayoutY(75);
        menuPausa.setPrefWidth(245);
        menuPausa.setStyle("-fx-background-color: rgba(35,76,39,0.97); -fx-background-radius: 7; "
                + "-fx-border-color: #d7a35c; -fx-border-width: 3; -fx-border-radius: 7;");
        menuPausa.setVisible(false);
    }

    private void criarBarraOnda() {
        double x = largura / 2 - 150;
        double y = 72;
        Rectangle painel = new Rectangle(x, y, 300, 72);
        painel.setArcWidth(12);
        painel.setArcHeight(12);
        painel.setFill(Color.rgb(35, 76, 39, 0.94));
        painel.setStroke(Color.web("#d7a35c"));
        painel.setStrokeWidth(4);
        painel.setMouseTransparent(true);

        numeroOnda.setFont(Font.font("Arial", FontWeight.BOLD, 23));
        numeroOnda.setLayoutX(x + 28);
        numeroOnda.setLayoutY(y + 22);
        numeroOnda.setMouseTransparent(true);

        Rectangle trilho = new Rectangle(x + 116, y + 24, 169, 25);
        trilho.setArcWidth(6);
        trilho.setArcHeight(6);
        trilho.setFill(Color.web("#172b1b"));
        trilho.setStroke(Color.web("#8a5b31"));
        trilho.setStrokeWidth(3);
        trilho.setMouseTransparent(true);

        preenchimentoOnda.setX(x + 120);
        preenchimentoOnda.setY(y + 28);
        preenchimentoOnda.setWidth(0);
        preenchimentoOnda.setHeight(17);
        preenchimentoOnda.setFill(Color.web("#e6b634"));
        preenchimentoOnda.setMouseTransparent(true);

        raiz.getChildren().addAll(painel, numeroOnda, trilho, preenchimentoOnda);
    }

    private void mostrarCaixaInfoPlanta(Planta planta) {
        mostrarCaixaInfoPlanta(planta, false);
    }

    private void mostrarCaixaInfoPlanta(Planta planta, boolean plantada) {
        ImageView imagem = new ImageView(imagemPlanta(planta));
        imagem.setFitWidth(86);
        imagem.setFitHeight(86);
        imagem.setPreserveRatio(true);
        imagem.setSmooth(false);

        Label nome = texto(planta.getNome());
        nome.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        String atributos = "Vida: " + planta.getVida() + " (nível " + planta.getLevel()
                + "/" + NIVEL_MAXIMO_PLANTA + ")";
        if (planta instanceof AcaiZeiro acai) {
            atributos += "\nProduz: " + acai.getValorAcaiGerado() + " açaís (nível "
                    + acai.getNivelProducao() + "/" + NIVEL_MAXIMO_PLANTA + ")";
        } else if (planta instanceof Disparajao atirador) {
            atributos += "\nDisparo: " + String.format(java.util.Locale.ROOT, "%.1f",
                    atirador.getIntervaloDisparoSegundos()) + " s (nível "
                    + atirador.getNivelDisparo() + "/" + NIVEL_MAXIMO_PLANTA + ")";
        } else if (planta instanceof NozDoParana noz) {
            atributos += "\nVeneno: " + noz.getDanoVeneno() + " de dano/s após 4 mordidas";
        }
        Label detalhes = texto("Custo: " + planta.getCusto() + " açaís\n" + atributos
                + "\nTipo: " + planta.getTipo() + "\nRecarga de plantio: "
                + planta.getCooldownPlantioSegundos() + " s");
        detalhes.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        VBox informacoes = new VBox(4, nome, detalhes);
        if (plantada && planta instanceof AcaiZeiro acai) {
            informacoes.getChildren().addAll(
                    botaoMelhoria("VIDA +5", acai.getLevel(), planta, Melhoria.VIDA),
                    botaoMelhoria("VALOR DO AÇAÍ +5", acai.getNivelProducao(), planta, Melhoria.PRODUCAO));
        } else if (plantada && planta instanceof Disparajao atirador) {
            informacoes.getChildren().addAll(
                    botaoMelhoria("VIDA +5", atirador.getLevel(), planta, Melhoria.VIDA),
                    botaoMelhoria("DISPARO -0,1 s", atirador.getNivelDisparo(), planta, Melhoria.DISPARO));
        } else if (plantada && planta instanceof NozDoParana noz) {
            informacoes.getChildren().addAll(
                    botaoMelhoria("VIDA +30", noz.getLevel(), planta, Melhoria.VIDA),
                    botaoMelhoria("VENENO +2 DANO/S", noz.getNivelVeneno(), planta, Melhoria.VENENO));
        } else {
            informacoes.getChildren().add(texto("Plante esta unidade para melhorá-la."));
        }
        HBox conteudo = new HBox(10, imagem, informacoes);
        conteudo.setAlignment(Pos.CENTER_LEFT);
        caixaInfoPlanta.getChildren().setAll(conteudo);
        caixaInfoPlanta.setLayoutX(24);
        caixaInfoPlanta.setLayoutY(92);
        caixaInfoPlanta.setPadding(new Insets(9, 12, 9, 12));
        caixaInfoPlanta.setPrefSize(365, plantada ? 230 : 190);
        caixaInfoPlanta.setMaxSize(365, plantada ? 230 : 190);
        caixaInfoPlanta.setStyle("-fx-background-color: rgba(35,76,39,0.94); "
                + "-fx-background-radius: 7; -fx-border-color: #d7a35c; -fx-border-width: 3; "
                + "-fx-border-radius: 7; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 8, 0.2, 2, 3);");
        caixaInfoPlanta.setMouseTransparent(false);
        caixaInfoPlanta.setVisible(true);
    }

    private int custoDinheiroMelhoria(int nivelDesejado) {
        return nivelDesejado * 100;
    }

    private int custoAcaiMelhoria(int nivelDesejado) {
        return nivelDesejado * 50;
    }

    private Button botaoMelhoria(String efeito, int nivelAtual, Planta planta, Melhoria melhoria) {
        int custoDinheiro = custoDinheiroMelhoria(nivelAtual + 1);
        int custoAcai = custoAcaiMelhoria(nivelAtual + 1);
        Button botao = new Button(nivelAtual >= NIVEL_MAXIMO_PLANTA ? efeito + ": NÍVEL MÁXIMO"
                : efeito + " — $" + custoDinheiro + " + " + custoAcai + " AÇAÍS");
        botao.setDisable(nivelAtual >= NIVEL_MAXIMO_PLANTA);
        botao.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-background-color: #b98243; "
                + "-fx-border-color: #4b321f; -fx-border-width: 2; -fx-text-fill: white;");
        botao.setOnAction(evento -> {
            evento.consume();
            melhorarPlanta(planta, melhoria);
        });
        return botao;
    }

    private void melhorarPlanta(Planta planta, Melhoria melhoria) {
        int nivelAtual = switch (melhoria) {
            case VIDA -> planta.getLevel();
            case PRODUCAO -> ((AcaiZeiro) planta).getNivelProducao();
            case DISPARO -> ((Disparajao) planta).getNivelDisparo();
            case VENENO -> ((NozDoParana) planta).getNivelVeneno();
        };
        if (nivelAtual >= NIVEL_MAXIMO_PLANTA) {
            feedback.setText("Essa planta já está no nível máximo.");
            return;
        }
        int proximoNivel = nivelAtual + 1;
        int custoDinheiro = custoDinheiroMelhoria(proximoNivel);
        int custoAcai = custoAcaiMelhoria(proximoNivel);
        if (dinheiro < custoDinheiro || plantas.getRecursos() < custoAcai) {
            feedback.setText("Faltam dinheiro ou açaís para comprar a melhoria.");
            return;
        }

        dinheiro -= custoDinheiro;
        plantas.gastarRecursos(custoAcai);
        switch (melhoria) {
            case VIDA -> {
                if (planta instanceof NozDoParana noz) {
                    noz.melhorarVida(proximoNivel);
                } else {
                    planta.setLevel(proximoNivel);
                    planta.setVida(planta.getVida() + 5);
                }
            }
            case PRODUCAO -> ((AcaiZeiro) planta).aplicarNivelProducao(proximoNivel);
            case DISPARO -> ((Disparajao) planta).aplicarNivelDisparo(proximoNivel);
            case VENENO -> ((NozDoParana) planta).aplicarNivelVeneno(proximoNivel);
        }
        atualizarSpriteNoz(planta);
        feedback.setText("Melhoria comprada! Nível " + proximoNivel + "/" + NIVEL_MAXIMO_PLANTA + ".");
        atualizarHud();
        mostrarCaixaInfoPlanta(planta, true);
    }

    private void selecionarPlanta(Planta planta) {
        if (plantas.getSelecionada() == planta) {
            plantas.selecionar(null);
            caixaInfoPlanta.setVisible(false);
        } else {
            plantas.selecionar(planta);
            mostrarCaixaInfoPlanta(planta);
        }
        feedback.setText("");
    }

    private Image imagemPlanta(Planta planta) {
        if (planta instanceof AcaiZeiro) return SpriteAcaiZeiro.imagem();
        if (planta instanceof Disparajao) return SpriteDisparajao.planta();
        if (planta instanceof NozDoParana noz) return SpriteNoz.imagem(noz.getEstagioSprite());
        return new Image(getClass().getResourceAsStream(
                "/br/com/programandofodacci/hazescontrapomberos/imagens/" + planta.getImg()));
    }

    private void atualizarSpriteNoz(Planta planta) {
        if (!(planta instanceof NozDoParana noz)) return;
        for (int linha = 0; linha < PlantaController.LINHAS; linha++) {
            for (int coluna = 0; coluna < PlantaController.COLUNAS; coluna++) {
                if (plantas.getPlanta(linha, coluna) == noz) {
                    ImageView visual = plantasVisuais.get(linha * PlantaController.COLUNAS + coluna);
                    if (visual != null) visual.setImage(SpriteNoz.imagem(noz.getEstagioSprite()));
                    return;
                }
            }
        }
    }

    private void atualizarHud() {
        dinheiroHud.setText("$ " + dinheiro);
        recursos.setText("AÇAÍS: " + plantas.getRecursos());
        cartaoAcai.setProgressoRecarga(plantas.getProgressoRecarga(açaizeiro));
        atualizarHudMoedas();
        cartaoDisparajao.setProgressoRecarga(plantas.getProgressoRecarga(disparajao));
        cartaoNoz.setProgressoRecarga(plantas.getProgressoRecarga(nozDoParana));
        cartaoAcai.setRecursosSuficientes(plantas.getRecursos() >= açaizeiro.getCusto());
        cartaoDisparajao.setRecursosSuficientes(plantas.getRecursos() >= disparajao.getCusto());
        cartaoNoz.setRecursosSuficientes(plantas.getRecursos() >= nozDoParana.getCusto());
        if (fimDeJogo || ondaConcluida) return;

        atualizarZumbis();
        atualizarDisparos();
        atualizarTiros();
        if (fimDeJogo) return;
        if (zumbisGerados == totalZumbisOnda && zumbis.isEmpty()) {
            ondaConcluida = true;
            preenchimentoOnda.setWidth(157);
            atualizarTextoPassagem();
            salvarProgressoDaOndaConcluida();
            if (passagemAutomatica) avancarOnda();
            else menuPausa.setVisible(true);
            return;
        }
        double progresso = Math.min(1,
                0.2 * zumbisGerados / totalZumbisOnda + 0.8 * zumbisDerrotados / totalZumbisOnda);
        preenchimentoOnda.setWidth(157 * progresso);
    }

    private void avancarOnda() {
        ondaAtual++;
        iniciarOnda();
    }

    private void atualizarTextoPassagem() {
        if (botaoPassagem == null) return;
        if (fimDeJogo) botaoPassagem.setText("RECOMEÇAR DO ZERO");
        else if (ondaConcluida) botaoPassagem.setText("INICIAR PRÓXIMA ONDA");
        else botaoPassagem.setText("AVANÇO AUTOMÁTICO: " + (passagemAutomatica ? "SIM" : "NÃO"));
    }

    private void iniciarOnda() {
        totalZumbisOnda = 2 + ondaAtual;
        zumbisGerados = 0;
        zumbisDerrotados = 0;
        ondaConcluida = false;
        fimDeJogo = false;
        numeroOnda.setText("ONDA " + ondaAtual);
        preenchimentoOnda.setWidth(0);
        proximoZumbiNanos = System.nanoTime()
                + (long) (ATRASO_INICIO_ONDA_SEGUNDOS * 1_000_000_000L);
        atualizarTextoPassagem();
    }

    private void atualizarZumbis() {
        long agora = System.nanoTime();
        double intervalo = Math.min(18, INTERVALO_BASE_ZUMBIS_SEGUNDOS + (ondaAtual - 1) * 1.25);
        if (zumbisGerados < totalZumbisOnda && agora >= proximoZumbiNanos) {
            criarZumbi(linhaParaProximoZumbi());
            zumbisGerados++;
            proximoZumbiNanos = agora + (long) ((intervalo + 4) * 1_000_000_000L);
        }

        double velocidadeBase = Math.max(12, 23 - (ondaAtual - 1) * 0.8) * 0.8;
        for (ZumbiNaFase zumbi : new ArrayList<>(zumbis)) {
            if (atualizarVeneno(zumbi, agora)) continue;
            if (atacarPlantaSePresente(zumbi)) continue;
            double velocidade = velocidadeBase * (zumbi.especial ? 1.18 : 1.0);
            zumbi.x -= velocidade * PASSO_ATUALIZACAO_SEGUNDOS;
            zumbi.visual.setLayoutX(zumbi.x);
            zumbi.visual.toFront();
            if (zumbi.x <= 100) {
                fimDeJogo = true;
                pausarGeracaoDeAcais();
                saves.adicionarMoedasRebirth(1);
                saves.excluir(slotSave);
                checkpointOnda = 1;
                checkpointRecursos = recursosIniciais;
                dinheiro = DINHEIRO_INICIAL;
                checkpointDinheiro = dinheiro;
                checkpointPlantas = "0".repeat(PlantaController.LINHAS * PlantaController.COLUNAS);
                checkpointNiveisVida = checkpointPlantas;
                checkpointNiveisProducao = checkpointPlantas;
                checkpointNiveisDisparo = checkpointPlantas;
                atualizarHudMoedas();
                feedback.setText("OS ZUMBIS CHEGARAM AO CELEIRO!");
                atualizarTextoPassagem();
                menuPausa.setVisible(true);
                return;
            }
        }
    }

    private int linhaParaProximoZumbi() {
        int linha;
        do {
            linha = java.util.concurrent.ThreadLocalRandom.current()
                    .nextInt(PlantaController.LINHAS);
        } while (PlantaController.LINHAS > 1 && linha == ultimaLinhaZumbi);
        ultimaLinhaZumbi = linha;
        return linha;
    }

    private void criarZumbi(int linha) {
        boolean especial = ondaAtual >= 4 && zumbisGerados % 3 == 0;
        ZumbiVisual visual = new ZumbiVisual(especial);
        double escala = 0.75 + linha * 0.08;
        double baseY = centroDaLinha(linha) + 8;
        double inicioX = largura - 80 * (1 + escala);
        visual.setScaleX(escala);
        visual.setScaleY(escala);
        visual.setLayoutX(inicioX);
        visual.setLayoutY(baseY - 160 * escala);
        raiz.getChildren().add(visual);
        zumbis.add(new ZumbiNaFase(linha, inicioX, escala, especial, visual));
    }

    private boolean atacarPlantaSePresente(ZumbiNaFase zumbi) {
        for (int coluna = PlantaController.COLUNAS - 1; coluna >= 0; coluna--) {
            Planta planta = plantas.getPlanta(zumbi.linha, coluna);
            if (planta == null) continue;
            Polygon celula = celulas.get(zumbi.linha * PlantaController.COLUNAS + coluna);
            double centroX = centroDaCelulaX(celula);
            if (zumbi.x > centroX + 62 || zumbi.x < centroX - 80) continue;

            zumbi.x = centroX + 62;
            zumbi.visual.setLayoutX(zumbi.x);
            zumbi.visual.toFront();
            long agora = System.nanoTime();
            if (agora >= zumbi.proximoAtaqueNanos) {
                planta.setVida(planta.getVida() - (zumbi.especial ? 25 : 18));
                zumbi.proximoAtaqueNanos = agora + COOLDOWN_ATAQUE_ZUMBI_NANOS;
                int indice = zumbi.linha * PlantaController.COLUNAS + coluna;
                ImageView imagem = plantasVisuais.get(indice);
                atualizarSpriteNoz(planta);
                if (imagem != null) animarDanoNaPlanta(indice, imagem);
                if (planta instanceof NozDoParana noz) {
                    if (zumbi.nozAtacada != noz) {
                        zumbi.nozAtacada = noz;
                        zumbi.ataquesContraNoz = 0;
                    }
                    zumbi.ataquesContraNoz++;
                    if (zumbi.ataquesContraNoz >= NozDoParana.ATAQUES_PARA_ENVENENAR) {
                        zumbi.ataquesContraNoz = 0;
                        aplicarVeneno(zumbi, noz.getDanoVeneno(), agora);
                    }
                } else {
                    zumbi.nozAtacada = null;
                    zumbi.ataquesContraNoz = 0;
                }
                if (planta.getVida() <= 0) {
                    plantas.remover(zumbi.linha, coluna);
                    ImageView imagemRemovida = plantasVisuais.remove(indice);
                    cancelarFlashDeDano(indice, imagemRemovida);
                    if (imagemRemovida != null) raiz.getChildren().remove(imagemRemovida);
                    GeradorDeAcai gerador = geradoresPorCelula.remove(indice);
                    if (gerador != null) {
                        gerador.parar();
                        geradores.remove(gerador);
                    }
                }
            }
            return true;
        }
        return false;
    }

    private void aplicarVeneno(ZumbiNaFase zumbi, int dano, long agora) {
        zumbi.danoVeneno = dano;
        zumbi.venenoAteNanos = agora
                + NozDoParana.DURACAO_VENENO_SEGUNDOS * 1_000_000_000L;
        zumbi.proximoDanoVenenoNanos = agora + 1_000_000_000L;

        Blend efeitoVeneno = new Blend(BlendMode.SRC_ATOP);
        efeitoVeneno.setTopInput(new ColorInput(
                0, 0,
                zumbi.visual.getBoundsInLocal().getWidth(),
                zumbi.visual.getBoundsInLocal().getHeight(),
                Color.rgb(80, 230, 70, 0.75)));
        zumbi.visual.setEffect(efeitoVeneno);
        feedback.setText("A Noz do Paraná envenenou um zumbi!");
    }

    private boolean atualizarVeneno(ZumbiNaFase zumbi, long agora) {
        if (zumbi.venenoAteNanos == 0) return false;

        while (agora >= zumbi.proximoDanoVenenoNanos
                && zumbi.proximoDanoVenenoNanos <= zumbi.venenoAteNanos) {
            zumbi.vida -= zumbi.danoVeneno;
            mostrarDanoVeneno(zumbi);
            zumbi.proximoDanoVenenoNanos += 1_000_000_000L;
            if (zumbi.vida <= 0) {
                derrotarZumbi(zumbi);
                return true;
            }
        }

        if (agora >= zumbi.venenoAteNanos) {
            zumbi.venenoAteNanos = 0;
            zumbi.visual.setEffect(null);
        }
        return false;
    }

    private void mostrarDanoVeneno(ZumbiNaFase zumbi) {
        Text indicador = new Text("-" + zumbi.danoVeneno);
        indicador.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        indicador.setFill(Color.LIMEGREEN);
        indicador.setStroke(Color.BLACK);
        indicador.setStrokeWidth(1);
        indicador.setMouseTransparent(true);
        indicador.setLayoutX(zumbi.x + 55 * zumbi.escala);
        indicador.setLayoutY(zumbi.visual.getLayoutY() + 80 * (1 - zumbi.escala) - 4);
        raiz.getChildren().add(indicador);
        indicador.toFront();

        FadeTransition desaparecer = new FadeTransition(Duration.millis(700), indicador);
        desaparecer.setFromValue(1);
        desaparecer.setToValue(0);
        TranslateTransition subir = new TranslateTransition(Duration.millis(700), indicador);
        subir.setByY(-28);
        ParallelTransition animacao = new ParallelTransition(desaparecer, subir);
        animacao.setOnFinished(evento -> raiz.getChildren().remove(indicador));
        animacao.play();
    }

    private void derrotarZumbi(ZumbiNaFase zumbi) {
        if (!zumbis.remove(zumbi)) return;
        raiz.getChildren().remove(zumbi.visual);
        zumbisDerrotados++;
        double chance = switch (dificuldadeSave) {
            case "FÁCIL" -> 0.40;
            case "DIFÍCIL" -> 0.15;
            default -> 0.25;
        };
        if (java.util.concurrent.ThreadLocalRandom.current().nextDouble() < chance) {
            dinheiro += zumbi.especial ? 100 : 50;
            feedback.setText("Um zumbi derrubou dinheiro!");
        }
    }

    private void animarDanoNaPlanta(int indice, ImageView imagem) {
        cancelarFlashDeDano(indice, imagem);

        Blend flashVermelho = new Blend(BlendMode.SRC_ATOP);
        flashVermelho.setTopInput(new ColorInput(
                0, 0,
                imagem.getBoundsInLocal().getWidth(),
                imagem.getBoundsInLocal().getHeight(),
                Color.rgb(255, 35, 35, 0.8)));
        imagem.setEffect(flashVermelho);

        PauseTransition restaurar = new PauseTransition(Duration.millis(220));
        restaurar.setOnFinished(evento -> {
            if (restauracoesDano.get(indice) == restaurar) {
                imagem.setEffect(null);
                restauracoesDano.remove(indice);
            }
        });
        restauracoesDano.put(indice, restaurar);
        restaurar.play();

        criarParticulasDeDano(imagem);
    }

    private void cancelarFlashDeDano(int indice, ImageView imagem) {
        PauseTransition restaurar = restauracoesDano.remove(indice);
        if (restaurar != null) restaurar.stop();
        if (imagem != null) imagem.setEffect(null);
    }

    private void criarParticulasDeDano(ImageView imagem) {
        double centroX = imagem.getLayoutX() + imagem.getBoundsInLocal().getWidth() / 2;
        double centroY = imagem.getLayoutY() + imagem.getBoundsInLocal().getHeight() / 2;

        for (int i = 0; i < 8; i++) {
            double angulo = Math.PI * 2 * i / 8;
            double distancia = 22 + Math.random() * 18;
            javafx.scene.shape.Circle particula = new javafx.scene.shape.Circle(
                    centroX, centroY, 3 + Math.random() * 2,
                    i % 2 == 0 ? Color.ORANGERED : Color.YELLOW);
            particula.setMouseTransparent(true);
            raiz.getChildren().add(particula);
            particula.toFront();

            TranslateTransition movimento = new TranslateTransition(Duration.millis(420), particula);
            movimento.setByX(Math.cos(angulo) * distancia);
            movimento.setByY(Math.sin(angulo) * distancia - 10);
            FadeTransition sumir = new FadeTransition(Duration.millis(420), particula);
            sumir.setFromValue(1);
            sumir.setToValue(0);

            ParallelTransition animacao = new ParallelTransition(movimento, sumir);
            animacao.setOnFinished(evento -> raiz.getChildren().remove(particula));
            animacao.play();
        }
    }

    private void atualizarDisparos() {
        long agora = System.nanoTime();
        for (int linha = 0; linha < PlantaController.LINHAS; linha++) {
            for (int coluna = 0; coluna < PlantaController.COLUNAS; coluna++) {
                if (!(plantas.getPlanta(linha, coluna) instanceof Disparajao)) continue;
                String chave = linha + ":" + coluna;
                if (agora < proximoDisparo.getOrDefault(chave, 0L)) continue;
                Polygon celula = celulas.get(linha * PlantaController.COLUNAS + coluna);
                double x = centroDaCelulaX(celula) + 23;
                Disparajao plantaDisparando = (Disparajao) plantas.getPlanta(linha, coluna);
                final int linhaAtual = linha;
                boolean alvo = zumbis.stream().anyMatch(z -> z.linha == linhaAtual && z.x > x);
                if (!alvo) continue;
                ImageView feijao = new ImageView(SpriteDisparajao.feijao());
                feijao.setFitWidth(30);
                feijao.setFitHeight(26);
                feijao.setPreserveRatio(true);
                feijao.setSmooth(false);
                feijao.setMouseTransparent(true);
                feijao.setLayoutX(x);
                feijao.setLayoutY(centroDaLinha(linha) - 67);
                raiz.getChildren().add(feijao);
                tiros.add(new Tiro(linha, x, feijao));
                proximoDisparo.put(chave, agora
                        + (long) (plantaDisparando.getIntervaloDisparoSegundos() * 1_000_000_000L));
            }
        }
    }

    private void atualizarTiros() {
        for (Tiro tiro : new ArrayList<>(tiros)) {
            tiro.x += 270 * PASSO_ATUALIZACAO_SEGUNDOS;
            tiro.visual.setLayoutX(tiro.x);
            ZumbiNaFase atingido = zumbis.stream()
                    .filter(z -> z.linha == tiro.linha
                            && tiro.x >= z.x - 80 * (z.escala - 1)
                            && tiro.x <= z.x + 80 * (z.escala + 1))
                    .findFirst().orElse(null);
            if (atingido != null) {
                removerTiro(tiro);
                atingido.vida -= Disparajao.DANO_FEIJAO;
                if (atingido.vida <= 0) derrotarZumbi(atingido);
            } else if (tiro.x > largura) {
                removerTiro(tiro);
            }
        }
    }

    private void removerTiro(Tiro tiro) {
        tiros.remove(tiro);
        raiz.getChildren().remove(tiro.visual);
    }

    private void reiniciarOnda() {
        zumbis.forEach(z -> raiz.getChildren().remove(z.visual));
        tiros.forEach(t -> raiz.getChildren().remove(t.visual));
        zumbis.clear();
        tiros.clear();
        proximoDisparo.clear();
        restaurarCheckpoint();
        feedback.setText("");
        menuPausa.setVisible(false);
        iniciarOnda();
        iniciarGeracaoNaturalDeAcai();
    }

    private void pausarGeracaoDeAcais() {
        if (geracaoNaturalAcai != null) {
            geracaoNaturalAcai.stop();
            geracaoNaturalAcai = null;
        }
        geradores.forEach(GeradorDeAcai::parar);
        raiz.getChildren().removeIf(node -> node instanceof AcaiColetavel);
    }

    private void iniciarGeracaoNaturalDeAcai() {
        if (geracaoNaturalAcai != null) geracaoNaturalAcai.stop();
        gerarAcaiNoTerreno();
        geracaoNaturalAcai = new Timeline(new KeyFrame(
                Duration.seconds(INTERVALO_ACAI_NATURAL_SEGUNDOS),
                evento -> gerarAcaiNoTerreno()));
        geracaoNaturalAcai.setCycleCount(Timeline.INDEFINITE);
        geracaoNaturalAcai.play();
    }

    private void gerarAcaiNoTerreno() {
        List<Integer> celulasLivres = new ArrayList<>();
        for (int linha = 0; linha < PlantaController.LINHAS; linha++) {
            for (int coluna = 0; coluna < PlantaController.COLUNAS; coluna++) {
                if (plantas.getPlanta(linha, coluna) == null) {
                    celulasLivres.add(linha * PlantaController.COLUNAS + coluna);
                }
            }
        }
        if (celulasLivres.isEmpty()) return;

        int indice = celulasLivres.get(java.util.concurrent.ThreadLocalRandom.current()
                .nextInt(celulasLivres.size()));
        Polygon celula = celulas.get(indice);
        double centroY = (celula.getPoints().get(1) + celula.getPoints().get(3)
                + celula.getPoints().get(5) + celula.getPoints().get(7)) / 4;
        new AcaiColetavel(raiz, centroDaCelulaX(celula) - 17, centroY, valor -> {
            plantas.adicionarRecursos(valor);
            atualizarHud();
        });
    }

    private double centroDaLinha(int linha) {
        Polygon celula = celulas.get(linha * PlantaController.COLUNAS + 4);
        return (celula.getPoints().get(1) + celula.getPoints().get(3)
                + celula.getPoints().get(5) + celula.getPoints().get(7)) / 4;
    }

    private double centroDaCelulaX(Polygon celula) {
        return (celula.getPoints().get(0) + celula.getPoints().get(2)
                + celula.getPoints().get(4) + celula.getPoints().get(6)) / 4;
    }

    private void restaurarPlantas(String mapaSalvo, String vidas, String producoes, String disparos) {
        if (mapaSalvo == null) return;
        int quantidade = Math.min(mapaSalvo.length(), PlantaController.LINHAS * PlantaController.COLUNAS);
        for (int indice = 0; indice < quantidade; indice++) {
            char codigo = mapaSalvo.charAt(indice);
            if (codigo != '1' && codigo != 'A' && codigo != 'D' && codigo != 'N') continue;
            int linha = indice / PlantaController.COLUNAS;
            int coluna = indice % PlantaController.COLUNAS;
            Planta planta = switch (codigo) {
                case 'D' -> disparajao.novaInstancia();
                case 'N' -> nozDoParana.novaInstancia();
                default -> açaizeiro.novaInstancia();
            };
            int nivelVida = nivelNaPosicao(vidas, indice);
            if (planta instanceof NozDoParana noz) {
                noz.aplicarNivelVida(nivelVida);
                noz.aplicarNivelVeneno(nivelNaPosicao(disparos, indice));
            } else {
                planta.setLevel(nivelVida);
                planta.setVida((codigo == 'D' ? Disparajao.VIDA_BASE : AcaiZeiro.VIDA_BASE)
                        + planta.getLevel() * 5);
            }
            if (planta instanceof AcaiZeiro acai) {
                acai.aplicarNivelProducao(nivelNaPosicao(producoes, indice));
            } else if (planta instanceof Disparajao atirador) {
                atirador.aplicarNivelDisparo(nivelNaPosicao(disparos, indice));
            }
            plantas.restaurarPlanta(linha, coluna, planta);
            adicionarVisualDaPlanta(celulas.get(indice), plantas.getPlanta(linha, coluna), false);
        }
    }

    private String normalizarNiveis(String niveis, String mapa, int nivelAcaiLegado,
            int nivelDisparajaoLegado) {
        int tamanho = PlantaController.LINHAS * PlantaController.COLUNAS;
        if (niveis != null && niveis.length() == tamanho) return niveis;
        StringBuilder resultado = new StringBuilder(tamanho);
        for (int indice = 0; indice < tamanho; indice++) {
            char tipo = mapa != null && indice < mapa.length() ? mapa.charAt(indice) : '0';
            int nivel = tipo == 'D' ? nivelDisparajaoLegado : tipo == 'A' || tipo == '1'
                    ? nivelAcaiLegado : 0;
            resultado.append(Character.forDigit(Math.max(0, Math.min(10, nivel)), 36));
        }
        return resultado.toString();
    }

    private int nivelNaPosicao(String niveis, int indice) {
        if (niveis == null || indice >= niveis.length()) return 0;
        int nivel = Character.digit(niveis.charAt(indice), 36);
        return Math.max(0, Math.min(NIVEL_MAXIMO_PLANTA, nivel));
    }

    private void adicionarVisualDaPlanta(Polygon celula, Planta planta, boolean gerarImediatamente) {
        ImageView imagem = new ImageView(imagemPlanta(planta));
        double alturaVisual = planta instanceof AcaiZeiro ? 140 : 95;
        imagem.setFitWidth(alturaVisual);
        imagem.setFitHeight(alturaVisual);
        imagem.setPreserveRatio(true);
        imagem.setSmooth(false);
        imagem.setMouseTransparent(true);
        double centroX = (celula.getPoints().get(0) + celula.getPoints().get(2)
                + celula.getPoints().get(4) + celula.getPoints().get(6)) / 4;
        double centroY = (celula.getPoints().get(1) + celula.getPoints().get(3)
                + celula.getPoints().get(5) + celula.getPoints().get(7)) / 4;
        double larguraVisual = Math.min(alturaVisual,
                alturaVisual * imagem.getImage().getWidth() / imagem.getImage().getHeight());
        double ajusteX = planta instanceof Disparajao ? 12 : 0;
        double ajusteY = planta instanceof Disparajao ? 85
                : planta instanceof NozDoParana ? 82 : 112;
        imagem.setLayoutX(centroX - larguraVisual / 2 - ajusteX);
        imagem.setLayoutY(centroY - ajusteY);
        raiz.getChildren().add(imagem);
        int indiceCelula = celulas.indexOf(celula);
        plantasVisuais.put(indiceCelula, imagem);

        if (planta instanceof AcaiZeiro) {
            GeradorDeAcai gerador = new GeradorDeAcai((AcaiZeiro) planta);
            gerador.iniciar(raiz, centroX - 12, centroY + 8, valor -> {
                plantas.adicionarRecursos(valor);
            }, gerarImediatamente);
            geradores.add(gerador);
            geradoresPorCelula.put(indiceCelula, gerador);
        }
    }

    private String serializarPlantas() {
        StringBuilder mapa = new StringBuilder(PlantaController.LINHAS * PlantaController.COLUNAS);
        for (int linha = 0; linha < PlantaController.LINHAS; linha++) {
            for (int coluna = 0; coluna < PlantaController.COLUNAS; coluna++) {
                Planta planta = plantas.getPlanta(linha, coluna);
                mapa.append(planta instanceof Disparajao ? 'D'
                        : planta instanceof NozDoParana ? 'N' : planta == null ? '0' : 'A');
            }
        }
        return mapa.toString();
    }

    private String serializarNivel(int atributo) {
        StringBuilder niveis = new StringBuilder(PlantaController.LINHAS * PlantaController.COLUNAS);
        for (int linha = 0; linha < PlantaController.LINHAS; linha++) {
            for (int coluna = 0; coluna < PlantaController.COLUNAS; coluna++) {
                Planta planta = plantas.getPlanta(linha, coluna);
                int nivel = 0;
                if (planta instanceof AcaiZeiro acai) {
                    nivel = atributo == 0 ? acai.getLevel()
                            : atributo == 1 ? acai.getNivelProducao() : 0;
                } else if (planta instanceof Disparajao atirador) {
                    nivel = atributo == 0 ? atirador.getLevel()
                            : atributo == 2 ? atirador.getNivelDisparo() : 0;
                } else if (planta instanceof NozDoParana noz) {
                    nivel = atributo == 0 ? noz.getLevel()
                            : atributo == 2 ? noz.getNivelVeneno() : 0;
                }
                niveis.append(Character.forDigit(Math.max(0, Math.min(10, nivel)), 36));
            }
        }
        return niveis.toString();
    }

    private void salvarProgressoDaOndaConcluida() {
        dinheiro += 100;
        checkpointOnda = ondaAtual + 1;
        checkpointRecursos = plantas.getRecursos();
        checkpointDinheiro = dinheiro;
        checkpointPlantas = serializarPlantas();
        checkpointNiveisVida = serializarNivel(0);
        checkpointNiveisProducao = serializarNivel(1);
        checkpointNiveisDisparo = serializarNivel(2);
        if (saves != null) {
            saves.criar(slotSave);
            saves.setApelido(slotSave, apelidoSave);
            saves.setDificuldade(slotSave, dificuldadeSave);
            saves.salvarProgresso(slotSave, checkpointOnda, checkpointRecursos, checkpointPlantas,
                    checkpointDinheiro, checkpointNiveisVida, checkpointNiveisProducao,
                    checkpointNiveisDisparo);
        }
    }

    private void atualizarHudMoedas() {
        saldoMoedaRebirth.setText(String.valueOf(saves.getMoedasRebirth()));
    }

    private void restaurarCheckpoint() {
        plantas.restaurarEstado(checkpointRecursos);
        dinheiro = checkpointDinheiro;
        geradores.forEach(GeradorDeAcai::parar);
        geradores.clear();
        raiz.getChildren().removeAll(plantasVisuais.values());
        plantasVisuais.clear();
        geradoresPorCelula.clear();
        proximoDisparo.clear();
        raiz.getChildren().removeIf(node -> node instanceof AcaiColetavel);
        restaurarPlantas(checkpointPlantas, checkpointNiveisVida,
                checkpointNiveisProducao, checkpointNiveisDisparo);
        ondaAtual = checkpointOnda;
    }

    private enum Melhoria {
        VIDA,
        PRODUCAO,
        DISPARO,
        VENENO
    }

    private static final class ZumbiNaFase {
        private final int linha;
        private final double escala;
        private final boolean especial;
        private final ZumbiVisual visual;
        private double x;
        private int vida = 100;
        private long proximoAtaqueNanos;
        private NozDoParana nozAtacada;
        private int ataquesContraNoz;
        private int danoVeneno;
        private long venenoAteNanos;
        private long proximoDanoVenenoNanos;

        private ZumbiNaFase(int linha, double x, double escala, boolean especial, ZumbiVisual visual) {
            this.linha = linha;
            this.x = x;
            this.escala = escala;
            this.especial = especial;
            this.visual = visual;
        }
    }

    private static final class Tiro {
        private final int linha;
        private final ImageView visual;
        private double x;

        private Tiro(int linha, double x, ImageView visual) {
            this.linha = linha;
            this.x = x;
            this.visual = visual;
        }
    }

    private static Label texto(String valor) {
        Label label = new Label(valor);
        label.setTextFill(Color.WHITE);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        label.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0.3, 1, 1);");
        return label;
    }
}
