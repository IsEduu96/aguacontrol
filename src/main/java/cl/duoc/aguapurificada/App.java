package cl.duoc.aguapurificada;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene escena = new Scene(loader.load(), 960, 610);
        escena.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());

        stage.setTitle("AquaControl | Agua purificada");
        stage.setScene(escena);
        stage.setMinWidth(820);
        stage.setMinHeight(560);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}