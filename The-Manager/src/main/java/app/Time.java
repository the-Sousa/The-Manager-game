package app;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;
import java.text.Normalizer;

public class Time {
    private final Random random = new Random();
    private String nome;
    private String sigla;
    private final ArrayList<Jogador> jogadores = new ArrayList<>();

    protected void adicionarJogador(Jogador jogador) { jogadores.add(jogador); }

    public Time(String nome) { this(nome, gerarSigla(nome), false); }
    public Time(String nome, boolean timeFixo) { this(nome, gerarSigla(nome), timeFixo); }
    public Time(String nome, String sigla) { this(nome, sigla, false); }
    protected Time(String nome, String sigla, boolean timeFixo) {
        this.nome = nome;
        this.sigla = validarSigla(sigla);
        if (!timeFixo) montarElenco();
    }

    private static String validarSigla(String valor) {
        if (valor == null || !valor.trim().matches("[A-Za-z]{3}")) throw new IllegalArgumentException("A sigla deve conter exatamente três letras.");
        return valor.trim().toUpperCase();
    }
    private static String gerarSigla(String nome) {
        String limpo = nome == null ? "TIM" : Normalizer.normalize(nome, Normalizer.Form.NFD).replaceAll("\\p{M}", "").replaceAll("[^A-Za-z]", "").toUpperCase();
        return (limpo + "TIM").substring(0, 3);
    }

    private ArrayList<String> nomesDisponiveis = new ArrayList<>(Arrays.asList("João", "Lucas", "Gabriel", "Pedro", "Matheus", "Miguel", "Arthur", "Rafael", "Felipe", "Gustavo", "Henrique", "Daniel", "Leonardo", "Bruno", "Thiago", "André", "Vinícius", "Caio", "Eduardo", "Guilherme", "Marcelo", "Rodrigo", "Fernando", "Diego", "Carlos", "Alexandre", "Bernardo", "Samuel", "Nicolas", "Enzo", "Davi", "Murilo", "Otávio", "Antônio", "Ricardo", "Vitor", "Wesley", "Renato", "Leandro"));
    private ArrayList<String> sortearNomes() { Collections.shuffle(nomesDisponiveis); return new ArrayList<>(nomesDisponiveis.subList(0, 11)); }
    private void montarElenco() {
        ArrayList<String> nomesSorteados = sortearNomes();
        for (int i = 0; i < 11; i++) {
            String posicao = i < 3 ? "ATA" : i < 6 ? "MEI" : i < 10 ? "DEF" : "GOL";
            jogadores.add(new Jogador(nomesSorteados.get(i), posicao));
        }
    }
    public int calcularMediaPosicao(String posicao) {
        int soma = 0, quantidade = 0;
        for (Jogador jogador : jogadores) if (jogador.getPosicao().equals(posicao)) for (Integer atributo : jogador.getAtributos()) { soma += atributo; quantidade++; }
        return quantidade == 0 ? 0 : (int) Math.ceil((double) soma / quantidade);
    }
    public void treinarJogadores(String posicao) {
        for (Jogador jogador : jogadores) if (jogador.getPosicao().equals(posicao)) for (int k = 0; k < 6; k++) jogador.getAtributos().set(k, jogador.getAtributos().get(k) + random.nextInt(4));
    }
    public ArrayList<Jogador> getJogadores() { return jogadores; }
    public String getNome() { return nome; }
    public String getSigla() { return sigla; }
    public void setSigla(String sigla) { this.sigla = validarSigla(sigla); }
    public int getMediaATA() { return calcularMediaPosicao("ATA"); }
    public int getMediaMEI() { return calcularMediaPosicao("MEI"); }
    public int getMediaDEF() { return calcularMediaPosicao("DEF"); }
}
