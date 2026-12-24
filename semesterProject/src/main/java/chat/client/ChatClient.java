package chat.client;

import chat.config.Config;
import chat.exception.InvalidMessageException;
import chat.protocol.*;
import javafx.application.Platform;
import org.slf4j.*;
import java.io.IOException;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public final class ChatClient implements AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(ChatClient.class);
    private final Socket socket = new Socket();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final ExecutorService sender = Executors.newSingleThreadExecutor(Thread.ofVirtual().factory());
    private final Consumer<Packet> receive;
    private Wire wire;

    public ChatClient(Config config, Consumer<Packet> receive) {
        this.receive = receive;
        // Команды в одном исполнителе сохраняют порядок, даже если пользователь
        // нажал кнопку, пока connect ещё не закончился.
        sender.execute(() -> {
            try {
                socket.connect(new InetSocketAddress(config.host(), config.port()), 4000);
                wire = new Wire(socket);
                Thread.startVirtualThread(this::listen);
            } catch (IOException | RuntimeException e) {
                fail("Не удалось подключиться к серверу. Проверьте запуск сервера.", e);
            }
        });
    }

    private void listen() {
        try {
            Packet packet;
            while ((packet = wire.read()) != null) {
                Packet event = packet;
                switch (event.type()) {
                    case LOGIN, REGISTER, SEND, LOGOUT ->
                            throw new InvalidMessageException("Неожиданный ответ");
                    default -> Platform.runLater(() -> receive.accept(event));
                }
            }
            fail("Сервер закрыл соединение.", null);
        } catch (IOException | RuntimeException e) {
            fail("Связь с сервером потеряна.", e);
        }
    }

    private void fail(String message, Throwable cause) {
        // connect при отказе может сам закрыть сокет. Оповещение нужно
        // пропустить только если соединение уже завершил наш код.
        if (!closed.compareAndSet(false, true)) return;
        log.warn(message, cause);
        Platform.runLater(() -> receive.accept(null));
        release();
    }

    public void send(Packet packet) {
        try {
            sender.execute(() -> {
                try {
                    wire.write(packet);
                } catch (IOException e) {
                    fail("Ошибка отправки", e);
                }
            });
        } catch (RejectedExecutionException e) {
            log.warn("Соединение уже закрыто", e);
        }
    }

    @Override public void close() {
        if (closed.compareAndSet(false, true)) release();
    }

    private void release() {
        sender.shutdownNow();
        try {
            socket.close();
        } catch (IOException e) {
            log.warn("Ошибка закрытия клиента", e);
        }
    }
}
