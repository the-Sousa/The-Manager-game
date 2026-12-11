package controller;
import javafx.fxml.FXML;import javafx.application.Platform;import service.*;import org.example.App;
public class TelaInicialController implements ContextAware {
    private AppContext context; public void setContext(AppContext c){context=c;}
    @FXML private void jogar(){App.getNavegacao().irPara("configuracao.fxml","Configuração do campeonato");}
    @FXML private void sair(){Platform.exit();}
}
