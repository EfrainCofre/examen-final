package cl.duoc.limpioexpress;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(
                App.class.getResource("/cl/duoc/limpioexpress/view/lavanderia-view.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("LimpioExpress - Sistema de Lavandería");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}