
package service;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class NavegacaoService {

    private static final double LARGURA_INICIAL = 1280;
    private static final double ALTURA_INICIAL = 760;

    private final Stage stage;
    private final AppContext context;
    private Scene scene;

    public NavegacaoService(Stage stage, AppContext context) {
        this.stage = stage;
        this.context = context;
    }

    public void irPara(String arquivo, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/" + arquivo)
            );

            Parent root = loader.load();

            Object controller = loader.getController();

            if (controller instanceof ContextAware c) {
                c.setContext(context);
            }

            if (scene == null) {
                scene = new Scene(
                        root,
                        LARGURA_INICIAL,
                        ALTURA_INICIAL
                );

                stage.setScene(scene);
                stage.setMinWidth(1180);
                stage.setMinHeight(720);
                stage.centerOnScreen();

            } else {
                scene.setRoot(root);
            }

            // Carrega o CSS global da aplicação
            var cssResource = getClass().getResource("/view/app.css");

            if (cssResource != null) {
                String css = cssResource.toExternalForm();

                if (!scene.getStylesheets().contains(css)) {
                    scene.getStylesheets().add(css);
                }
            } else {
                System.err.println(
                        "AVISO: app.css não encontrado em /view/app.css"
                );
            }

            stage.setTitle(titulo);
            stage.show();

        } catch (Exception e) {
            System.err.println("ERRO AO ABRIR A TELA: " + arquivo);
            e.printStackTrace();

            throw new IllegalStateException(
                    "Não foi possível abrir a tela " + arquivo, e
            );
        }
    }
}
