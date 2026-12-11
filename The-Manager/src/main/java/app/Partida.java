package app;

import java.util.ArrayList;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class Partida {

    public ResultadoPartida iniciarPartida(Time timeA, Time timeB) { return iniciarPartida(timeA, timeB, System.out::println, minuto -> {}); }

    public ResultadoPartida iniciarPartida(Time timeA, Time timeB, Consumer<String> narracao, IntConsumer atualizarMinuto) {
        ResultadoPartida resultado = new ResultadoPartida(timeA, timeB);
        Random random = new Random();

        for (int i = 1; i <= 96; i++) {

            atualizarMinuto.accept(i);
            if (i == 1) {
                narracao.accept(timeA.getNome() + " x " + timeB.getNome());
                narracao.accept("Começa o jogo...");
            }

            if (i == 47) {
                narracao.accept("Fim do primeiro tempo, aguardando o intervalo...");
                narracao.accept(placar(resultado));
                continue;
            }

            if (i == 48) {
                narracao.accept("Começa o segundo tempo...");
            }

            if (i == 96) {
                narracao.accept("Fim de jogo!");
                break;
            }

            // Sorteio de evento a cada 2 minutos
            if (i % 2 == 0) {
                int evento = random.nextInt(6) + 1;

                if (evento <= 2) {
                    int sorteioTimeA = random.nextInt(timeA.getMediaMEI()) + 1;
                    int sorteioTimeB = random.nextInt(timeB.getMediaMEI()) + 1;

                    Time atacante = null;
                    Time defensor = null;

                    if (sorteioTimeA > sorteioTimeB) {
                        atacante = timeA;
                        defensor = timeB;
                    } else if (sorteioTimeB > sorteioTimeA) {
                        atacante = timeB;
                        defensor = timeA;
                    }

                    if (atacante != null) {
                        narracao.accept(atacante.getNome() + " no ataque");

                        int sorteioAtaque = random.nextInt(atacante.getMediaATA()) + 1;
                        int sorteioDefesa = random.nextInt(defensor.getMediaDEF()) + 1;

                        if (sorteioAtaque > sorteioDefesa) {
                            Jogador goleador = sortearAtacante(atacante, random);
                            resultado.registrarGol(atacante, goleador);

                            narracao.accept("Gol do " + atacante.getNome() + "! Autor: "
                                    + goleador.getNome());
                        } else {
                            Jogador goleiro = buscarGoleiro(defensor);
                            resultado.registrarDefesa(goleiro);
                            narracao.accept("Espalma " + goleiro.getNome() + "!");
                        }
                    }
                } else {
                    narracao.accept("Segue o jogo");
                }
            }
        }

        return resultado;
    }

    public void disputarPenaltis(Time timeA, Time timeB, ResultadoPartida resultado) {
        disputarPenaltis(timeA, timeB, resultado, System.out::println);
    }

    public void disputarPenaltis(Time timeA, Time timeB, ResultadoPartida resultado, Consumer<String> narracao) {
        Random random = new Random();
        ArrayList<Jogador> batedoresA = ordenarBatedores(timeA);
        ArrayList<Jogador> batedoresB = ordenarBatedores(timeB);
        Jogador goleiroA = buscarGoleiro(timeA);
        Jogador goleiroB = buscarGoleiro(timeB);

        narracao.accept("\n==================================");
        narracao.accept("         DISPUTA DE PÊNALTIS");
        narracao.accept("==================================");

        narracao.accept("\nBatedores do " + timeA.getNome() + ":");
        for (int i = 0; i < 5; i++) {
            narracao.accept((i + 1) + " - " + batedoresA.get(i).getNome());
        }

        narracao.accept("\nBatedores do " + timeB.getNome() + ":");
        for (int i = 0; i < 5; i++) {
            narracao.accept((i + 1) + " - " + batedoresB.get(i).getNome());
        }

        for (int i = 0; i < 5; i++) {
            if (!cobrarPenalti(timeA, batedoresA.get(i), goleiroB, resultado, random, narracao)) {
                return;
            }
            if (!cobrarPenalti(timeB, batedoresB.get(i), goleiroA, resultado, random, narracao)) {
                return;
            }
        }

        int indice = 5;
        while (resultado.getPenaltisTimeA() == resultado.getPenaltisTimeB()) {
            narracao.accept("\n==================================");
            narracao.accept("       COBRANÇAS ALTERNADAS");
            narracao.accept("==================================");

            if (!cobrarPenalti(timeA, batedoresA.get(indice % batedoresA.size()), goleiroB,
                    resultado, random, narracao)) {
                return;
            }
            if (!cobrarPenalti(timeB, batedoresB.get(indice % batedoresB.size()), goleiroA,
                    resultado, random, narracao)) {
                return;
            }
            indice++;
        }

    }

    private boolean cobrarPenalti(Time timeAtacante, Jogador batedor, Jogador goleiro,
                                   ResultadoPartida resultado, Random random, Consumer<String> narracao) {
        narracao.accept("\n" + batedor.getNome() + " na bola...");

        int chute = random.nextInt(batedor.getMediaJogador()) + 1;
        int defesa = random.nextInt(goleiro.getMediaJogador()) + 1;

        if (chute > defesa) {
            resultado.registrarGolPenalti(timeAtacante);
            narracao.accept(batedor.getNome() + " converte para " + timeAtacante.getNome() + "!");
        } else {
            resultado.registrarPenaltiDefendido(goleiro);
            narracao.accept("Pega " + goleiro.getNome() + "!!!");
        }

        return true;
    }

    private ArrayList<Jogador> ordenarBatedores(Time time) {
        ArrayList<Jogador> batedores = new ArrayList<>();
        for (Jogador jogador : time.getJogadores()) {
            if (!jogador.getPosicao().equals("GOL")) {
                batedores.add(jogador);
            }
        }
        batedores.sort((j1, j2) -> Integer.compare(j2.getAtributo(1), j1.getAtributo(1)));
        return batedores;
    }

    private Jogador sortearAtacante(Time time, Random random) {
        ArrayList<Jogador> atacantes = new ArrayList<>();
        for (Jogador jogador : time.getJogadores()) {
            if (jogador.getPosicao().equals("ATA")) {
                atacantes.add(jogador);
            }
        }
        return atacantes.get(random.nextInt(atacantes.size()));
    }

    private Jogador buscarGoleiro(Time time) {
        for (Jogador jogador : time.getJogadores()) {
            if (jogador.getPosicao().equals("GOL")) {
                return jogador;
            }
        }
        throw new IllegalStateException("O time " + time.getNome() + " não possui goleiro.");
    }

    private String placar(ResultadoPartida r) {
        String base = r.getTimeA().getSigla() + " " + r.getGolsTimeA() + " x " + r.getGolsTimeB() + " " + r.getTimeB().getSigla();
        if (r.getPenaltisTimeA() != 0 || r.getPenaltisTimeB() != 0) base += " (pênaltis: " + r.getPenaltisTimeA() + " x " + r.getPenaltisTimeB() + ")";
        return base;
    }

}
