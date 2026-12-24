package chat.server;

import chat.exception.AuthenticationException;
import chat.exception.InvalidMessageException;
import chat.protocol.Packet;
import chat.protocol.MessageText;
import org.slf4j.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import static chat.protocol.Type.*;

final class Room {
    private static final Logger log = LoggerFactory.getLogger(Room.class);
    private final Map<String, Session> online = new HashMap<>();
    private final int maxLength;

    Room(int maxLength) {
        this.maxLength = maxLength;
    }

    // Один монитор защищает и карту, и порядок рассылки. Под ним пакеты
    // только ставятся в очереди, сама запись в сокеты идёт в других потоках.
    synchronized void join(String name, Session session) {
        if (online.putIfAbsent(name, session) != null) {
            throw new AuthenticationException("Этот пользователь уже в чате.");
        }
        session.send(Packet.event(AUTH_OK, name, null, null));
        log.info("Успешный вход {}", name);
        presence(name + " теперь в чате");
    }

    synchronized void leave(String name, Session session) {
        if (online.remove(name, session)) {
            log.info("Выход {}", name);
            presence(name + " покидает чат");
        }
    }

    private void presence(String text) {
        broadcast(Packet.online(online.size()));
        broadcast(Packet.event(SYSTEM, null, text, time()));
    }

    synchronized void post(String name, String text) {
        if (!MessageText.valid(text, maxLength)) {
            throw new InvalidMessageException(MessageText.hint(maxLength));
        }
        broadcast(Packet.event(MESSAGE, name, text.strip(), time()));
        log.info("{} отправляет сообщение", name);
    }

    private void broadcast(Packet packet) {
        for (Session session : online.values()) session.send(packet);
    }

    private String time() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
    }
}
