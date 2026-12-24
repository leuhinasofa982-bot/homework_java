package chat.server;

import chat.controller.ChatController;
import chat.protocol.*;
import java.net.Socket;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.input.*;
import org.junit.jupiter.api.*;
import java.util.concurrent.*;
import java.util.function.BooleanSupplier;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(30)
class FxTest extends ServerFixture {
    private Parent root;
    private ChatController controller;

    @BeforeAll static void init() {
        Platform.startup(() -> Platform.setImplicitExit(false));
    }

    @AfterAll static void exit() {
        Platform.exit();
    }

    private void fx(Runnable action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task);
        task.get(5, TimeUnit.SECONDS);
    }

    private void await(BooleanSupplier condition) throws Exception {
        for (int i = 0; i < 150; i++) {
            FutureTask<Boolean> check = new FutureTask<>(condition::getAsBoolean);
            Platform.runLater(check);
            if (check.get(2, TimeUnit.SECONDS)) return;
            Thread.sleep(40);
        }
        fail("Экран не обновился");
    }

    private TextField field(String id) { return (TextField) root.lookup("#" + id); }
    private void click(String id) { ((Button) root.lookup("#" + id)).fire(); }
    private String label(String id) { return ((Label) root.lookup("#" + id)).getText(); }

    // Снимки реальной JavaFX-сцены для проверки вёрстки без открытия окна.
    private void snapshot(String screen) {
        var image = root.snapshot(null, null);
        int w = (int) image.getWidth();
        int h = (int) image.getHeight();
        var png = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) png.setRGB(x, y, image.getPixelReader().getArgb(x, y));
        }
        try {
            javax.imageio.ImageIO.write(png, "png", new java.io.File("target/" + screen + ".png"));
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    @Test void screens() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/chat.fxml"));
        FutureTask<Parent> load = new FutureTask<>(() -> loader.load());
        Platform.runLater(load);
        root = load.get(5, TimeUnit.SECONDS);
        controller = loader.getController();
        try {
            fx(() -> {
                controller.configure(config);
                new Scene(root, 640, 620);
                root.applyCss();
                root.layout();
                snapshot("login");
                click("toggle");
                snapshot("register");
                field("username").setText("Софья");
                field("password").setText("пароль123");
                click("submit");
                assertTrue(label("status").contains("не совпадают"));
                field("confirmation").setText("пароль123");
                click("submit");
            });
            await(() -> label("status").contains("создан"));
            login();
            try (Socket second = new Socket(config.host(), config.port())) {
                second.setSoTimeout(5000);
                Wire peer = new Wire(second);
                peer.write(Packet.credentials(Type.REGISTER, "Аня", "пароль456", "пароль456"));
                assertEquals(Type.REGISTERED, peer.read().type());
                peer.write(Packet.credentials(Type.LOGIN, "Аня", "пароль456", null));
                peer.write(Packet.command(Type.SEND, "Софья, привет! Как идёт подготовка к защите?"));
                await(() -> label("online").endsWith("2") && root.lookup(".theirs") != null);
                sendAndCheck();
                for (int i = 0; i < 12; i++) {
                    peer.write(Packet.command(Type.SEND, "Длинная фраза ".repeat(6)));
                }
                await(() -> root.lookupAll(".theirs").size() == 13);
                fx(() -> {
                    root.applyCss();
                    root.layout();
                    ScrollPane pane = (ScrollPane) root.lookup("#history");
                    assertTrue(pane.getContent().getBoundsInLocal().getHeight() > pane.getViewportBounds().getHeight());
                    assertEquals(pane.getVmax(), pane.getVvalue(), 0.001);
                    snapshot("scroll");
                });
            }
            await(() -> label("online").endsWith("1"));
            fx(() -> {
                click("exit");
                assertTrue(root.lookup("#auth").isVisible());
            });
            login();
            server.close();
            await(() -> label("status").contains("Нет связи"));
            fx(() -> {
                field("password").setText("пароль123");
                click("submit");
            });
            await(() -> label("status").contains("Нет связи") && !root.lookup("#auth").isDisabled());
        } finally {
            fx(controller::disconnect);
        }
    }

    private void sendAndCheck() throws Exception {
        fx(() -> {
            field("draft").setText("\u00a0");
            click("sendButton");
            assertTrue(root.lookup("#error").isVisible());
            field("draft").setText("Привет! Проверяю чат.");
            click("sendButton");
            field("draft").setText("Твои сообщения вижу. А ты мои?");
            field("draft").fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "\r", "Enter",
                    KeyCode.ENTER, false, false, false, false));
        });
        await(() -> root.lookupAll(".mine").size() == 2);
        fx(() -> {
            root.applyCss();
            root.layout();
            assertEquals("Софья", label("account"));
            snapshot("chat");
        });
    }

    private void login() throws Exception {
        fx(() -> {
            field("password").setText("пароль123");
            click("submit");
        });
        await(() -> root.lookup("#chat").isVisible() && label("online").endsWith("1"));
    }
}
