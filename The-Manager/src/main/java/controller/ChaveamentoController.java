
package controller;

import app.*;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import service.*;
import org.example.App;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ChaveamentoController implements ContextAware {

    // =====================================================
    // DIMENSÕES E POSIÇÕES
    // =====================================================

    private static final double CARD_W = 250;
    private static final double CARD_H = 154;

    private static final double DURACAO_SIMULACAO_MS = 10000;
    private static final int MINUTOS_PARTIDA = 96;

    // Quartas de final

    private static final double QF_LEFT_X = 28;
    private static final double QF_RIGHT_X = 1320;

    private static final double QF_TOP_Y = 75;
    private static final double QF_BOTTOM_Y = 430;

    // Semifinais

    private static final double SEMI_LEFT_X = 420;
    private static final double SEMI_RIGHT_X = 930;
    private static final double SEMI_Y = 250;

    // Final

    private static final double FINAL_X = 675;
    private static final double FINAL_Y = 535;

    // Dimensões da área do chaveamento

    private static final double PANE_WIDTH = 1600;
    private static final double PANE_HEIGHT = 740;

    // =====================================================
    // ATRIBUTOS
    // =====================================================

    private AppContext context;

    private final List<Button> botoesAcao = new ArrayList<>();

    private boolean simulando;

    @FXML
    private Label titulo, subtitulo;

    @FXML
    private Pane bracketPane;

    @FXML
    private Button gerenciar;

    // =====================================================
    // CONTEXTO
    // =====================================================

    @Override
    public void setContext(AppContext c) {

        context = c;

        atualizar();
    }

    // =====================================================
    // ATUALIZAR CHAVEAMENTO
    // =====================================================

    private void atualizar() {

        if (context == null || bracketPane == null) {
            return;
        }

        bracketPane.getChildren().clear();

        botoesAcao.clear();

        bracketPane.setPrefSize(PANE_WIDTH, PANE_HEIGHT);
        bracketPane.setMinSize(PANE_WIDTH, PANE_HEIGHT);

        // Campeonato finalizado

        if (context.isCampeonatoFinalizado()) {

            mostrarResultados();

            return;
        }

        titulo.setText(
                "CHAVEAMENTO — " + context.getFase().getDescricao()
        );

        subtitulo.setText(
                "Acompanhe todos os confrontos do campeonato e seus resultados."
        );

        gerenciar.setDisable(false);

        // Histórico de todas as fases

        List<Confronto> historico =
                context.getHistoricoConfrontos();

        // Confrontos da fase atual

        List<Confronto> confrontosAtuais =
                context.getConfrontos();

        List<Line> linhas = new ArrayList<>();

        List<Node> nos = new ArrayList<>();

        FaseCampeonato faseInicial =
                context.getFaseInicial();

        // =================================================
        // CAMPEONATO INICIADO NAS QUARTAS
        // =================================================

        if (faseInicial == FaseCampeonato.QUARTAS) {

            if (historico.size() < 4) {

                mostrarErroChaveamento(
                        "Não foram encontrados os quatro confrontos iniciais das quartas."
                );

                return;
            }

            // QUARTAS DE FINAL

            nos.add(matchCard(
                    historico.get(0),
                    "QUARTAS • CONFRONTO 1",
                    QF_LEFT_X,
                    QF_TOP_Y
            ));

            nos.add(matchCard(
                    historico.get(1),
                    "QUARTAS • CONFRONTO 2",
                    QF_LEFT_X,
                    QF_BOTTOM_Y
            ));

            nos.add(matchCard(
                    historico.get(2),
                    "QUARTAS • CONFRONTO 3",
                    QF_RIGHT_X,
                    QF_TOP_Y
            ));

            nos.add(matchCard(
                    historico.get(3),
                    "QUARTAS • CONFRONTO 4",
                    QF_RIGHT_X,
                    QF_BOTTOM_Y
            ));

            // CONEXÕES DAS QUARTAS

            addPairConnector(
                    linhas,
                    QF_LEFT_X + CARD_W,
                    QF_TOP_Y + CARD_H / 2,
                    QF_BOTTOM_Y + CARD_H / 2,
                    SEMI_LEFT_X,
                    SEMI_Y + CARD_H / 2,
                    false
            );

            addPairConnector(
                    linhas,
                    QF_RIGHT_X,
                    QF_TOP_Y + CARD_H / 2,
                    QF_BOTTOM_Y + CARD_H / 2,
                    SEMI_RIGHT_X + CARD_W,
                    SEMI_Y + CARD_H / 2,
                    true
            );

            // SEMIFINAIS

            if (historico.size() >= 6) {

                nos.add(matchCard(
                        historico.get(4),
                        "SEMIFINAL 1",
                        SEMI_LEFT_X,
                        SEMI_Y
                ));

                nos.add(matchCard(
                        historico.get(5),
                        "SEMIFINAL 2",
                        SEMI_RIGHT_X,
                        SEMI_Y
                ));

            } else {

                nos.add(placeholder(
                        "SEMIFINAL 1",
                        "Vencedor quartas 1",
                        "Vencedor quartas 2",
                        SEMI_LEFT_X,
                        SEMI_Y
                ));

                nos.add(placeholder(
                        "SEMIFINAL 2",
                        "Vencedor quartas 3",
                        "Vencedor quartas 4",
                        SEMI_RIGHT_X,
                        SEMI_Y
                ));
            }

            // CONEXÕES DAS SEMIFINAIS

            addConnector(
                    linhas,
                    SEMI_LEFT_X + CARD_W,
                    SEMI_Y + CARD_H / 2,
                    FINAL_X,
                    FINAL_Y + CARD_H / 2
            );

            addConnector(
                    linhas,
                    SEMI_RIGHT_X,
                    SEMI_Y + CARD_H / 2,
                    FINAL_X + CARD_W,
                    FINAL_Y + CARD_H / 2
            );

            // GRANDE FINAL

            if (historico.size() >= 7) {

                nos.add(matchCard(
                        historico.get(6),
                        "GRANDE FINAL",
                        FINAL_X,
                        FINAL_Y
                ));

            } else {

                nos.add(placeholder(
                        "GRANDE FINAL",
                        "Vencedor semifinal 1",
                        "Vencedor semifinal 2",
                        FINAL_X,
                        FINAL_Y
                ));
            }
        }

        // =================================================
        // CAMPEONATO INICIADO DIRETAMENTE NAS SEMIFINAIS
        // =================================================

        else if (faseInicial == FaseCampeonato.SEMIFINAL) {

            /*
             * Na semifinal direta, o histórico começa
             * com exatamente dois confrontos.
             *
             * Não usamos índices de quartas.
             * A final só será adicionada ao histórico
             * quando as duas semifinais terminarem.
             */

            Confronto semifinal1;
            Confronto semifinal2;

            if (historico.size() >= 2) {

                semifinal1 = historico.get(0);
                semifinal2 = historico.get(1);

            } else if (confrontosAtuais.size() >= 2) {

                semifinal1 = confrontosAtuais.get(0);
                semifinal2 = confrontosAtuais.get(1);

            } else {

                mostrarErroChaveamento(
                        "Não foram encontrados os dois confrontos da semifinal."
                );

                return;
            }

            double esquerdaX = 170;
            double direitaX = 1180;

            double ySemifinais = 190;

            double finalX = 675;
            double finalY = 510;

            // SEMIFINAL 1

            nos.add(matchCard(
                    semifinal1,
                    "SEMIFINAL 1",
                    esquerdaX,
                    ySemifinais
            ));

            // SEMIFINAL 2

            nos.add(matchCard(
                    semifinal2,
                    "SEMIFINAL 2",
                    direitaX,
                    ySemifinais
            ));

            // CONEXÃO DA SEMIFINAL 1

            addElbowConnector(
                    linhas,
                    esquerdaX + CARD_W,
                    ySemifinais + CARD_H / 2,
                    finalX,
                    finalY + CARD_H / 2,
                    520
            );

            // CONEXÃO DA SEMIFINAL 2

            addElbowConnector(
                    linhas,
                    direitaX,
                    ySemifinais + CARD_H / 2,
                    finalX + CARD_W,
                    finalY + CARD_H / 2,
                    1080
            );

            // GRANDE FINAL

            if (historico.size() >= 3) {

                nos.add(matchCard(
                        historico.get(2),
                        "GRANDE FINAL",
                        finalX,
                        finalY
                ));

            } else {

                nos.add(placeholder(
                        "GRANDE FINAL",
                        "Vencedor semifinal 1",
                        "Vencedor semifinal 2",
                        finalX,
                        finalY
                ));
            }
        }

        // =================================================
        // CAMPEONATO INICIADO DIRETAMENTE NA FINAL
        // =================================================

        else if (faseInicial == FaseCampeonato.FINAL) {

            if (historico.isEmpty()) {

                mostrarErroChaveamento(
                        "Não foi encontrado o confronto da final."
                );

                return;
            }

            nos.add(matchCard(
                    historico.get(0),
                    "GRANDE FINAL",
                    FINAL_X,
                    250
            ));
        }

        // =================================================
        // ADICIONAR ELEMENTOS À TELA
        // =================================================

        // As linhas precisam ficar atrás dos cards.

        bracketPane.getChildren().addAll(linhas);

        bracketPane.getChildren().addAll(nos);
    }

    // =====================================================
    // MENSAGEM DE ERRO DO CHAVEAMENTO
    // =====================================================

    private void mostrarErroChaveamento(String mensagem) {

        Label erro = new Label(mensagem);

        erro.setWrapText(true);

        erro.setMaxWidth(500);

        erro.setStyle(
                "-fx-font-size: 16px;"
                        + "-fx-text-fill: #a33b3b;"
                        + "-fx-font-weight: bold;"
        );

        erro.setLayoutX(100);
        erro.setLayoutY(100);

        bracketPane.getChildren().add(erro);
    }

    // =====================================================
    // LINHAS RETAS DO CHAVEAMENTO
    // =====================================================

    private void addConnector(
            List<Line> linhas,
            double x1,
            double y1,
            double x2,
            double y2
    ) {

        Line line = new Line(x1, y1, x2, y2);

        line.setStroke(Color.web("#9aafa1"));

        line.setStrokeWidth(2.2);

        linhas.add(line);
    }

    // =====================================================
    // LINHAS EM ÂNGULO DE 90 GRAUS
    // =====================================================

    private void addElbowConnector(
            List<Line> linhas,
            double xInicio,
            double yInicio,
            double xDestino,
            double yDestino,
            double xMeio
    ) {

        // Primeiro trecho horizontal

        addConnector(
                linhas,
                xInicio,
                yInicio,
                xMeio,
                yInicio
        );

        // Segundo trecho vertical

        addConnector(
                linhas,
                xMeio,
                yInicio,
                xMeio,
                yDestino
        );

        // Terceiro trecho horizontal

        addConnector(
                linhas,
                xMeio,
                yDestino,
                xDestino,
                yDestino
        );
    }

    // =====================================================
    // CONEXÕES ENTRE QUARTAS E SEMIFINAIS
    // =====================================================

    private void addPairConnector(
            List<Line> linhas,
            double xInicio,
            double ySuperior,
            double yInferior,
            double xDestino,
            double yDestino,
            boolean inverter
    ) {

        double distancia = Math.abs(xDestino - xInicio);

        double xMeio = inverter
                ? xInicio - distancia * 0.5
                : xInicio + distancia * 0.5;

        addConnector(
                linhas,
                xInicio,
                ySuperior,
                xMeio,
                ySuperior
        );

        addConnector(
                linhas,
                xInicio,
                yInferior,
                xMeio,
                yInferior
        );

        addConnector(
                linhas,
                xMeio,
                ySuperior,
                xMeio,
                yInferior
        );

        addConnector(
                linhas,
                xMeio,
                yDestino,
                xDestino,
                yDestino
        );
    }

    // =====================================================
    // CARD DOS CONFRONTOS
    // =====================================================

    private VBox matchCard(
            Confronto confronto,
            String identificacao,
            double x,
            double y
    ) {

        VBox card = new VBox(7);

        card.getStyleClass().add("bracket-card");

        card.setPrefSize(CARD_W, CARD_H);
        card.setMinSize(CARD_W, CARD_H);
        card.setMaxSize(CARD_W, CARD_H);

        card.setLayoutX(x);
        card.setLayoutY(y);

        // Identificação da fase

        Label heading = new Label(identificacao);

        heading.getStyleClass().add("bracket-phase");

        // Times participantes

        VBox teams = new VBox(
                4,
                teamLine(confronto.getTimeA()),
                teamLine(confronto.getTimeB())
        );

        // Situação da partida

        Label status = new Label(statusTexto(confronto));

        status.setStyle(
                "-fx-text-fill: #6b7d71;"
                        + "-fx-font-size: 10px;"
        );

        HBox actions = new HBox(6);

        actions.setAlignment(Pos.CENTER_LEFT);

        // ==============================================
        // PARTIDA PENDENTE
        // ==============================================

        if (confronto.getStatus() == StatusConfronto.PENDENTE) {

            // Partida do próprio usuário

            if (context.ehPrimeiroConfrontoDoUsuario(confronto)) {

                Button assistir = new Button("ASSISTIR");

                assistir.getStyleClass().addAll(
                        "bracket-action",
                        "secondary"
                );

                assistir.setDisable(true);

                Label obrigatoria = new Label(
                        "Jogue pelo Gerenciar time"
                );

                obrigatoria.setStyle(
                        "-fx-font-size: 9px;"
                                + "-fx-text-fill: #8a6a2c;"
                );

                actions.getChildren().addAll(
                        assistir,
                        obrigatoria
                );
            }

            // Existe uma partida do usuário aguardando

            else if (context.primeiroConfrontoDoUsuarioPendente()) {

                Label aguarde = new Label(
                        "Aguardando sua partida"
                );

                aguarde.setStyle(
                        "-fx-font-size: 10px;"
                                + "-fx-text-fill: #8a6a2c;"
                );

                actions.getChildren().add(aguarde);
            }

            // Partidas dos outros times

            else {

                Button simular = new Button("SIMULAR");

                simular.getStyleClass().add("bracket-action");

                Button assistir = new Button("ASSISTIR");

                assistir.getStyleClass().addAll(
                        "bracket-action",
                        "secondary"
                );

                simular.setOnAction(
                        e -> simular(confronto, status)
                );

                assistir.setOnAction(
                        e -> abrirPartida(confronto)
                );

                botoesAcao.add(simular);
                botoesAcao.add(assistir);

                actions.getChildren().addAll(
                        simular,
                        assistir
                );
            }
        }

        // ==============================================
        // PARTIDA FINALIZADA
        // ==============================================

        else if (confronto.getStatus() == StatusConfronto.FINALIZADO) {

            ResultadoPartida resultado = confronto.getResultado();

            if (resultado != null) {

                String placar = "FINALIZADO • "
                        + resultado.getGolsTimeA()
                        + " x "
                        + resultado.getGolsTimeB();

                if (resultado.getPenaltisTimeA()
                        + resultado.getPenaltisTimeB() > 0) {

                    placar += " (PÊN. "
                            + resultado.getPenaltisTimeA()
                            + " x "
                            + resultado.getPenaltisTimeB()
                            + ")";
                }

                status.setText(placar);
            }
        }

        // ==============================================
        // PARTIDA EM ANDAMENTO
        // ==============================================

        else {

            status.setText("PARTIDA EM ANDAMENTO");
        }

        card.getChildren().addAll(
                heading,
                teams,
                status,
                actions
        );

        return card;
    }

    // =====================================================
    // INFORMAÇÕES DOS TIMES
    // =====================================================

    private VBox teamLine(Time time) {

        VBox box = new VBox(1);

        Label nome = new Label(
                time.getNome() + " (" + time.getSigla() + ")"
        );

        nome.getStyleClass().add("team-name");

        Label medias = new Label(
                "ATA " + time.getMediaATA()
                        + "   MEI " + time.getMediaMEI()
                        + "   DEF " + time.getMediaDEF()
        );

        medias.getStyleClass().add("team-stats");

        box.getChildren().addAll(
                nome,
                medias
        );

        return box;
    }

    // =====================================================
    // ESPAÇOS DAS PRÓXIMAS FASES
    // =====================================================

    private VBox placeholder(
            String fase,
            String timeA,
            String timeB,
            double x,
            double y
    ) {

        VBox box = new VBox(10);

        box.getStyleClass().add("bracket-placeholder");

        box.setPrefSize(CARD_W, 112);
        box.setMinSize(CARD_W, 112);
        box.setMaxSize(CARD_W, 112);

        box.setLayoutX(x);
        box.setLayoutY(y);

        Label tituloFase = new Label(fase);

        tituloFase.getStyleClass().add("bracket-phase");

        Label a = new Label(timeA);

        Label b = new Label(timeB);

        a.setStyle("-fx-font-weight: 700;");

        b.setStyle("-fx-font-weight: 700;");

        box.getChildren().addAll(
                tituloFase,
                a,
                b
        );

        return box;
    }

    // =====================================================
    // TEXTO DO STATUS
    // =====================================================

    private String statusTexto(Confronto confronto) {

        return switch (confronto.getStatus()) {

            case PENDENTE -> "AGUARDANDO PARTIDA";

            case EM_ANDAMENTO -> "PARTIDA EM ANDAMENTO";

            case FINALIZADO -> "FINALIZADO";
        };
    }

    // =====================================================
    // ABRIR PARTIDA
    // =====================================================

    private void abrirPartida(Confronto confronto) {

        confronto.setStatus(StatusConfronto.EM_ANDAMENTO);

        context.setConfrontoAtual(confronto);

        App.getNavegacao().irPara(
                "partida.fxml",
                "Partida"
        );
    }

    // =====================================================
    // SIMULAR PARTIDA
    // =====================================================

    private void simular(
            Confronto confronto,
            Label status
    ) {

        if (simulando || !context.podeSimular(confronto)) {
            return;
        }

        simulando = true;

        confronto.setStatus(StatusConfronto.EM_ANDAMENTO);

        botoesAcao.forEach(
                botao -> botao.setDisable(true)
        );

        gerenciar.setDisable(true);

        status.setText("SIMULANDO CONFRONTO... 00'");

        subtitulo.setText("Simulando confronto...");

        Task<ResultadoPartida> task = new Task<>() {

            @Override
            protected ResultadoPartida call() {

                Partida partida = new Partida();

                ResultadoPartida resultado = partida.iniciarPartida(
                        confronto.getTimeA(),
                        confronto.getTimeB(),
                        mensagem -> {},
                        minuto -> {}
                );

                // Empate: disputa de pênaltis

                if (resultado.getGolsTimeA()
                        == resultado.getGolsTimeB()) {

                    partida.disputarPenaltis(
                            confronto.getTimeA(),
                            confronto.getTimeB(),
                            resultado,
                            mensagem -> {}
                    );
                }

                return resultado;
            }
        };

        task.setOnSucceeded(e -> {

            ResultadoPartida resultado = task.getValue();

            int[] minutoAtual = {0};

            Timeline relogio = new Timeline(
                    new KeyFrame(
                            Duration.millis(
                                    DURACAO_SIMULACAO_MS / MINUTOS_PARTIDA
                            ),
                            evento -> {

                                minutoAtual[0]++;

                                status.setText(
                                        String.format(
                                                "SIMULANDO CONFRONTO... %02d'",
                                                minutoAtual[0]
                                        )
                                );
                            }
                    )
            );

            relogio.setCycleCount(MINUTOS_PARTIDA);

            relogio.setOnFinished(
                    evento -> finalizarSimulacao(
                            confronto,
                            resultado
                    )
            );

            relogio.play();
        });

        task.setOnFailed(e -> {

            simulando = false;

            confronto.setStatus(StatusConfronto.PENDENTE);

            Throwable erro = task.getException();

            new Alert(
                    Alert.AlertType.ERROR,
                    "Falha ao simular: "
                            + (erro == null
                            ? "Erro desconhecido"
                            : erro.getMessage())
            ).showAndWait();

            atualizar();
        });

        Thread thread = new Thread(
                task,
                "simulacao-partida"
        );

        thread.setDaemon(true);

        thread.start();
    }

    // =====================================================
    // FINALIZAR SIMULAÇÃO
    // =====================================================

    private void finalizarSimulacao(
            Confronto confronto,
            ResultadoPartida resultado
    ) {

        simulando = false;

        context.finalizarConfronto(
                confronto,
                resultado
        );

        // Avança quando todos os confrontos da fase terminarem.

        if (context.faseConcluida()) {

            context.avancarFase();
        }

        // Atualiza o chaveamento mantendo o histórico.

        atualizar();

        if (!context.isCampeonatoFinalizado()) {

            String placar = resultado.getTimeA().getSigla()
                    + " "
                    + resultado.getGolsTimeA()
                    + " x "
                    + resultado.getGolsTimeB()
                    + " "
                    + resultado.getTimeB().getSigla();

            if (resultado.getPenaltisTimeA()
                    + resultado.getPenaltisTimeB() > 0) {

                placar += " (pênaltis "
                        + resultado.getPenaltisTimeA()
                        + " x "
                        + resultado.getPenaltisTimeB()
                        + ")";
            }

            subtitulo.setText(
                    "Resultado da simulação: "
                            + placar
                            + " • Vencedor: "
                            + resultado.getVencedor().getNome()
            );
        }
    }

    // =====================================================
    // TELA DE CAMPEÃO
    // =====================================================

    private void mostrarResultados() {

        titulo.setText("CAMPEONATO FINALIZADO");

        subtitulo.setText(
                "CAMPEÃO: " + context.getCampeao().getNome()
        );

        gerenciar.setDisable(true);

        // Container das premiações

        VBox resumo = new VBox(20);

        resumo.setAlignment(Pos.CENTER);

        resumo.setPadding(new Insets(30));

        resumo.setPrefWidth(600);

        resumo.setMaxWidth(600);

        // ==============================================
        // TROFÉU
        // ==============================================

        ImageView trofeu = carregarImagem(
                "/images/trofeu.png",
                180,
                210
        );

        // ==============================================
        // CAMPEÃO
        // ==============================================

        Label campeao = new Label(
                context.getCampeao().getNome()
        );

        campeao.setStyle(
                "-fx-font-size: 32px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #1f7046;"
        );

        Label descricao = new Label(
                "CAMPEÃO DO TORNEIO"
        );

        descricao.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #829187;"
        );

        // ==============================================
        // ARTILHEIRO
        // ==============================================

        Jogador artilheiro =
                context.getCampeonato().getArtilheiro();

        int gols =
                context.getCampeonato().getGolsArtilheiro();

        ImageView chuteira = carregarImagem(
                "/images/artilheiro.png",
                55,
                55
        );

        String nomeArtilheiro = artilheiro == null
                ? "Não definido"
                : artilheiro.getNome()
                + " (" + encontrarTimeDoJogador(artilheiro) + ")";

        Label nomeArt = new Label(nomeArtilheiro);

        nomeArt.setStyle(
                "-fx-font-size: 17px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #243c30;"
        );

        Label golsArt = new Label(
                "ARTILHEIRO • " + gols + " GOLS"
        );

        golsArt.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-text-fill: #829187;"
        );

        VBox infoArtilheiro = new VBox(5);

        infoArtilheiro.setAlignment(Pos.CENTER_LEFT);

        infoArtilheiro.getChildren().addAll(
                nomeArt,
                golsArt
        );

        HBox linhaArtilheiro = new HBox(15);

        linhaArtilheiro.setAlignment(Pos.CENTER);

        linhaArtilheiro.getChildren().addAll(
                chuteira,
                infoArtilheiro
        );

        // ==============================================
        // MELHOR GOLEIRO
        // ==============================================

        Jogador goleiro =
                context.getCampeonato().getMelhorGoleiro();

        int defesas =
                context.getCampeonato().getDefesasMelhorGoleiro();

        ImageView luvas = carregarImagem(
                "/images/goleiro.png",
                55,
                55
        );

        String nomeGoleiro = goleiro == null
                ? "Não definido"
                : goleiro.getNome()
                + " (" + encontrarTimeDoJogador(goleiro) + ")";

        Label nomeGol = new Label(nomeGoleiro);

        nomeGol.setStyle(
                "-fx-font-size: 17px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #243c30;"
        );

        Label defesasGol = new Label(
                "MELHOR GOLEIRO • " + defesas + " DEFESAS"
        );

        defesasGol.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-text-fill: #829187;"
        );

        VBox infoGoleiro = new VBox(5);

        infoGoleiro.setAlignment(Pos.CENTER_LEFT);

        infoGoleiro.getChildren().addAll(
                nomeGol,
                defesasGol
        );

        HBox linhaGoleiro = new HBox(15);

        linhaGoleiro.setAlignment(Pos.CENTER);

        linhaGoleiro.getChildren().addAll(
                luvas,
                infoGoleiro
        );

        // ==============================================
        // MONTAGEM DA TELA DE PREMIAÇÃO
        // ==============================================

        resumo.getChildren().addAll(
                trofeu,
                campeao,
                descricao,
                linhaArtilheiro,
                linhaGoleiro
        );

        // O StackPane centraliza somente a premiação.
        // O bracketPane continua sendo Pane para o chaveamento.

        StackPane centralizador = new StackPane();

        centralizador.setAlignment(Pos.CENTER);

        centralizador.setPrefSize(
                PANE_WIDTH,
                PANE_HEIGHT
        );

        centralizador.setMinSize(
                PANE_WIDTH,
                PANE_HEIGHT
        );

        centralizador.getChildren().add(resumo);

        bracketPane.getChildren().setAll(centralizador);

        bracketPane.setPrefSize(
                PANE_WIDTH,
                PANE_HEIGHT
        );

        bracketPane.setMinSize(
                PANE_WIDTH,
                PANE_HEIGHT
        );
    }

    // =====================================================
    // CARREGAR IMAGENS
    // =====================================================

    private ImageView carregarImagem(
            String caminho,
            double largura,
            double altura
    ) {

        InputStream recurso =
                getClass().getResourceAsStream(caminho);

        if (recurso == null) {

            throw new IllegalStateException(
                    "Imagem não encontrada: " + caminho
            );
        }

        Image imagem = new Image(recurso);

        ImageView imageView = new ImageView(imagem);

        imageView.setFitWidth(largura);

        imageView.setFitHeight(altura);

        imageView.setPreserveRatio(true);

        return imageView;
    }

    // =====================================================
    // ENCONTRAR TIME DO JOGADOR
    // =====================================================

    private String encontrarTimeDoJogador(Jogador jogador) {

        if (jogador == null) {

            return "Time não identificado";
        }

        for (Confronto confronto : context.getHistoricoConfrontos()) {

            Time[] times = {
                    confronto.getTimeA(),
                    confronto.getTimeB()
            };

            for (Time time : times) {

                for (Jogador j : time.getJogadores()) {

                    if (j == jogador) {

                        return time.getNome();
                    }
                }
            }
        }

        return "Time não identificado";
    }

    // =====================================================
    // NAVEGAÇÃO: GERENCIAR TIME
    // =====================================================

    @FXML
    private void gerenciarTime() {

        App.getNavegacao().irPara(
                "gerenciar-time.fxml",
                "Gerenciar time"
        );
    }

    // =====================================================
    // NAVEGAÇÃO: SAIR
    // =====================================================

    @FXML
    private void sair() {

        javafx.application.Platform.exit();
    }
}
