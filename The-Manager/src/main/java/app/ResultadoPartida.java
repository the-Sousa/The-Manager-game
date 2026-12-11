package app;

import java.util.ArrayList;

public class ResultadoPartida {

    private Time timeA;
    private Time timeB;
    private int golsTimeA;
    private int golsTimeB;
    private int penaltisTimeA;
    private int penaltisTimeB;
    private ArrayList<Jogador> goleadores = new ArrayList<>();
    private ArrayList<Jogador> goleirosQueDefenderam = new ArrayList<>();

    public ResultadoPartida(Time timeA, Time timeB) {
        this.timeA = timeA;
        this.timeB = timeB;
    }

    public void registrarGol(Time time, Jogador goleador) {
        if (time == timeA) {
            golsTimeA++;
        } else if (time == timeB) {
            golsTimeB++;
        }
        goleadores.add(goleador);
    }

    public void registrarDefesa(Jogador goleiro) {
        goleirosQueDefenderam.add(goleiro);
    }

    public void registrarGolPenalti(Time time) {
        if (time == timeA) {
            penaltisTimeA++;
        } else if (time == timeB) {
            penaltisTimeB++;
        }
    }

    public void registrarPenaltiDefendido(Jogador goleiro) {
        goleirosQueDefenderam.add(goleiro);
    }

    public void exibirPlacarParcial() {
        System.out.println(timeA.getNome() + " " + golsTimeA + " x " + golsTimeB + " " + timeB.getNome());
    }

    public void exibirPlacarFinal() {
        if (penaltisTimeA == 0 && penaltisTimeB == 0) {
            System.out.println(timeA.getNome() + " " + golsTimeA + " x " + golsTimeB + " " + timeB.getNome());
        } else {
            System.out.println(timeA.getNome() + " " + golsTimeA + "(" + penaltisTimeA + ") x "
                    + golsTimeB + "(" + penaltisTimeB + ") " + timeB.getNome());
        }
    }

    public Time getTimeA() {
        return timeA;
    }

    public Time getTimeB() {
        return timeB;
    }

    public int getGolsTimeA() {
        return golsTimeA;
    }

    public int getGolsTimeB() {
        return golsTimeB;
    }

    public int getPenaltisTimeA() {
        return penaltisTimeA;
    }

    public int getPenaltisTimeB() {
        return penaltisTimeB;
    }

    public ArrayList<Jogador> getGoleadores() {
        return new ArrayList<>(goleadores);
    }

    public ArrayList<Jogador> getGoleirosQueDefenderam() {
        return new ArrayList<>(goleirosQueDefenderam);
    }

    public Time getVencedor() {
        if (golsTimeA > golsTimeB || (golsTimeA == golsTimeB && penaltisTimeA > penaltisTimeB)) {
            return timeA;
        }
        if (golsTimeB > golsTimeA || (golsTimeA == golsTimeB && penaltisTimeB > penaltisTimeA)) {
            return timeB;
        }
        return null;
    }
}
