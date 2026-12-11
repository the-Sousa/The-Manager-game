package app;

import java.util.ArrayList;
import java.util.Arrays;

public class TimeFixo extends Time {

    private String nome;

    private static String siglaDoTime(String nome) {
        return switch (nome) {
            case "Barcelona" -> "BAR"; case "Real Madrid" -> "RMA"; case "Manchester City" -> "MCI";
            case "Bayern Munchen" -> "BAY"; case "Santos" -> "SAN"; case "São Paulo" -> "SAO";
            case "Corinthians" -> "COR"; default -> "TIM";
        };
    }

    public TimeFixo(String nome) {
        super(nome, siglaDoTime(nome), true);

        if (nome.equals("Barcelona")) {
            montarElencoFixo(nomesBarca);
        }
        else if (nome.equals("Real Madrid")) {
            montarElencoFixo(nomesReal);
        }
        else if (nome.equals("Manchester City")) {
            montarElencoFixo(nomesCity);
        }
        else if (nome.equals("Bayern Munchen")) {
            montarElencoFixo(nomesBayern);
        }
        else if (nome.equals("Santos")) {
            montarElencoFixo(nomesSantos);
        }
        else if (nome.equals("São Paulo")) {
            montarElencoFixo(nomesSP);
        }
        else if (nome.equals("Corinthians")) {
            montarElencoFixo(nomesCorinthians);
        }
    }

    private ArrayList<String> nomesBarca = new ArrayList<>(Arrays.asList(
            "J. García", "J. Cancelo", "Cubarsí",
            "Balde", "E. García", "Pedri",
            "Gavi", "F. López", "L. Yamal",
            "Raphinha", "G. Jesus"
    ));
    private ArrayList<String> nomesReal = new ArrayList<>(Arrays.asList(
            "Courtois", "Alexander-Arnold", "E. Militão",
            "Huijsen", "A. Carreras", "F. Valverde",
            "Bellingham", "Tchouaméni", "Vini Jr.",
            "K. Mbappé", "Rodrygo"
    ));
    private ArrayList<String> nomesCity = new ArrayList<>(Arrays.asList(
            "Donnarumma", "R. Dias", "Gvardiol",
            "M. Guéhi", "Aït-Nouri", "Kovačić",
            "P. Foden", "Cherki", "Doku",
            "Haaland", "A. Semenyo"
    ));
    private ArrayList<String> nomesBayern = new ArrayList<>(Arrays.asList(
            "Neuer", "Upamecano", "J. Tah",
            "A. Davies", "J. Stanišić", "Kimmich",
            "Musiala", "A. Pavlović", "Olise",
            "H. Kane", "L. Díaz"
    ));
    private ArrayList<String> nomesSantos = new ArrayList<>(Arrays.asList(
            "Brazão", "L. Peres", "G. Escobar",
            "I. Vinícius", "G. Menino", "W. Arão",
            "Coutinho", "Arthur", "Neymar Jr.",
            "Gabigol", "Rony"
    ));
    private ArrayList<String> nomesSP = new ArrayList<>(Arrays.asList(
            "Rafael", "R. Tolói", "Arboleda",
            "Wendell", "M. Antônio", "Bobadilla",
            "L. Moura", "Luciano", "Calleri",
            "Ferreira", "A. Silva"
    ));
    private ArrayList<String> nomesCorinthians = new ArrayList<>(Arrays.asList(
            "H. Souza", "Matheuzinho", "G. Henrique",
            "A. Ramalho", "M. Bidu", "Raniele",
            "R. Garro", "B. Bidon", "M. Depay",
            "Y. Alberto", "P. Raul"
    ));

    private void montarElencoFixo (ArrayList<String> nomes) {
        for (int i = 0; i < 11; i++) {
            String nomeJogador = nomes.get(i);
            String posicaoJogador;
            if (i == 0) {
                posicaoJogador = "GOL";
            } else if (i < 5) {
                posicaoJogador = "DEF";
            } else if (i < 8) {
                posicaoJogador = "MEI";
            } else {
                posicaoJogador = "ATA";
            }

            Jogador jogador = new Jogador(nomeJogador, posicaoJogador);
            adicionarJogador(jogador);
        }
    }

    public static ArrayList<Time> criarTimesFixos () {
        ArrayList<Time> timesFixos = new ArrayList<Time>();
        TimeFixo barcelona = new TimeFixo ("Barcelona");
        timesFixos.add(barcelona);
        TimeFixo real = new TimeFixo ("Real Madrid");
        timesFixos.add(real);
        TimeFixo city = new TimeFixo ("Manchester City");
        timesFixos.add(city);
        TimeFixo bayern = new TimeFixo ("Bayern Munchen");
        timesFixos.add(bayern);
        TimeFixo santos = new TimeFixo ("Santos");
        timesFixos.add(santos);
        TimeFixo sp = new TimeFixo ("São Paulo");
        timesFixos.add(sp);
        TimeFixo corinthians = new TimeFixo ("Corinthians");
        timesFixos.add(corinthians);
        return timesFixos;
    }
}

