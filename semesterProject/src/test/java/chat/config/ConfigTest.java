package chat.config;

import chat.exception.ConfigurationException;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

class ConfigTest {
    private Config load(String override) {
        String text = """
                server.host=localhost
                server.port=8080
                database.url=jdbc:h2:file:./данные/чат
                server.maxClients=4
                message.maxLength=80
                server.loginTimeoutSeconds=15
                """ + override;
        return Config.read(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    @Test void utf8AndPackagedSettings() {
        assertEquals("jdbc:h2:file:./данные/чат", load("").url());
        assertTrue(Config.load().port() > 0);
    }

    @Test void rejectsBadSettings() {
        for (String line : new String[]{"server.host=", "server.port=0", "server.port=65536",
                "server.port=abc", "database.url=jdbc:h2:mem:test", "server.maxClients=-1",
                "message.maxLength=8001", "server.loginTimeoutSeconds=0"}) {
            assertThrows(ConfigurationException.class, () -> load(line), line);
        }
        assertThrows(ConfigurationException.class, () -> Config.read(null));
    }
}
