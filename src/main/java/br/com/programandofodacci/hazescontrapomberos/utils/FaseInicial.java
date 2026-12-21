package br.com.programandofodacci.hazescontrapomberos.utils;

import br.com.programandofodacci.hazescontrapomberos.controllers.OpcoesDeJogo;
import br.com.programandofodacci.hazescontrapomberos.controllers.PlantaController;
import br.com.programandofodacci.hazescontrapomberos.controllers.GerenciadorDeSaves;
import br.com.programandofodacci.hazescontrapomberos.models.AcaiZeiro;
import br.com.programandofodacci.hazescontrapomberos.models.Disparajao;
import br.com.programandofodacci.hazescontrapomberos.models.Planta;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.util.Duration;

/** Primeira tela jogável: plantio e coleta de açaís no cenário da fazenda. */
public final class FaseInicial {
    private final Pane raiz = new Pane();
    private final PlantaController plantas;
    private final AcaiZeiro açaizeiro = new AcaiZeiro();
    private final Label recursos = texto("AÇAÍS: 0");
    private final Label feedback = texto("");
    private final Disparajao disparajao = new Disparajao();
    private final CartaoPlanta cartaoAcai;
    private final CartaoPlanta cartaoDisparajao;
    private final VBox caixaInfoPlanta = new VBox(5);
    private final Label numeroOnda = texto("ONDA 1");
    private final Rectangle preenchimentoOnda = new Rectangle();
    private final List<GeradorDeAcai> geradores = new ArrayList<>();
    private final List<ImageView> plantasVisuais = new ArrayList<>();
    private final List<Polygon> celulas = new ArrayList<>();
    private final Runnable aoVoltar;
    private final double largura;
    private final double altura;
    private final OpcoesDeJogo opcoes;
    private final GerenciadorDeSaves saves;
    private final int slotSave;
    private final VBox menuPausa = new VBox(8);
    private final List<ZumbiNaFase> zumbis = new ArrayList<>();
    private final List<Tiro> tiros = new ArrayList<>();
    private final Map<String, Long> proximoDisparo = new HashMap<>();
    private Button botaoPassagem;
    private Timeline atualizador;
    private long proximoZumbiNanos;
    private int ondaAtual = 1;
    private boolean passagemAutomatica = true;
    private boolean ondaConcluida;
    private boolean fimDeJogo;
    private int totalZumbisOnda;
    private int zumbisGerados;
    private int zumbisDerrotados;
    private int checkpointOnda;
    private int checkpointRecursos;
    private String checkpointPlantas;
    private static final double INTERVALO_BASE_ZUMBIS_SEGUNDOS = 8;
    private static final double PASSO_ATUALIZACAO_SEGUNDOS = 0.05;

    public FaseInicial(double largura, double altura, int recursosIniciais,
            OpcoesDeJogo opcoes, GerenciadorDeSaves saves, int slotSave, Runnable aoVoltar) {
        this.largura = largura;
        this.altura = altura;
        this.opcoes = opcoes;
        this.saves = saves;
        this.slotSave = slotSave;
        this.aoVoltar = aoVoltar;
        caixaInfoPlanta.setVisible(false);
        boolean carregarSave = saves.temProgresso(slotSave);
        plantas = new PlantaController(carregarSave
                ? saves.getRecursos(slotSave, recursosIniciais) : recursosIniciais);
        if (carregarSave) ondaAtual = saves.getOnda(slotSave);
        checkpointOnda = ondaAtual;
        checkpointRecursos = plantas.getRecursos();
        checkpointPlantas = carregarSave ? saves.getPlantas(slotSave) : "0".repeat(
                PlantaController.LINHAS * PlantaController.COLUNAS);
        numeroOnda.setText("ONDA " + ondaAtual);
        cartaoAcai = new CartaoPlanta(açaizeiro, () -> selecionarPlanta(açaizeiro));
        cartaoDisparajao = new CartaoPlanta(disparajao, () -> selecionarPlanta(disparajao));
        configurarRaiz();
        criarTabuleiro();
        if (carregarSave) restaurarPlantas(saves.getPlantas(slotSave));
        criarHud();
        iniciarOnda();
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

        recursos.setLayoutX(178);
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
        raiz.getChildren().addAll(cartaoAcai, cartaoDisparajao, recursos, menu, feedback, caixaInfoPlanta, menuPausa);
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
        atualizarTextoPassagem();
        menuPausa.getChildren().setAll(botaoPassagem, sair);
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
        ImageView imagem = new ImageView(imagemPlanta(planta));
        imagem.setFitWidth(86);
        imagem.setFitHeight(86);
        imagem.setPreserveRatio(true);
        imagem.setSmooth(false);

        Label nome = texto(planta.getNome());
        nome.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        Label detalhes = texto("Custo: " + planta.getCusto() + " açaís\nVida: " + planta.getVida()
                + "\nTipo: " + planta.getTipo() + "\nRecarga de plantio: "
                + planta.getCooldownPlantioSegundos() + " s");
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
        caixaInfoPlanta.setVisible(true);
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
        return new Image(getClass().getResourceAsStream(
                "/br/com/programandofodacci/hazescontrapomberos/imagens/" + planta.getImg()));
    }

    private void atualizarHud() {
        recursos.setText("AÇAÍS: " + plantas.getRecursos());
        cartaoAcai.setProgressoRecarga(plantas.getProgressoRecarga(açaizeiro));
        cartaoDisparajao.setProgressoRecarga(plantas.getProgressoRecarga(disparajao));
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
        if (fimDeJogo) botaoPassagem.setText("RECOMEÇAR ONDA");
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
        double intervalo = Math.min(18, INTERVALO_BASE_ZUMBIS_SEGUNDOS + (ondaAtual - 1) * 1.25);
        proximoZumbiNanos = System.nanoTime() + (long) (intervalo * 1_000_000_000L);
        atualizarTextoPassagem();
    }

    private void atualizarZumbis() {
        long agora = System.nanoTime();
        double intervalo = Math.min(18, INTERVALO_BASE_ZUMBIS_SEGUNDOS + (ondaAtual - 1) * 1.25);
        if (zumbisGerados < totalZumbisOnda && agora >= proximoZumbiNanos) {
            criarZumbi(linhaParaProximoZumbi());
            zumbisGerados++;
            proximoZumbiNanos = agora + (long) (intervalo * 1_000_000_000L);
        }

        double velocidade = Math.max(12, 23 - (ondaAtual - 1) * 0.8);
        for (ZumbiNaFase zumbi : new ArrayList<>(zumbis)) {
            zumbi.x -= velocidade * PASSO_ATUALIZACAO_SEGUNDOS;
            zumbi.visual.setLayoutX(zumbi.x);
            if (zumbi.x <= 235) {
                fimDeJogo = true;
                feedback.setText("OS ZUMBIS CHEGARAM AO CELEIRO!");
                atualizarTextoPassagem();
                menuPausa.setVisible(true);
                return;
            }
        }
    }

    private int linhaParaProximoZumbi() {
        List<Integer> linhasComDisparajao = new ArrayList<>();
        for (int linha = 0; linha < PlantaController.LINHAS; linha++) {
            for (int coluna = 0; coluna < PlantaController.COLUNAS; coluna++) {
                if (plantas.getPlanta(linha, coluna) instanceof Disparajao) {
                    linhasComDisparajao.add(linha);
                    break;
                }
            }
        }
        if (linhasComDisparajao.isEmpty()) return 0;
        return linhasComDisparajao.get(zumbisGerados % linhasComDisparajao.size());
    }

    private void criarZumbi(int linha) {
        ZumbiVisual visual = new ZumbiVisual();
        double escala = 0.75 + linha * 0.08;
        double baseY = centroDaLinha(linha) + 8;
        double inicioX = largura - 80 * (1 + escala);
        visual.setScaleX(escala);
        visual.setScaleY(escala);
        visual.setLayoutX(inicioX);
        visual.setLayoutY(baseY - 160 * escala);
        raiz.getChildren().add(visual);
        zumbis.add(new ZumbiNaFase(linha, inicioX, escala, visual));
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
                proximoDisparo.put(chave, agora + 1_250_000_000L);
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
                if (atingido.vida <= 0) {
                    raiz.getChildren().remove(atingido.visual);
                    zumbis.remove(atingido);
                    zumbisDerrotados++;
                }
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
        restaurarCheckpoint();
        feedback.setText("");
        menuPausa.setVisible(false);
        iniciarOnda();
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

    private void restaurarPlantas(String mapaSalvo) {
        if (mapaSalvo == null) return;
        int quantidade = Math.min(mapaSalvo.length(), PlantaController.LINHAS * PlantaController.COLUNAS);
        for (int indice = 0; indice < quantidade; indice++) {
            char codigo = mapaSalvo.charAt(indice);
            if (codigo != '1' && codigo != 'A' && codigo != 'D') continue;
            int linha = indice / PlantaController.COLUNAS;
            int coluna = indice % PlantaController.COLUNAS;
            Planta planta = codigo == 'D' ? disparajao : açaizeiro;
            plantas.restaurarPlanta(linha, coluna, planta);
            adicionarVisualDaPlanta(celulas.get(indice), planta, false);
        }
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
        double ajusteY = planta instanceof Disparajao ? 85 : 112;
        imagem.setLayoutX(centroX - larguraVisual / 2 - ajusteX);
        imagem.setLayoutY(centroY - ajusteY);
        raiz.getChildren().add(imagem);
        plantasVisuais.add(imagem);

        if (planta instanceof AcaiZeiro) {
            GeradorDeAcai gerador = new GeradorDeAcai(açaizeiro);
            gerador.iniciar(raiz, centroX - 12, centroY + 8, valor -> {
                plantas.adicionarRecursos(valor);
            }, gerarImediatamente);
            geradores.add(gerador);
        }
    }

    private String serializarPlantas() {
        StringBuilder mapa = new StringBuilder(PlantaController.LINHAS * PlantaController.COLUNAS);
        for (int linha = 0; linha < PlantaController.LINHAS; linha++) {
            for (int coluna = 0; coluna < PlantaController.COLUNAS; coluna++) {
                Planta planta = plantas.getPlanta(linha, coluna);
                mapa.append(planta instanceof Disparajao ? 'D' : planta == null ? '0' : 'A');
            }
        }
        return mapa.toString();
    }

    private void salvarProgressoDaOndaConcluida() {
        checkpointOnda = ondaAtual + 1;
        checkpointRecursos = plantas.getRecursos();
        checkpointPlantas = serializarPlantas();
        if (saves != null) {
            saves.salvarProgresso(slotSave, checkpointOnda, checkpointRecursos, checkpointPlantas);
        }
    }

    private void restaurarCheckpoint() {
        plantas.restaurarEstado(checkpointRecursos);
        geradores.forEach(GeradorDeAcai::parar);
        geradores.clear();
        raiz.getChildren().removeAll(plantasVisuais);
        plantasVisuais.clear();
        raiz.getChildren().removeIf(node -> node instanceof AcaiColetavel);
        restaurarPlantas(checkpointPlantas);
        ondaAtual = checkpointOnda;
    }

    private static final class ZumbiNaFase {
        private final int linha;
        private final double escala;
        private final ZumbiVisual visual;
        private double x;
        private int vida = 100;

        private ZumbiNaFase(int linha, double x, double escala, ZumbiVisual visual) {
            this.linha = linha;
            this.x = x;
            this.escala = escala;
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
