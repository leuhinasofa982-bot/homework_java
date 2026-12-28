package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class GeometryMain extends Application {
    @Override
    public void start(Stage stage) throws IOException{
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/geometry.fxml")
        );

        Scene scene = new Scene(loader.load());

        stage.setMinWidth(600);
        stage.setMinHeight(450);

        stage.setTitle("Геометрические фигуры");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}
