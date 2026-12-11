package app;

import java.util.*;

public class Campeonato {
    private final Time timeCriado;
    private final ArrayList<ResultadoPartida> historicoPartidas = new ArrayList<>();

    public Campeonato(Time timeCriado) {
        this.timeCriado = Objects.requireNonNull(timeCriado, "O time do usuário é obrigatório.");
    }

    public void registrarResultado(ResultadoPartida resultado) {
        if (resultado != null && !historicoPartidas.contains(resultado)) {
            historicoPartidas.add(resultado);
        }
    }

    public ArrayList<ResultadoPartida> getHistoricoPartidas() {
        return new ArrayList<>(historicoPartidas);
    }

    public Time getTimeCriado() {
        return timeCriado;
    }

    public Jogador getArtilheiro() {
        Map<Jogador, Integer> gols = new LinkedHashMap<>();
        for (ResultadoPartida resultado : historicoPartidas) {
            for (Jogador jogador : resultado.getGoleadores()) {
                gols.merge(jogador, 1, Integer::sum);
            }
        }
        return gols.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public int getGolsArtilheiro() {
        Jogador artilheiro = getArtilheiro();
        if (artilheiro == null) return 0;
        int total = 0;
        for (ResultadoPartida resultado : historicoPartidas) {
            for (Jogador goleador : resultado.getGoleadores()) {
                if (goleador == artilheiro) total++;
            }
        }
        return total;
    }

    public Jogador getMelhorGoleiro() {
        Map<Jogador, Integer> defesas = new LinkedHashMap<>();
        for (ResultadoPartida resultado : historicoPartidas) {
            for (Jogador jogador : resultado.getGoleirosQueDefenderam()) {
                defesas.merge(jogador, 1, Integer::sum);
            }
        }
        return defesas.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public int getDefesasMelhorGoleiro() {
        Jogador goleiro = getMelhorGoleiro();
        if (goleiro == null) return 0;
        int total = 0;
        for (ResultadoPartida resultado : historicoPartidas) {
            for (Jogador defensor : resultado.getGoleirosQueDefenderam()) {
                if (defensor == goleiro) total++;
            }
        }
        return total;
    }
}
