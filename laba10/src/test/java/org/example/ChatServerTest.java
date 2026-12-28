package org.example;

import org.junit.jupiter.api.*;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class ChatServerTest {
    private ChatServer server;
    private FutureTask<Void> serving;
    private final List<Socket> sockets = new ArrayList<>();

    @BeforeEach
    void start() throws IOException {
        server = new ChatServer(0);
        serving = new FutureTask<>(() -> {
            server.serve();
            return null;
        });
        Thread.startVirtualThread(serving);
    }

    @AfterEach
    void stop() throws Exception {
        server.close();
        for (Socket socket : sockets) {
            socket.close();
        }
        serving.get(3, TimeUnit.SECONDS);
    }

    private class Peer {
        final Socket socket;
        final BufferedReader input;
        final PrintWriter output;

        Peer(String name) throws IOException {
            socket = new Socket("localhost", server.port());
            sockets.add(socket);
            socket.setSoTimeout(3000);
            input = new BufferedReader(new InputStreamReader(socket.getInputStream(), UTF_8));
            output = new PrintWriter(socket.getOutputStream(), true, UTF_8);
            output.println("LOGIN " + name);
        }

        String request(String command) throws IOException {
            output.println(command);
            return input.readLine();
        }

        void expect(String line) throws IOException {
            assertEquals(line, input.readLine());
        }
    }

    private Peer login(String name) throws IOException {
        Peer peer = new Peer(name);
        peer.expect("OK");
        return peer;
    }

    @Test
    void invalidInputAndDuplicate() throws IOException {
        Peer a = login("Анна");
        for (String name : List.of("", " ", "ALL", "Анна", "анна", "два слова")) {
            assertTrue(new Peer(name).input.readLine().startsWith("ERR "));
        }
        assertTrue(a.request("BAD").startsWith("ERR "));
        assertTrue(a.request("ALL  ").startsWith("ERR "));
        assertEquals("USERS Анна", a.request("LIST"));
    }

    @Test
    void privateThenBroadcast() throws IOException {
        Peer a = login("Анна");
        Peer b = login("Борис");
        Peer c = login("Вера");
        assertEquals("USERS Анна Борис Вера", a.request("LIST"));
        a.output.println("PM Борис Привет, мир!");
        b.expect("MSG [Анна → Борис]: Привет, мир!");
        // Следующим кадром у отправителя и третьего клиента обязан быть общий текст.
        a.output.println("ALL Всем привет!");
        for (Peer peer : List.of(a, b, c)) {
            peer.expect("MSG [Анна → ALL]: Всем привет!");
        }
    }

    @Test
    void quitResetAndReusedName() throws Exception {
        Peer a = login("Анна");
        Peer b = login("Борис");
        assertEquals("USERS Анна Борис", a.request("LIST"));
        assertNull(b.request("QUIT"));
        assertTrue(a.request("PM Борис поздно").startsWith("ERR "));
        Peer replacement = login("Борис");
        assertTrue(a.request("PM Борис секрет").startsWith("ERR "));
        assertEquals("USERS Анна Борис", replacement.request("LIST"));
        replacement.socket.setSoLinger(true, 0);
        replacement.socket.close();
        long limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (!a.request("LIST").equals("USERS Анна")) {
            assertTrue(System.nanoTime() < limit);
            Thread.sleep(10);
        }
        assertEquals("MSG [Анна → ALL]: здесь", a.request("ALL здесь"));
    }

    @Test
    void pendingLoginDoesNotBlockOthers() throws IOException {
        try (Socket pending = new Socket("localhost", server.port())) {
            pending.getOutputStream().write("LOGIN ".getBytes(UTF_8));
            Peer a = login("Анна");
            assertEquals("USERS Анна", a.request("LIST"));
            assertEquals("MSG [Анна → ALL]: тест", a.request("ALL тест"));
        }
    }

    @Test
    void concurrentBroadcasts() throws Exception {
        Peer a = login("А");
        Peer b = login("Б");
        Peer c = login("В");
        CyclicBarrier start = new CyclicBarrier(2);
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Void>> tasks = new ArrayList<>();
            for (Peer peer : List.of(a, b)) {
                tasks.add(pool.submit(() -> {
                    start.await();
                    for (int i = 0; i < 20; i++) {
                        peer.output.println("ALL " + i);
                    }
                    return null;
                }));
            }
            for (Future<Void> task : tasks) {
                task.get();
            }
        }
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            expected.add("MSG [А → ALL]: " + i);
            expected.add("MSG [Б → ALL]: " + i);
        }
        for (Peer peer : List.of(a, b, c)) {
            List<String> actual = new ArrayList<>();
            for (int i = 0; i < expected.size(); i++) {
                actual.add(peer.input.readLine());
            }
            assertEquals(expected.stream().sorted().toList(), actual.stream().sorted().toList());
        }
    }
}
