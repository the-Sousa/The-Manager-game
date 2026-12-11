package controller;

import app.*;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import service.*;
import org.example.App;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class PartidaController implements ContextAware {
    private AppContext context;

    @FXML private Label placar, minuto, narracao;
    @FXML private Button voltar;
    @FXML private StackPane campo;

    private final int[] gols = {0, 0};
    private final int[] penaltis = {0, 0};

    @Override
    public void setContext(AppContext c) {
        context = c;
        iniciar();
    }

    private void iniciar() {
        Confronto confronto = context.getConfrontoAtual();
        Time a = confronto.getTimeA();
        Time b = confronto.getTimeB();

        gols[0] = 0;
        gols[1] = 0;
        penaltis[0] = 0;
        penaltis[1] = 0;
        placar.setText(a.getSigla() + "   0  x  0   " + b.getSigla());
        minuto.setText("00'");
        narracao.setText("A partida está prestes a começar...");
        voltar.setDisable(true);

        Task<ResultadoPartida> task = new Task<>() {
            @Override
            protected ResultadoPartida call() {
                Partida partida = new Partida();
                return partida.iniciarPartida(a, b,
                        mensagem -> exibirMensagem(mensagem, a, b),
                        m -> atualizarMinuto(m));
            }
        };

        task.setOnSucceeded(e -> {
            ResultadoPartida resultado = task.getValue();
            if (resultado.getGolsTimeA() == resultado.getGolsTimeB()) {
                Task<Void> penaltis = new Task<>() {
                    @Override protected Void call() {
                        new Partida().disputarPenaltis(a, b, resultado,
                                mensagem -> exibirMensagem(mensagem, a, b));
                        return null;
                    }
                };
                penaltis.setOnSucceeded(ev -> concluir(confronto, resultado));
                penaltis.setOnFailed(ev -> erro(penaltis.getException()));
                Thread thread = new Thread(penaltis, "disputa-penaltis");
                thread.setDaemon(true);
                thread.start();
            } else {
                concluir(confronto, resultado);
            }
        });

        task.setOnFailed(e -> erro(task.getException()));
        Thread thread = new Thread(task, "partida-visual");
        thread.setDaemon(true);
        thread.start();
    }

    private void exibirMensagem(String mensagem, Time a, Time b) {
        CountDownLatch exibida = new CountDownLatch(1);
        String texto = limparMensagem(mensagem);
        if (texto.isBlank()) return;

        Platform.runLater(() -> {
            narracao.setText(texto);
            if (mensagem.contains("Gol do " + a.getNome())) gols[0]++;
            if (mensagem.contains("Gol do " + b.getNome())) gols[1]++;
            if (mensagem.contains("converte para " + a.getNome())) penaltis[0]++;
            if (mensagem.contains("converte para " + b.getNome())) penaltis[1]++;
            atualizarPlacar(a, b);
            exibida.countDown();
        });

        try {
            if (!exibida.await(3, TimeUnit.SECONDS)) return;
            TimeUnit.SECONDS.sleep(2);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void atualizarPlacar(Time a, Time b) {
        String texto = a.getSigla() + "   " + gols[0] + "  x  " + gols[1] + "   " + b.getSigla();
        if (penaltis[0] + penaltis[1] > 0) {
            texto += "     PÊNALTIS  " + penaltis[0] + " x " + penaltis[1];
        }
        placar.setText(texto);
    }

    private String limparMensagem(String mensagem) {
        return mensagem == null ? "" : mensagem.replace("==================================", "")
                .replace("\n", " ").trim();
    }

    private void atualizarMinuto(int valor) {
        CountDownLatch atualizado = new CountDownLatch(1);
        Platform.runLater(() -> {
            minuto.setText(String.format("%02d'", valor));
            atualizado.countDown();
        });
        try {
            atualizado.await(2, TimeUnit.SECONDS);
            TimeUnit.MILLISECONDS.sleep(75);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void concluir(Confronto confronto, ResultadoPartida resultado) {
        context.finalizarConfronto(confronto, resultado);
        // O resultado fica apenas no placar; a narração só anuncia o vencedor.
        String placarFinal = resultado.getTimeA().getSigla() + "   " + resultado.getGolsTimeA()
                + "  x  " + resultado.getGolsTimeB() + "   " + resultado.getTimeB().getSigla();
        if (resultado.getPenaltisTimeA() + resultado.getPenaltisTimeB() > 0) {
            placarFinal += "   (" + resultado.getPenaltisTimeA() + " x " + resultado.getPenaltisTimeB() + " pênaltis)";
        }
        placar.setText(placarFinal);
        minuto.setText("FIM");
        narracao.setText("Fim de jogo! " + resultado.getVencedor().getNome() + " é o vencedor!");
        voltar.setDisable(false);
    }

    private void erro(Throwable erro) {
        context.getConfrontoAtual().setStatus(StatusConfronto.PENDENTE);
        narracao.setText("Não foi possível concluir a partida: "
                + (erro == null ? "erro desconhecido" : erro.getMessage()));
        voltar.setDisable(false);
    }

    @FXML
    private void voltar() {
        if (context.faseConcluida()) context.avancarFase();
        App.getNavegacao().irPara("chaveamento.fxml", "Chaveamento");
    }
}
