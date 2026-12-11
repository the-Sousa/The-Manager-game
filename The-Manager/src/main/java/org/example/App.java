package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import service.AppContext;
import service.NavegacaoService;

public class App extends Application {
    private static NavegacaoService navegacao;
    public static NavegacaoService getNavegacao() {
        return navegacao;
    }
    @Override public void start(Stage stage) {
        AppContext context=new AppContext();
        navegacao=new NavegacaoService(stage,context);
        navegacao.irPara("tela-inicial.fxml","Campeonato de Futebol");
    }
    public static void main(String[] args) {
        launch(args);
    }
}
