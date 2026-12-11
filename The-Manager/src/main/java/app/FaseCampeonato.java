package app;
public enum FaseCampeonato {
    QUARTAS("QUARTAS DE FINAL", 8, 3), SEMIFINAL("SEMIFINAL", 4, 2), FINAL("FINAL", 2, 1);
    private final String descricao;
    private final int participantes;
    private final int treinamentos;
    FaseCampeonato(String descricao, int participantes, int treinamentos) {
        this.descricao = descricao;
        this.participantes = participantes;
        this.treinamentos = treinamentos;
    }
    public String getDescricao(){return descricao;}
    public int getParticipantes(){return participantes;}
    public int getTreinamentos(){return treinamentos;}
    public static FaseCampeonato identificar(int quantidade) {
        for(FaseCampeonato f:values())
            if(f.participantes==quantidade)
                return f;
        throw new IllegalArgumentException("Quantidade de participantes inválida: "+quantidade); }
}
