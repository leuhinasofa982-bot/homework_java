package org.example;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public final class Main {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        try {
            switch (args.length == 0 ? "" : args[0]) {
                case "server" -> ChatServer.main(args);
                case "client" -> ChatClient.main(args);
                default -> System.out.println("Запуск: java -jar chat.jar server | client [хост]");
            }
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());
            System.exit(1);
        }
    }
}
