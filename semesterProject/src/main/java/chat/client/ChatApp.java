package chat.client;

import chat.config.Config;
import chat.controller.ChatController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.slf4j.*;
import java.io.IOException;

public class ChatApp extends Application {
    private static final Logger log = LoggerFactory.getLogger(ChatApp.class);
    private ChatController controller;

    public static void main(String[] args) {
        launch(args);
    }

    @Override public void start(Stage stage) {
        Thread.currentThread().setUncaughtExceptionHandler((thread, error) -> log.error("Ошибка интерфейса", error));
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/chat.fxml"));
            Scene scene = new Scene(loader.load(), 910, 680);
            controller = loader.getController();
            controller.configure(Config.load());
            stage.setScene(scene);
            stage.setMinWidth(640);
            stage.setMinHeight(620);
            stage.setTitle("Маяк • Общий чат");
            stage.show();
        } catch (IOException | RuntimeException e) {
            log.error("Ошибка запуска клиента", e);
            Alert alert = new Alert(Alert.AlertType.ERROR, "Проверьте настройки и logs/errors.log");
            alert.setTitle("Маяк");
            alert.setHeaderText("Не удалось открыть приложение");
            alert.showAndWait();
        }
    }

    @Override public void stop() {
        if (controller != null) controller.disconnect();
    }
}
