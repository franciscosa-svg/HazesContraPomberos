package br.com.programandofodacci.hazescontrapomberos.utils;

import br.com.programandofodacci.hazescontrapomberos.controllers.OpcoesDeJogo;
import br.com.programandofodacci.hazescontrapomberos.controllers.PlantaController;
import br.com.programandofodacci.hazescontrapomberos.models.AcaiZeiro;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Primeira tela jogável: plantio e coleta de açaís no cenário da fazenda. */
public final class FaseInicial {
    private final Pane raiz = new Pane();
    private final PlantaController plantas;
    private final AcaiZeiro açaizeiro = new AcaiZeiro();
    private final Label recursos = texto("AÇAÍS: 0");
    private final Label feedback = texto("");
    private final Button cartao;
    private final VBox caixaInfoPlanta = new VBox(5);
    private final Label numeroOnda = texto("ONDA 1");
    private final Rectangle preenchimentoOnda = new Rectangle();
    private final List<GeradorDeAcai> geradores = new ArrayList<>();
    private final List<Polygon> celulas = new ArrayList<>();
    private final Runnable aoVoltar;
    private final double largura;
    private final double altura;
    private final OpcoesDeJogo opcoes;
    private Timeline atualizador;
    private long inicioOndaNanos = System.nanoTime();
    private int ondaAtual = 1;
    private static final double DURACAO_ONDA_SEGUNDOS = 60;

    public FaseInicial(double largura, double altura, int recursosIniciais,
            OpcoesDeJogo opcoes, Runnable aoVoltar) {
        this.largura = largura;
        this.altura = altura;
        this.opcoes = opcoes;
        this.aoVoltar = aoVoltar;
        plantas = new PlantaController(recursosIniciais);
        cartao = new CartaoPlanta(açaizeiro, () -> {
            plantas.selecionar(açaizeiro);
            caixaInfoPlanta.setVisible(true);
            feedback.setText("");
        });
        configurarRaiz();
        criarTabuleiro();
        criarHud();
        atualizarHud();
        atualizador = new Timeline(new KeyFrame(Duration.millis(250), evento -> atualizarHud()));
        atualizador.setCycleCount(Timeline.INDEFINITE);
        atualizador.play();
    }

    public Pane getRaiz() {
        return raiz;
    }

    public void encerrar() {
        if (atualizador != null) atualizador.stop();
        geradores.forEach(GeradorDeAcai::parar);
        geradores.clear();
    }

    private void configurarRaiz() {
        raiz.setPrefSize(largura, altura);
        raiz.setMinSize(largura, altura);
        raiz.setMaxSize(largura, altura);
        raiz.setFocusTraversable(true);
        raiz.setOnKeyPressed(evento -> {
            if (evento.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                encerrar();
                aoVoltar.run();
                evento.consume();
            }
        });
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
        PlantaController.ResultadoPlantio resultado = plantas.plantarSelecionada(linha, coluna);
        switch (resultado) {
            case SUCESSO -> {
                ImageView imagem = new ImageView(SpriteAcaiZeiro.imagem());
                imagem.setFitWidth(115);
                imagem.setFitHeight(115);
                imagem.setPreserveRatio(true);
                imagem.setSmooth(false);
                imagem.setMouseTransparent(true);
                double centroX = (celula.getPoints().get(0) + celula.getPoints().get(2)
                        + celula.getPoints().get(4) + celula.getPoints().get(6)) / 4;
                double centroY = (celula.getPoints().get(1) + celula.getPoints().get(3)
                        + celula.getPoints().get(5) + celula.getPoints().get(7)) / 4;
                imagem.setLayoutX(centroX - 57.5);
                imagem.setLayoutY(centroY - 87);
                raiz.getChildren().add(imagem);
                GeradorDeAcai gerador = new GeradorDeAcai(açaizeiro);
                gerador.iniciar(raiz, centroX - 12, centroY + 8,
                        valor -> plantas.adicionarRecursos(valor));
                geradores.add(gerador);
            }
            case SEM_PLANTA_SELECIONADA -> feedback.setText("Selecione uma planta no cartão.");
            case POSICAO_INVALIDA -> feedback.setText("Escolha um quadrado do terreno.");
            case QUADRADO_OCUPADO -> feedback.setText("Esse quadrado já está ocupado.");
            case SEM_RECURSOS -> feedback.setText("Faltam açaís para plantar.");
            case EM_RECARGA -> feedback.setText("Aguarde a recarga do plantio.");
        }
        atualizarHud();
    }

    private void criarHud() {
        criarBarraOnda();

        cartao.setLayoutX(34);
        cartao.setLayoutY(18);
        cartao.setFocusTraversable(false);

        recursos.setLayoutX(126);
        recursos.setLayoutY(35);
        recursos.setMouseTransparent(true);

        feedback.setLayoutX(330);
        feedback.setLayoutY(112);
        feedback.setMaxWidth(610);
        feedback.setMouseTransparent(true);

        Button voltar = new Button("VOLTAR AO MENU");
        voltar.setLayoutX(largura - 210);
        voltar.setLayoutY(28);
        voltar.setOnAction(evento -> {
            encerrar();
            aoVoltar.run();
        });
        voltar.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-background-color: #b98243; "
                + "-fx-border-color: #4b321f; -fx-border-width: 3; -fx-text-fill: white;");

        criarCaixaInfoPlanta();
        raiz.getChildren().addAll(cartao, recursos, voltar, feedback, caixaInfoPlanta);
    }

    private void criarBarraOnda() {
        double x = largura / 2 - 150;
        double y = 72;
        Rectangle painel = new Rectangle(x, y, 300, 82);
        painel.setArcWidth(12);
        painel.setArcHeight(12);
        painel.setFill(Color.rgb(35, 76, 39, 0.94));
        painel.setStroke(Color.web("#d7a35c"));
        painel.setStrokeWidth(4);
        painel.setMouseTransparent(true);

        numeroOnda.setFont(Font.font("Arial", FontWeight.BOLD, 23));
        numeroOnda.setLayoutX(x + 28);
        numeroOnda.setLayoutY(y + 27);
        numeroOnda.setMouseTransparent(true);

        Rectangle trilho = new Rectangle(x + 232, y + 11, 35, 60);
        trilho.setArcWidth(6);
        trilho.setArcHeight(6);
        trilho.setFill(Color.web("#172b1b"));
        trilho.setStroke(Color.web("#8a5b31"));
        trilho.setStrokeWidth(3);
        trilho.setMouseTransparent(true);

        preenchimentoOnda.setX(x + 238);
        preenchimentoOnda.setY(y + 65);
        preenchimentoOnda.setWidth(23);
        preenchimentoOnda.setHeight(0);
        preenchimentoOnda.setFill(Color.web("#e6b634"));
        preenchimentoOnda.setMouseTransparent(true);

        raiz.getChildren().addAll(painel, numeroOnda, trilho, preenchimentoOnda);
    }

    private void criarCaixaInfoPlanta() {
        ImageView imagem = new ImageView(SpriteAcaiZeiro.imagem());
        imagem.setFitWidth(86);
        imagem.setFitHeight(86);
        imagem.setPreserveRatio(true);
        imagem.setSmooth(false);

        Label nome = texto(açaizeiro.getNome());
        nome.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        Label detalhes = texto("Custo: 50 açaís\nVida: 100\nTipo: Utilidade\nRecarga de plantio: 20 s");
        detalhes.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        VBox informacoes = new VBox(5, nome, detalhes);
        HBox conteudo = new HBox(10, imagem, informacoes);
        conteudo.setAlignment(Pos.CENTER_LEFT);
        caixaInfoPlanta.getChildren().setAll(conteudo);
        caixaInfoPlanta.setLayoutX(24);
        caixaInfoPlanta.setLayoutY(92);
        caixaInfoPlanta.setPadding(new Insets(9, 12, 9, 12));
        caixaInfoPlanta.setPrefSize(310, 112);
        caixaInfoPlanta.setMaxSize(310, 112);
        caixaInfoPlanta.setStyle("-fx-background-color: rgba(35,76,39,0.94); "
                + "-fx-background-radius: 7; -fx-border-color: #d7a35c; -fx-border-width: 3; "
                + "-fx-border-radius: 7; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 8, 0.2, 2, 3);");
        caixaInfoPlanta.setMouseTransparent(true);
        caixaInfoPlanta.setVisible(false);
    }

    private void atualizarHud() {
        recursos.setText("AÇAÍS: " + plantas.getRecursos());
        cartao.setDisable(plantas.getSegundosDeRecarga(açaizeiro) > 0);
        double decorrido = (System.nanoTime() - inicioOndaNanos) / 1_000_000_000.0;
        if (decorrido >= DURACAO_ONDA_SEGUNDOS) {
            ondaAtual++;
            inicioOndaNanos = System.nanoTime();
            decorrido = 0;
            numeroOnda.setText("ONDA " + ondaAtual);
        }
        double progresso = decorrido / DURACAO_ONDA_SEGUNDOS;
        preenchimentoOnda.setHeight(54 * progresso);
        preenchimentoOnda.setY(139 - 54 * progresso);
    }

    private static Label texto(String valor) {
        Label label = new Label(valor);
        label.setTextFill(Color.WHITE);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        label.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0.3, 1, 1);");
        return label;
    }
}
