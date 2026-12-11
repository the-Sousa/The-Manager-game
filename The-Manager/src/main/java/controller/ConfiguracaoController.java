package controller;
import app.*;import javafx.fxml.FXML;import javafx.scene.control.*;import service.*;import org.example.App;
public class ConfiguracaoController implements ContextAware {
    private AppContext context; public void setContext(AppContext c){context=c;modo.getItems().setAll("Quartas de final","Semifinal","Final direta");modo.getSelectionModel().selectFirst();siglaTime.textProperty().addListener((obs,oldValue,newValue)->{if(newValue.length()>3)siglaTime.setText(newValue.substring(0,3));});}
    @FXML private TextField nomeTime,siglaTime; @FXML private ComboBox<String> modo; @FXML private Label erro;
    @FXML private void confirmar(){String nome=nomeTime.getText()==null?"":nomeTime.getText().trim();String sigla=siglaTime.getText()==null?"":siglaTime.getText().trim();if(nome.isEmpty()){erro.setText("Informe o nome do time.");return;}if(!sigla.matches("[A-Za-z]{3}")){erro.setText("A sigla deve conter exatamente três letras.");return;}String m=modo.getValue();String codigo=m.startsWith("Quartas")?"QUARTAS":m.startsWith("Semifinal")?"SEMI":"FINAL";try{context.iniciar(nome,sigla,codigo);App.getNavegacao().irPara("chaveamento.fxml","Chaveamento");}catch(Exception ex){erro.setText(ex.getMessage());}}
    @FXML private void voltar(){App.getNavegacao().irPara("tela-inicial.fxml","Campeonato de Futebol");}
}
