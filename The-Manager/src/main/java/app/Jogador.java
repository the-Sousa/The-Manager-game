package app;

import java.util.ArrayList;
import java.util.Random;

public class Jogador {

    private Random random = new Random();

    private String nome;
    private String posicao;
    private ArrayList<Integer> atributos = new ArrayList<>();

    public Jogador (String nome, String posicao) {
        this.nome = nome;
        this.posicao = posicao;
        sortearAtributos();
    }

    private void sortearAtributos() {
        for (int i = 0; i < 6; i++) {
            int numero = 50 + random.nextInt(50);
            atributos.add(numero);
        }
    }

    // GETS E SETS (SE NECESSÁRIO):
    public void setAtributo (int indice, int novoValor) {
        atributos.set( indice, novoValor );
    }

    public String getNome() {
        return nome;
    }

    public String getPosicao() {
        return posicao;
    }

    public ArrayList<Integer> getAtributos() {
        return atributos;
    }

    public int getAtributo(int indice) {
        return atributos.get(indice);
    }

    public int getMediaJogador() {

        int soma = 0;

        for (int i = 0; i < atributos.size(); i++) {
            soma += atributos.get(i);
        }

        return soma / atributos.size();
    }
}
