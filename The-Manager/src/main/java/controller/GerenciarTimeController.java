package controller;

import app.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import service.*;
import org.example.App;

import java.util.ArrayList;
import java.util.List;

public class GerenciarTimeController implements ContextAware {
    private AppContext context;

    @FXML private Label nome, treinos, ata, mei, def;
    @FXML private HBox formacao;
    @FXML private StackPane campoContainer;
    @FXML private Button disputar, btnTreinar;
    private boolean modoTreino;

    @Override
    public void setContext(AppContext c) {
        context = c;
        atualizar();
    }

    private void atualizar() {
        Time time = context.getMeuTime();
        nome.setText(time.getNome() + "  ·  " + time.getSigla());
        ata.setText(String.valueOf(time.getMediaATA()));
        mei.setText(String.valueOf(time.getMediaMEI()));
        def.setText(String.valueOf(time.getMediaDEF()));
        if (modoTreino) {
            treinos.setText("Clique no botão sobre a região que deseja treinar.");
            if (btnTreinar != null) btnTreinar.setText("CANCELAR TREINO");
        } else {
            treinos.setText("Treinamentos disponíveis nesta fase: " + context.getTreinamentosRestantes());
            if (btnTreinar != null) btnTreinar.setText("TREINAR ELENCO");
        }
        formacao.getChildren().clear();

        formacao.getChildren().add(coluna("GOL", jogadores("GOL", 1)));
        formacao.getChildren().add(regiao("DEF", jogadores("DEF", 4)));
        formacao.getChildren().add(regiao("MEI", jogadores("MEI", 3)));
        formacao.getChildren().add(regiao("ATA", jogadores("ATA", 3)));
        HBox.setHgrow(formacao, Priority.ALWAYS);
    }


    private String nomeRegiao(String posicao) {
        return switch (posicao) {
            case "DEF" -> "Defesa";
            case "MEI" -> "Meio-campo";
            default -> "Ataque";
        };
    }

    /** Em modo treino, destaca a região e coloca um botão de seleção acima dela. */
    private VBox regiao(String posicao, List<Jogador> jogadores) {
        VBox coluna = coluna(posicao, jogadores);
        if (!modoTreino) return coluna;

        boolean treinavel = context.posicaoTreinavel(posicao);
        Button selecionar = new Button(treinavel ? "TREINAR " + nomeRegiao(posicao).toUpperCase() : "MÉDIA MÁXIMA");
        selecionar.setDisable(!treinavel);
        selecionar.setOnAction(e -> confirmarTreino(posicao));

        VBox regiao = new VBox(14, selecionar, coluna);
        regiao.setAlignment(Pos.CENTER);
        regiao.setPadding(new Insets(14));
        regiao.setStyle("-fx-background-color: rgba(255,214,64,0.28);"
                + "-fx-background-radius: 16px; -fx-border-radius: 16px;"
                + "-fx-border-color: #ffd740; -fx-border-width: 2px;"
                + "-fx-effect: dropshadow(gaussian, rgba(255,214,64,0.85), 22, 0.35, 0, 0);");
        return regiao;
    }

    private List<Jogador> jogadores(String posicao, int quantidade) {
        List<Jogador> lista = new ArrayList<>();
        for (Jogador jogador : context.getMeuTime().getJogadores()) {
            if (jogador.getPosicao().equals(posicao)) lista.add(jogador);
        }
        return lista;
    }

    private VBox coluna(String posicao, List<Jogador> jogadores) {
        VBox coluna = new VBox(24);
        coluna.setAlignment(Pos.CENTER);
        coluna.setMinWidth(105);
        coluna.setPrefWidth(130);
        Label titulo = new Label(posicao);
        titulo.getStyleClass().add("pitch-caption");
        coluna.getChildren().add(titulo);
        for (Jogador jogador : jogadores) coluna.getChildren().add(jogadorNode(jogador));
        return coluna;
    }

    private VBox jogadorNode(Jogador jogador) {
        VBox node = new VBox(5);
        node.setAlignment(Pos.CENTER);
        StackPane circulo = new StackPane();
        Circle bola = new Circle(23, Color.WHITE);
        bola.getStyleClass().add("player-circle");
        Text media = new Text(String.valueOf(jogador.getMediaJogador()));
        media.getStyleClass().add("player-rating");
        circulo.getChildren().addAll(bola, media);
        Label nomeJogador = new Label(jogador.getNome());
        nomeJogador.getStyleClass().add("player-name");
        nomeJogador.setMaxWidth(112);
        nomeJogador.setWrapText(true);
        nomeJogador.setAlignment(Pos.CENTER);
        node.getChildren().addAll(circulo, nomeJogador);
        return node;
    }

    @FXML
    private void treinar() {
        if (modoTreino) {
            modoTreino = false;
            atualizar();
            return;
        }
        if (!context.podeTreinar()) {
            alerta("Não há treinamentos disponíveis ou a partida do seu time já foi disputada nesta fase.");
            return;
        }
        modoTreino = true;
        atualizar();
    }

    private void confirmarTreino(String posicao) {
        if (!context.posicaoTreinavel(posicao)) {
            alerta("A média " + posicao + " já atingiu 97. Nenhum treinamento foi consumido.");
            return;
        }
        ButtonType confirmar = new ButtonType("CONFIRMAR", ButtonBar.ButtonData.OK_DONE);
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Deseja realizar o treinamento de " + nomeRegiao(posicao).toLowerCase() + " (" + posicao + ")?",
                confirmar, ButtonType.CANCEL);
        confirmacao.setTitle("Confirmar treinamento");
        confirmacao.setHeaderText("Treinamento do elenco");

        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) == confirmar) {
            context.treinar(posicao);
            modoTreino = false;
            atualizar();
        }
    }

    private void alerta(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, mensagem);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    @FXML private void chaveamento() {
        App.getNavegacao().irPara("chaveamento.fxml", "Chaveamento");
    }

    @FXML private void disputar() {
        Confronto confronto = context.getConfrontos().stream()
                .filter(c -> c.envolve(context.getMeuTime()) && c.getStatus() == StatusConfronto.PENDENTE)
                .findFirst().orElse(null);
        if (confronto == null) {
            alerta("Não há partida pendente do seu time nesta fase.");
            return;
        }
        confronto.setStatus(StatusConfronto.EM_ANDAMENTO);
        context.setConfrontoAtual(confronto);
        App.getNavegacao().irPara("partida.fxml", "Partida");
    }
}
