package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public final class ChatServer implements AutoCloseable {
    private static final Logger LOG = LoggerFactory.getLogger(ChatServer.class);
    private final ServerSocket listener;
    private final Set<ClientHandler> connections = new HashSet<>();
    private final Map<String, ClientHandler> users = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    ChatServer(int port) throws IOException {
        listener = new ServerSocket(port);
    }

    int port() {
        return listener.getLocalPort();
    }

    public static void main(String[] args) throws IOException {
        try (ChatServer server = new ChatServer(Protocol.PORT)) {
            Runtime.getRuntime().addShutdownHook(new Thread(server::close));
            server.serve();
        } catch (IOException e) {
            LOG.error("Ошибка сервера", e);
            throw e;
        }
    }

    void serve() throws IOException {
        LOG.info("Сервер слушает порт {}", port());
        while (!listener.isClosed()) {
            try {
                Socket socket = listener.accept();
                synchronized (this) {
                    if (listener.isClosed()) {
                        socket.close();
                        return;
                    }
                    ClientHandler handler = new ClientHandler(this, socket);
                    connections.add(handler);
                    Thread.startVirtualThread(handler);
                }
            } catch (SocketException e) {
                if (!listener.isClosed()) {
                    throw e;
                }
            }
        }
    }

    synchronized boolean register(ClientHandler client) {
        if (users.putIfAbsent(client.name(), client) != null) {
            return false;
        }
        client.send("OK");
        LOG.info("Подключён {}", client.name());
        return true;
    }

    synchronized void remove(ClientHandler client) {
        connections.remove(client);
        if (client.name() != null && users.remove(client.name(), client)) {
            LOG.info("Отключён {}", client.name());
        }
    }

    synchronized Map<String, Long> listUsers() {
        Map<String, Long> snapshot = new TreeMap<>();
        users.forEach((name, client) -> snapshot.put(name, client.session()));
        return snapshot;
    }

    // Под блокировкой только ставим сообщения в очереди. Записью в TCP занимается другой поток.
    synchronized void broadcast(String message) {
        for (ClientHandler client : users.values()) {
            client.send("MSG " + message);
        }
    }

    synchronized boolean deliver(String name, Long session, String message) {
        ClientHandler recipient = users.get(name);
        return recipient != null && session != null && recipient.session() == session
                && recipient.send("MSG " + message);
    }

    @Override
    public synchronized void close() {
        try {
            listener.close();
        } catch (IOException e) {
            LOG.error("Ошибка закрытия сервера", e);
        }
        connections.forEach(ClientHandler::close);
    }
}
