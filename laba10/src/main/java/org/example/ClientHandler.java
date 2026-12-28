package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

import static java.nio.charset.StandardCharsets.UTF_8;

final class ClientHandler implements Runnable {
    private static final AtomicLong NEXT_SESSION = new AtomicLong();
    private static final Logger LOG = LoggerFactory.getLogger(ClientHandler.class);
    private final ChatServer server;
    private final Socket socket;
    private final BlockingQueue<String> outgoing = new ArrayBlockingQueue<>(256);
    // Сохраняем номера сеансов, чтобы не передать личное сообщение новому владельцу ника.
    private Map<String, Long> lastList = Map.of();
    private String name;
    private final long session = NEXT_SESSION.incrementAndGet();

    ClientHandler(ChatServer server, Socket socket) {
        this.server = server;
        this.socket = socket;
    }

    String name() {
        return name;
    }

    long session() {
        return session;
    }

    @Override
    public void run() {
        Thread writer = null;
        try {
            socket.setSoTimeout(30000);
            BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream(), UTF_8));
            BufferedWriter output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), UTF_8));
            String login = Protocol.readCommand(input);
            if (login == null) {
                return;
            }
            name = login.startsWith("LOGIN ") ? login.substring(6) : "";
            if (!Protocol.validName(name) || !server.register(this)) {
                LOG.warn("Отклонена регистрация с {}", socket.getRemoteSocketAddress());
                Protocol.write(output, "ERR Ник недопустим или уже занят");
                return;
            }
            socket.setSoTimeout(0);
            writer = Thread.startVirtualThread(() -> writeLoop(output));
            String line;
            while ((line = Protocol.readCommand(input)) != null && !line.equals("QUIT")) {
                handle(line);
            }
        } catch (IOException e) {
            if (!socket.isClosed()) {
                LOG.warn("Соединение прервано ({}): {}", name, e.getMessage());
            }
        } finally {
            server.remove(this);
            close();
            if (writer != null) {
                writer.interrupt();
            }
        }
    }

    private void handle(String line) {
        if (line.equals("LIST")) {
            lastList = server.listUsers();
            send("USERS " + String.join(" ", lastList.keySet()));
        } else if (line.startsWith("ALL ")) {
            route("ALL", line.substring(4));
        } else if (line.startsWith("PM ") && line.indexOf(' ', 3) > 3) {
            int end = line.indexOf(' ', 3);
            String to = line.substring(3, end);
            if (Protocol.validName(to)) {
                route(to, line.substring(end + 1));
            } else {
                reject("Некорректный адресат");
            }
        } else {
            reject("Неизвестная команда");
        }
    }

    private void route(String to, String text) {
        if (!Protocol.validText(text)) {
            reject("Нужен непустой текст до " + Protocol.MAX_TEXT + " символов без управляющих знаков");
            return;
        }
        String message = Protocol.message(name, to, text);
        LOG.info("{}", message);
        if (to.equals("ALL")) {
            server.broadcast(message);
        } else if (!server.deliver(to, lastList.get(to), message)) {
            reject("Адресат недоступен. Обновите список пользователей");
        }
    }

    private void reject(String reason) {
        LOG.warn("{}: {}", name, reason);
        send("ERR " + reason);
    }

    boolean send(String line) {
        if (socket.isClosed()) {
            return false;
        }
        if (outgoing.offer(line)) {
            return true;
        }
        LOG.warn("Очередь {} заполнена, закрываем соединение", name);
        close();
        return false;
    }

    private void writeLoop(BufferedWriter output) {
        try {
            while (!socket.isClosed()) {
                Protocol.write(output, outgoing.take());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            if (!socket.isClosed()) {
                LOG.warn("Ошибка отправки {}: {}", name, e.getMessage());
            }
        } finally {
            close();
        }
    }

    void close() {
        try {
            socket.close();
        } catch (IOException e) {
            LOG.error("Ошибка закрытия соединения", e);
        }
    }
}
