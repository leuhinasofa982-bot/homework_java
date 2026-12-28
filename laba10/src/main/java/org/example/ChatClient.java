package org.example;

import java.io.*;
import java.net.Socket;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static java.nio.charset.StandardCharsets.UTF_8;

public final class ChatClient {
    private final BufferedReader keyboard = new BufferedReader(new InputStreamReader(
            System.in, System.console() == null ? UTF_8 : System.console().charset()));
    private final BlockingQueue<String> lists = new ArrayBlockingQueue<>(1);

    public static void main(String[] args) throws IOException {
        new ChatClient().connect(args.length > 1 ? args[1] : "localhost");
    }

    private String readName() throws IOException {
        String name;
        do {
            name = ask("Введите ник (1–24 буквы, цифры, _ или -, кроме ALL):").strip();
        } while (!Protocol.validName(name));

        return name;
    }

    private void connect(String host) throws IOException {
        String name = readName();
        try (Socket socket = new Socket(host, Protocol.PORT)) {
            BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream(), UTF_8));
            BufferedWriter output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), UTF_8));
            Protocol.write(output, "LOGIN " + name);
            String reply = input.readLine();
            if (!"OK".equals(reply)) {
                System.out.println(reply == null ? "Сервер закрыл соединение" : reply);
                return;
            }
            System.out.println("Вы вошли как " + name);
            Thread console = Thread.ofPlatform().daemon().start(() -> menu(socket, output, name));
            try {
                String line;
                while ((line = input.readLine()) != null) {
                    if (line.startsWith("USERS ")) {
                        lists.add(line.substring(6));
                    } else if (line.startsWith("MSG ") || line.startsWith("ERR ")) {
                        System.out.println(line.substring(4));
                    }
                }
            } finally {
                console.interrupt();
                System.out.println("Соединение закрыто");
            }
        }
    }

    private void menu(Socket socket, BufferedWriter output, String name) {
        try {
            while (true) {
                switch (ask("1 — личное, 2 — всем, 0 — выход").strip()) {
                    case "0" -> {
                        Protocol.write(output, "QUIT");
                        return;
                    }
                    case "1" -> {
                        Protocol.write(output, "LIST");
                        List<String> others = Arrays.stream(lists.take().split(" "))
                                .filter(user -> !user.equals(name)).toList();
                        if (others.isEmpty()) {
                            System.out.println("Нет других пользователей");
                            continue;
                        }
                        for (int i = 0; i < others.size(); i++) {
                            System.out.println((i + 1) + ". " + others.get(i));
                        }
                        int choice;
                        try {
                            choice = Integer.parseInt(ask("Номер адресата:").strip());
                        } catch (NumberFormatException e) {
                            choice = 0;
                        }
                        if (choice < 1 || choice > others.size()) {
                            System.out.println("Неверный номер");
                            continue;
                        }
                        compose(output, "PM " + others.get(choice - 1));
                    }
                    case "2" -> compose(output, "ALL");
                    default -> System.out.println("Неизвестная команда");
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            if (!(e instanceof EOFException)) {
                System.err.println("Ошибка ввода или отправки: " + e.getMessage());
            }
            try {
                socket.close();
            } catch (IOException failure) {
                System.err.println(failure.getMessage());
            }
        }
    }

    private void compose(BufferedWriter output, String command) throws IOException {
        String text = ask("Введите сообщение:");
        if (Protocol.validText(text)) {
            Protocol.write(output, command + " " + text);
        } else {
            System.out.println("Введите от 1 до " + Protocol.MAX_TEXT + " символов без управляющих знаков");
        }
    }

    private String ask(String prompt) throws IOException {
        System.out.println(prompt);
        String line = keyboard.readLine();
        if (line == null) {
            throw new EOFException();
        }
        return line;
    }
}
