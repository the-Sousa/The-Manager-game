
package service;

import app.*;
import java.util.*;

public class AppContext {

    private Time meuTime;
    private Campeonato campeonato;

    private ArrayList<Time> timesRodada = new ArrayList<>();
    private ArrayList<Confronto> confrontos = new ArrayList<>();

    // Guarda todos os confrontos de todas as fases.
    private final ArrayList<Confronto> historicoConfrontos = new ArrayList<>();

    private FaseCampeonato fase;
    private FaseCampeonato faseInicial;

    private int treinamentosRestantes;

    private Confronto confrontoAtual;
    private Time campeao;

    public void iniciar(String nome, String sigla, String modo) {

        meuTime = new Time(nome.trim(), sigla.trim().toUpperCase());
        campeonato = new Campeonato(meuTime);

        // Limpa os dados de uma carreira anterior, caso exista.
        historicoConfrontos.clear();
        confrontos.clear();
        campeao = null;
        confrontoAtual = null;

        Chaveamento c = new Chaveamento(modo, meuTime);

        timesRodada = c.sortearTimes();

        // Guarda o formato original do campeonato.
        faseInicial = FaseCampeonato.identificar(timesRodada.size());

        prepararFase();
    }

    private void prepararFase() {

        fase = FaseCampeonato.identificar(timesRodada.size());

        treinamentosRestantes = fase.getTreinamentos();

        // A lista atual recebe somente os confrontos da nova fase.
        confrontos = new ArrayList<>();

        for (int i = 0; i < timesRodada.size(); i += 2) {

            Confronto confronto = new Confronto(
                    timesRodada.get(i),
                    timesRodada.get(i + 1)
            );

            confrontos.add(confronto);

            // Diferentemente da lista atual, esta nunca é substituída
            // durante o avanço das fases.
            historicoConfrontos.add(confronto);
        }
    }

    public void finalizarConfronto(Confronto c, ResultadoPartida r) {

        c.setResultado(r);
        campeonato.registrarResultado(r);
    }

    public boolean faseConcluida() {

        return confrontos.stream().allMatch(
                c -> c.getStatus() == StatusConfronto.FINALIZADO
        );
    }

    public boolean avancarFase() {

        if (!faseConcluida()) {
            return false;
        }

        ArrayList<Time> classificados = new ArrayList<>();

        for (Confronto c : confrontos) {
            classificados.add(c.getResultado().getVencedor());
        }

        if (classificados.size() == 1) {

            campeao = classificados.get(0);
            return true;
        }

        timesRodada = classificados;

        prepararFase();

        return true;
    }

    public boolean isCampeonatoFinalizado() {
        return campeao != null;
    }

    public boolean podeAssistirOuSimular(Confronto c) {
        return c.getStatus() == StatusConfronto.PENDENTE;
    }

    public boolean ehPrimeiroConfrontoDoUsuario(Confronto c) {
        return c.envolve(meuTime)
                && c.getStatus() == StatusConfronto.PENDENTE;
    }

    public boolean primeiroConfrontoDoUsuarioPendente() {

        return confrontos.stream().anyMatch(
                this::ehPrimeiroConfrontoDoUsuario
        );
    }

    public boolean podeSimular(Confronto c) {

        return c.getStatus() == StatusConfronto.PENDENTE
                && !c.envolve(meuTime)
                && !primeiroConfrontoDoUsuarioPendente();
    }

    public boolean podeTreinar() {

        return treinamentosRestantes > 0
                && confrontos.stream().anyMatch(
                c -> c.envolve(meuTime)
                        && c.getStatus() == StatusConfronto.PENDENTE
        );
    }

    public boolean treinar(String posicao) {

        if (!podeTreinar()) {
            return false;
        }

        int media = meuTime.calcularMediaPosicao(posicao);

        if (media >= 97) {
            return false;
        }

        meuTime.treinarJogadores(posicao);
        treinamentosRestantes--;

        return true;
    }

    public boolean posicaoTreinavel(String p) {
        return meuTime != null && meuTime.calcularMediaPosicao(p) < 97;
    }

    // Getters

    public Time getMeuTime() {
        return meuTime;
    }

    public Campeonato getCampeonato() {
        return campeonato;
    }

    // Confrontos somente da fase atual.
    public ArrayList<Confronto> getConfrontos() {
        return confrontos;
    }

    // Confrontos de todas as fases.
    public ArrayList<Confronto> getHistoricoConfrontos() {
        return new ArrayList<>(historicoConfrontos);
    }

    public FaseCampeonato getFase() {
        return fase;
    }

    public FaseCampeonato getFaseInicial() {
        return faseInicial;
    }

    public int getTreinamentosRestantes() {
        return treinamentosRestantes;
    }

    public Confronto getConfrontoAtual() {
        return confrontoAtual;
    }

    public void setConfrontoAtual(Confronto c) {
        confrontoAtual = c;
    }

    public Time getCampeao() {
        return campeao;
    }
}
