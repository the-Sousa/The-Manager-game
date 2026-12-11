package app;

import java.util.ArrayList;
import java.util.Collections;

public class Chaveamento {

    private String modoDeJogo;
    private Time timeCriado;

    public Chaveamento(String modoDeJogo, Time timeCriado) {
        this.modoDeJogo = modoDeJogo.toUpperCase();
        this.timeCriado = timeCriado;
    }

    public ArrayList<Time> sortearTimes() {
        ArrayList<Time> timesDisponiveis = TimeFixo.criarTimesFixos();
        Collections.shuffle(timesDisponiveis);

        int quantidadeTimes = 0;
        if (modoDeJogo.equals("FINAL")) {
            quantidadeTimes = 1;
        } else if (modoDeJogo.equals("SEMI")) {
            quantidadeTimes = 3;
        } else if (modoDeJogo.equals("QUARTAS")) {
            quantidadeTimes = 7;
        } else {
            throw new IllegalArgumentException("Modo de jogo inválido: " + modoDeJogo);
        }

        ArrayList<Time> sorteado = new ArrayList<>();
        sorteado.add(timeCriado);
        sorteado.addAll(timesDisponiveis.subList(0, quantidadeTimes));
        return sorteado;
    }
}
