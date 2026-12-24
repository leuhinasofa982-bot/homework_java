package chat.server;

import chat.config.Config;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.concurrent.*;

abstract class ServerFixture {
    @TempDir Path temp;
    Config config;
    ChatServer server;
    private FutureTask<Void> loop;

    @BeforeEach void start() throws Exception {
        startWithTimeout(60);
    }

    void startWithTimeout(int seconds) throws Exception {
        String url = "jdbc:h2:file:" + temp.resolve("test");
        server = new ChatServer(new Config("localhost", 0, url, 3, 100, seconds));
        config = new Config("localhost", server.port(), url, 3, 100, seconds);
        loop = new FutureTask<>(() -> { server.serve(); return null; });
        Thread.startVirtualThread(loop);
    }

    @AfterEach void stop() throws Exception {
        server.close();
        loop.get(5, TimeUnit.SECONDS);
    }
}
