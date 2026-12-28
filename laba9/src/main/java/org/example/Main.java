package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javafx.scene.input.KeyEvent;
import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/calculator.fxml")
        );

        Scene scene = new Scene(loader.load());
        CalculatorController controller = loader.getController();

        scene.addEventFilter(KeyEvent.KEY_PRESSED,
                controller::handleSpecialKeys);
        scene.addEventFilter(KeyEvent.KEY_TYPED,
                controller::handleKeyboard);

        stage.setMinWidth(310);
        stage.setMinHeight(480);

        stage.setTitle("Калькулятор");
        stage.setScene(scene);
        stage.show();
        scene.getRoot().requestFocus();
    }

    public static void main(String[] args){
        launch(args);
    }
}
