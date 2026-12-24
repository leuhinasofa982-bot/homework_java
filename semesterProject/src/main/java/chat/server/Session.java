package chat.server;

import chat.exception.*;
import chat.protocol.*;
import chat.service.AuthService;
import org.slf4j.*;
import java.io.IOException;
import java.net.Socket;
import java.sql.SQLException;
import java.util.concurrent.*;
import static chat.protocol.Type.*;

final class Session {
    private static final Logger log = LoggerFactory.getLogger(Session.class);
    private final Socket socket;
    private final Room room;
    private final AuthService auth;
    private final BlockingQueue<Packet> outgoing = new ArrayBlockingQueue<>(128);
    private String name;

    Session(Socket socket, Room room, AuthService auth) {
        this.socket = socket;
        this.room = room;
        this.auth = auth;
    }

    void send(Packet packet) {
        // Медленный клиент не должен задерживать остальных или занимать всю память.
        if (!outgoing.offer(packet)) {
            log.warn("Переполнение очереди клиента");
            disconnect();
        }
    }

    private void writeLoop(Wire wire) {
        try {
            while (!socket.isClosed()) wire.write(outgoing.take());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            if (!socket.isClosed()) log.warn("Ошибка отправки", e);
        } finally {
            disconnect();
        }
    }

    void disconnect() {
        try {
            socket.close();
        } catch (IOException e) {
            log.warn("Ошибка закрытия сокета", e);
        }
    }

    void run() throws IOException {
        Wire wire = new Wire(socket);
        Thread writer = Thread.startVirtualThread(() -> writeLoop(wire));
        try {
            while (!socket.isClosed()) {
                try {
                    Packet packet = wire.read();
                    if (packet == null || packet.type() == LOGOUT) break;
                    handle(packet);
                } catch (AuthenticationException | InvalidMessageException e) {
                    log.warn("Запрос отклонён: {}", e.getMessage());
                    send(Packet.command(ERROR, e.getMessage()));
                } catch (SQLException e) {
                    log.error("Ошибка базы данных", e);
                    send(Packet.command(ERROR, "База данных недоступна."));
                }
            }
        } finally {
            if (name != null) room.leave(name, this);
            writer.interrupt();
            disconnect();
        }
    }

    private void handle(Packet p) throws SQLException, IOException {
        switch (p.type()) {
            case REGISTER, LOGIN -> {
                if (name != null) throw new AuthenticationException("Сначала выйдите из чата.");
                if (p.type() == REGISTER) {
                    auth.register(p.username(), p.password(), p.confirmation());
                    log.info("Регистрация {}", p.username());
                    send(Packet.command(REGISTERED, null));
                } else {
                    auth.login(p.username(), p.password());
                    room.join(p.username(), this);
                    name = p.username();
                    // Участник может долго читать чат, ничего не отправляя.
                    socket.setSoTimeout(0);
                }
            }
            case SEND -> {
                if (name == null) throw new AuthenticationException("Сначала войдите в чат.");
                room.post(name, p.text());
            }
            default -> throw new InvalidMessageException("Ожидалась команда клиента.");
        }
    }
}
