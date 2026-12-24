package chat.server;

import chat.config.Config;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.sql.SQLException;

public class ServerMain {
    public static void main(String[] args) {
        try (ChatServer server = new ChatServer(Config.load())) {
            Runtime.getRuntime().addShutdownHook(new Thread(server::close));
            server.serve();
        } catch (IOException | SQLException | RuntimeException e) {
            LoggerFactory.getLogger(ServerMain.class).error("Не удалось запустить или продолжить работу сервера", e);
            throw new IllegalStateException("Сервер остановлен. Проверьте logs/errors.log", e);
        }
    }
}
