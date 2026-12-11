package cl.calidadmolde.calidadmolde;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class CalidadMoldeApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(CalidadMoldeApp.class.getResource("/view/hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1050, 640);
        stage.setTitle("Calidad Molde - Inventario");
        stage.setScene(scene);
        stage.show();
    }
}