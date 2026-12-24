package chat.server;

import chat.config.Config;
import chat.dao.UserDao;
import chat.protocol.*;
import chat.service.AuthService;
import org.slf4j.*;
import java.io.IOException;
import java.net.*;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.*;

public final class ChatServer implements AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(ChatServer.class);
    private final ServerSocket listener;
    private final ExecutorService workers = Executors.newVirtualThreadPerTaskExecutor();
    private final Set<Socket> clients = ConcurrentHashMap.newKeySet();
    private final Room room;
    private final AuthService auth;
    private final int limit;
    private final int loginTimeoutMillis;

    public ChatServer(Config config) throws IOException, SQLException {
        auth = new AuthService(new UserDao(config.url()));
        room = new Room(config.maxLength());
        limit = config.maxClients();
        loginTimeoutMillis = config.loginTimeoutSeconds() * 1000;
        listener = new ServerSocket(config.port(), 50, InetAddress.getByName(config.host()));
        log.info("Сервер запущен на {}", listener.getLocalSocketAddress());
    }

    public int port() {
        return listener.getLocalPort();
    }

    public void serve() throws IOException {
        while (!listener.isClosed()) {
            try {
                // accept блокирует только этот поток. Для каждого TCP-соединения
                // создаётся отдельный обработчик со своим состоянием входа.
                accept(listener.accept());
            } catch (SocketException e) {
                if (!listener.isClosed()) throw e;
            }
        }
    }

    private synchronized void accept(Socket client) {
        if (listener.isClosed() || clients.size() >= limit) {
            log.warn("Нет свободных подключений");
            try (client) {
                new Wire(client).write(Packet.command(Type.ERROR, "Сервер занят. Попробуйте позже."));
            } catch (IOException e) {
                log.warn("Ошибка отказа в подключении", e);
            }
            return;
        }
        clients.add(client);
        workers.execute(() -> {
            log.info("Подключение {}", client.getRemoteSocketAddress());
            try (client) {
                client.setSoTimeout(loginTimeoutMillis);
                new Session(client, room, auth).run();
            } catch (SocketTimeoutException e) {
                log.warn("Истекло время ожидания входа {}", client.getRemoteSocketAddress());
            } catch (IOException e) {
                if (!listener.isClosed()) log.warn("Соединение прервано", e);
            } catch (RuntimeException e) {
                log.error("Ошибка обработки клиента", e);
            } finally {
                clients.remove(client);
                log.info("Отключение {}", client.getRemoteSocketAddress());
            }
        });
    }

    @Override public synchronized void close() {
        if (listener.isClosed()) return;
        try {
            listener.close();
        } catch (IOException e) {
            log.error("Ошибка остановки", e);
        }
        for (Socket socket : clients) {
            try {
                socket.close();
            } catch (IOException e) {
                log.warn("Ошибка отключения", e);
            }
        }
        workers.close();
        log.info("Сервер остановлен");
    }
}
