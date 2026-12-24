package chat.controller;

import chat.client.ChatClient;
import chat.config.Config;
import chat.protocol.Packet;
import chat.protocol.MessageText;
import javafx.application.Platform;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import static chat.protocol.Type.*;

public class ChatController {
    @FXML private VBox auth, chat, messages;
    @FXML private Label title, status, account, online, error;
    @FXML private TextField username, draft;
    @FXML private PasswordField password, confirmation;
    @FXML private Button submit, toggle;
    @FXML private ScrollPane history;

    private Config config;
    private final PauseTransition responseTimeout = new PauseTransition(Duration.seconds(15));
    private ChatClient client;
    private boolean registering;
    private int generation;

    public void configure(Config config) {
        this.config = config;
        responseTimeout.setOnFinished(event -> {
            disconnect();
            showForm(registering, "Сервер не ответил. Повторите попытку.");
        });
        for (Region node : new Region[]{auth, chat, confirmation, error}) {
            node.managedProperty().bind(node.visibleProperty());
        }
        messages.heightProperty().addListener((obs, old, height) -> history.setVvalue(1));
        showForm(false, "");
    }

    private void showForm(boolean register, String feedback) {
        registering = register;
        chat.setVisible(false);
        auth.setVisible(true);
        confirmation.setVisible(register);
        password.clear();
        confirmation.clear();
        status.setText(feedback);
        title.setText(register ? "Создать аккаунт" : "Вход в Маяк");
        submit.setText(register ? "Зарегистрироваться" : "Войти");
        toggle.setText(register ? "Уже есть аккаунт? Войти" : "Создать аккаунт");
        auth.setDisable(false);
    }

    @FXML private void switchForm() {
        showForm(!registering, "");
    }

    @FXML private void authorize() {
        if (auth.isDisabled()) return;
        if (username.getText().isBlank() || password.getText().isBlank()) {
            status.setText("Введите логин и пароль.");
            return;
        }
        if (registering && !password.getText().equals(confirmation.getText())) {
            status.setText("Пароли не совпадают.");
            return;
        }
        status.setText("Подключаемся…");
        auth.setDisable(true);
        responseTimeout.playFromStart();
        if (client == null) {
            // Отложенные события старого соединения не должны менять новый экран.
            int id = ++generation;
            client = new ChatClient(config, packet -> {
                if (generation == id) receive(packet);
            });
        }
        client.send(Packet.credentials(registering ? REGISTER : LOGIN, username.getText().strip(),
                password.getText(), registering ? confirmation.getText() : null));
        password.clear();
        confirmation.clear();
    }

    private void receive(Packet packet) {
        responseTimeout.stop();
        if (packet == null) {
            String feedback = status.getText();
            disconnect();
            showForm(registering, feedback.startsWith("Сервер занят") ? feedback :
                    "Нет связи с сервером. Проверьте подключение и повторите попытку.");
            return;
        }
        switch (packet.type()) {
            case ERROR -> {
                auth.setDisable(false);
                status.setText(packet.text());
                error.setText(packet.text());
                error.setVisible(true);
            }
            case REGISTERED -> showForm(false, "Аккаунт создан. Введите пароль для входа.");
            case AUTH_OK -> {
                account.setText(packet.username());
                auth.setVisible(false);
                chat.setVisible(true);
                error.setVisible(false);
                online.setText("В сети");
                Platform.runLater(draft::requestFocus);
            }
            case ONLINE -> online.setText("В сети · " + packet.count());
            case MESSAGE, SYSTEM -> addMessage(packet);
            default -> throw new IllegalStateException("Неизвестный ответ");
        }
    }

    private void addMessage(Packet p) {
        HBox row = new HBox();
        if (p.type() == SYSTEM) {
            row.setAlignment(Pos.CENTER);
            Label notice = new Label(p.text() + "   ·   " + p.time());
            notice.getStyleClass().add("notice");
            row.getChildren().add(notice);
        } else {
            boolean mine = account.getText().equals(p.username());
            row.setAlignment(mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            Label meta = new Label(p.username() + "   ·   " + p.time());
            meta.getStyleClass().add("meta");
            Label body = new Label(p.text());
            body.setWrapText(true);
            body.setMinHeight(Region.USE_PREF_SIZE);
            VBox bubble = new VBox(5, meta, body);
            bubble.getStyleClass().add(mine ? "mine" : "theirs");
            bubble.maxWidthProperty().bind(messages.widthProperty().multiply(0.68));
            row.getChildren().add(bubble);
        }
        if (messages.getChildren().size() >= 500) messages.getChildren().removeFirst();
        messages.getChildren().add(row);
        Platform.runLater(() -> history.setVvalue(1));
    }

    @FXML private void send() {
        String text = draft.getText();
        if (!MessageText.valid(text, config.maxLength())) {
            error.setText(MessageText.hint(config.maxLength()));
            error.setVisible(true);
            return;
        }
        error.setVisible(false);
        client.send(Packet.command(SEND, text));
        draft.clear();
        draft.requestFocus();
    }

    @FXML private void logout() {
        disconnect();
        showForm(false, "Вы вышли из чата.");
    }

    public void disconnect() {
        responseTimeout.stop();
        generation++;
        if (client != null) {
            ChatClient previous = client;
            client = null;
            Thread.startVirtualThread(previous::close);
        }
        draft.clear();
        messages.getChildren().clear();
    }
}
