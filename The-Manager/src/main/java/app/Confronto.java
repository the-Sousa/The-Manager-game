package app;
public class Confronto {
    private final Time timeA, timeB;
    private StatusConfronto status=StatusConfronto.PENDENTE;
    private ResultadoPartida resultado;
    public Confronto(Time timeA, Time timeB) {
        this.timeA = timeA;
        this.timeB = timeB;
    }
    public Time getTimeA() {return timeA;}
    public Time getTimeB() {return timeB;}
    public StatusConfronto getStatus() {return status;}
    public void setStatus(StatusConfronto status) {this.status=status;}
    public ResultadoPartida getResultado() {return resultado;}
    public void setResultado(ResultadoPartida resultado) {
        this.resultado = resultado;
        this.status = StatusConfronto.FINALIZADO;}
    public boolean envolve(Time time){return timeA == time||timeB == time;}
}
