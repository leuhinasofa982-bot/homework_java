package chat.config;

import chat.exception.ConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public record Config(String host, int port, String url, int maxClients, int maxLength, int loginTimeoutSeconds) {
    public static Config load() {
        return read(Config.class.getResourceAsStream("/application.properties"));
    }

    static Config read(InputStream source) {
        Properties p = new Properties();
        try (var stream = source) {
            if (stream == null) throw new IOException("Нет application.properties");
            p.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
            String host = p.getProperty("server.host", "").strip();
            String url = p.getProperty("database.url", "").strip();
            if (!host.matches("[a-zA-Z0-9.:-]+") || !url.matches("jdbc:h2:file:[^;]+")
                    || url.substring("jdbc:h2:file:".length()).isBlank()) {
                throw new IllegalArgumentException("Проверьте адрес и путь к H2");
            }
            return new Config(host, number(p, "server.port", 65535), url,
                    number(p, "server.maxClients", 10000), number(p, "message.maxLength", 8000),
                    number(p, "server.loginTimeoutSeconds", 3600));
        } catch (IOException | IllegalArgumentException e) {
            throw new ConfigurationException("Ошибка в application.properties", e);
        }
    }

    private static int number(Properties p, String key, int max) {
        int value;
        try {
            value = Integer.parseInt(p.getProperty(key, "").strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ожидалось целое число в " + key, e);
        }
        if (value < 1 || value > max) throw new IllegalArgumentException(key);
        return value;
    }
}
