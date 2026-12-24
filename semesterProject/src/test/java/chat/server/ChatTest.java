package chat.server;

import chat.dao.UserDao;
import chat.exception.InvalidMessageException;
import chat.protocol.*;
import org.junit.jupiter.api.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import static chat.protocol.Type.*;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(25)
class ChatTest extends ServerFixture {
    private static final String PASS = "Тест_1234";

    class Peer implements Closeable {
        final Socket socket;
        final Wire wire;

        Peer() throws IOException {
            socket = new Socket(config.host(), config.port());
            socket.setSoTimeout(5000);
            wire = new Wire(socket);
        }

        Packet expect(Type type) throws IOException {
            Packet packet = wire.read();
            assertNotNull(packet);
            assertEquals(type, packet.type());
            assertNull(packet.password());
            assertNull(packet.confirmation());
            return packet;
        }

        void register(String user) throws IOException {
            wire.write(Packet.credentials(REGISTER, user, PASS, PASS));
            expect(REGISTERED);
        }

        void login(String user, int total) throws IOException {
            wire.write(Packet.credentials(LOGIN, user, PASS, null));
            assertEquals(user, expect(AUTH_OK).username());
            presence(total, user);
        }

        void presence(int total, String name) throws IOException {
            assertEquals(total, expect(ONLINE).count());
            assertTrue(expect(SYSTEM).text().contains(name));
        }

        public void close() throws IOException {
            socket.close();
        }
    }

    @Test void registrationAndSalt() throws Exception {
        try (Peer p = new Peer()) {
            p.register("Соня");
            p.register("Олег");
            UserDao dao = new UserDao(config.url());
            String hash = dao.find("Соня").orElseThrow().passwordHash();
            assertNotEquals(PASS, hash);
            assertNotEquals(hash, dao.find("Олег").orElseThrow().passwordHash());
            assertTrue(new BCryptPasswordEncoder().matches(PASS, hash));
            p.wire.write(Packet.credentials(REGISTER, "Соня", PASS, PASS));
            assertTrue(p.expect(ERROR).text().contains("занят"));
        }
    }

    @Test void passwordValidation() throws Exception {
        try (Peer p = new Peer()) {
            for (String password : new String[]{"123", "я".repeat(37), "       "}) {
                p.wire.write(Packet.credentials(REGISTER, "Олег", password, password));
                p.expect(ERROR);
            }
            p.wire.write(Packet.credentials(REGISTER, "Олег", PASS, "другой"));
            p.expect(ERROR);
            p.wire.write(Packet.credentials(LOGIN, "Олег", PASS, null));
            p.expect(ERROR);
            p.register("Олег");
            p.wire.write(Packet.credentials(LOGIN, "Олег", "другой", null));
            p.expect(ERROR);
            p.login("Олег", 1);
        }
    }

    @Test void restart() throws Exception {
        try (Peer p = new Peer()) {
            p.register("Софья");
        }
        stop();
        start();
        try (Peer p = new Peer()) {
            p.login("Софья", 1);
        }
    }

    @Test void rejectsReadOnlyDatabaseAtStartup() throws Exception {
        stop();
        var error = assertThrows(java.sql.SQLException.class,
                () -> new UserDao(config.url() + ";ACCESS_MODE_DATA=r"));
        assertTrue(error.getMessage().contains("только для чтения"));
    }

    @Test void broadcastAndDisconnect() throws Exception {
        try (Peer a = new Peer(); Peer b = new Peer(); Peer guest = new Peer()) {
            a.register("Лена");
            a.login("Лена", 1);
            b.register("Анна");
            b.login("Анна", 2);
            a.presence(2, "Анна");
            guest.wire.write(Packet.credentials(LOGIN, "Анна", PASS, null));
            guest.expect(ERROR);
            a.wire.write(Packet.credentials(LOGIN, "Лена", PASS, null));
            a.expect(ERROR);
            a.wire.write(Packet.command(SEND, "Привет, мир! ⚓"));
            Packet sent = a.expect(MESSAGE);
            assertEquals(sent, b.expect(MESSAGE));
            assertEquals("Лена", sent.username());
            assertEquals("Привет, мир! ⚓", sent.text());
            assertTrue(sent.time().matches("\\d\\d:\\d\\d"));
            b.close();
            a.presence(1, "Анна");
            a.wire.write(Packet.command(SEND, "Ещё одно"));
            a.expect(MESSAGE);
            guest.wire.write(Packet.command(SEND, "Нет доступа"));
            guest.expect(ERROR);
        }
    }

    @Test void limitsAndLogout() throws Exception {
        try (Peer a = new Peer(); Peer b = new Peer(); Peer c = new Peer(); Peer extra = new Peer()) {
            assertTrue(extra.expect(ERROR).text().contains("занят"));
            a.register("Лена");
            a.login("Лена", 1);
            b.register("Анна");
            b.login("Анна", 2);
            a.presence(2, "Анна");
            b.wire.write(Packet.command(LOGOUT, null));
            a.presence(1, "Анна");
            assertNull(b.wire.read());
        }
    }

    @Test void invalidPacketsAndRecovery() throws Exception {
        try (Peer p = new Peer()) {
            p.wire.write(Packet.command(SEND, "Привет"));
            p.expect(ERROR);
            for (String bad : new String[]{"{", "null", "[]", "{\"type\":\"BAD\"}",
                    "{\"type\":\"SEND\",\"text\":4}", "{\"type\":\"SEND\",\"text\":\"a\",\"username\":\"admin\"}",
                    "{\"type\":\"LOGIN\",\"type\":\"LOGOUT\"}", "{\"type\":\"LOGOUT\"}{}"}) {
                assertThrows(InvalidMessageException.class, () -> Wire.parse(bad));
                p.socket.getOutputStream().write((bad + "\n").getBytes(StandardCharsets.UTF_8));
                p.expect(ERROR);
            }
            p.register("Соня");
            p.login("Соня", 1);
            for (String bad : new String[]{"", "  ", "два\nслова", "a".repeat(101)}) {
                p.wire.write(Packet.command(SEND, bad));
                p.expect(ERROR);
            }
            p.wire.write(Packet.command(SEND, "a".repeat(100)));
            assertEquals(100, p.expect(MESSAGE).text().length());
        }
    }

    @Test void invisibleTextAndLineSeparators() throws Exception {
        try (Peer p = new Peer()) {
            p.register("Света");
            p.login("Света", 1);
            for (String text : new String[]{"\u00a0", "\u200b", "до\u2028после", "до\u2029после"}) {
                p.wire.write(Packet.command(SEND, text));
                p.expect(ERROR);
            }
            p.wire.write(Packet.command(SEND, "Всё работает"));
            assertEquals("Всё работает", p.expect(MESSAGE).text());
        }
    }

    @Test void simultaneousRegistration() throws Exception {
        try (Peer a = new Peer(); Peer b = new Peer()) {
            Packet request = Packet.credentials(REGISTER, "Мария", PASS, PASS);
            a.wire.write(request);
            b.wire.write(request);
            assertEquals(java.util.Set.of(REGISTERED, ERROR),
                    java.util.Set.of(a.wire.read().type(), b.wire.read().type()));
            a.login("Мария", 1);
        }
    }

    @Test void idleGuestsReleaseSlots() throws Exception {
        stop();
        startWithTimeout(1);
        try (Peer member = new Peer()) {
            member.register("Читатель");
            member.login("Читатель", 1);
            try (Peer idle = new Peer(); Peer other = new Peer()) {
                assertNull(idle.wire.read());
                assertNull(other.wire.read());
            }
            member.wire.write(Packet.command(SEND, "Я здесь"));
            member.expect(MESSAGE);
            try (Peer next = new Peer()) {
                next.register("Новый");
                next.login("Новый", 2);
                member.presence(2, "Новый");
            }
        }
    }

    @Test void logContainsRejectionWithoutCredentials() throws Exception {
        var path = java.nio.file.Path.of(System.getProperty("chat.logDir", "logs"), "errors.log");
        long offset = java.nio.file.Files.size(path);
        String secret = java.util.UUID.randomUUID().toString();
        try (Peer p = new Peer()) {
            p.wire.write(Packet.credentials(LOGIN, "НетТакого", secret, null));
            p.expect(ERROR);
        }
        try (var stream = java.nio.file.Files.newInputStream(path)) {
            stream.skipNBytes(offset);
            String log = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(log.contains("WARN") && log.contains("Неверный логин или пароль"));
            assertFalse(log.contains(secret));
            assertFalse(log.contains(" INFO "));
        }
    }

    @Test void fragmentedAndGroupedJson() throws Exception {
        try (Peer p = new Peer()) {
            p.register("Таня");
            p.login("Таня", 1);
            byte[] data = """
                    {"type":"SEND","text":"Я"}
                    {"type":"SEND","text":"Два"}
                    """.getBytes(StandardCharsets.UTF_8);
            var output = p.socket.getOutputStream();
            int split = 0;
            while (data[split] >= 0) split++;
            output.write(data, 0, split + 1);
            output.write(data, split + 1, data.length - split - 1);
            assertEquals("Я", p.expect(MESSAGE).text());
            assertEquals("Два", p.expect(MESSAGE).text());
        }
    }
}
