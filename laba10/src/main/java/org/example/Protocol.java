package org.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.regex.Pattern;

final class Protocol {
    static final int PORT = 5555;
    static final int MAX_TEXT = 2000;
    private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{N}_-]{1,24}");

    static boolean validName(String name) {
        return NAME.matcher(name).matches() && !name.equalsIgnoreCase("ALL");
    }

    static boolean validText(String text) {
        return !text.isBlank() && text.length() <= MAX_TEXT
                && text.chars().noneMatch(Character::isISOControl);
    }

    static String message(String from, String to, String text) {
        return "[" + from + " → " + to + "]: " + text;
    }

    static void write(BufferedWriter output, String line) throws IOException {
        output.write(line);
        output.write('\n');
        output.flush();
    }

    // Ограничиваем размер до получения конца строки от удалённого клиента.
    static String readCommand(BufferedReader input) throws IOException {
        StringBuilder line = new StringBuilder();
        for (int c; (c = input.read()) != -1; ) {
            if (c == '\n') {
                return line.toString();
            }
            if (c == '\r') {
                if (input.read() != '\n') {
                    throw new IOException("Некорректный конец строки");
                }
                return line.toString();
            }
            line.append((char) c);
            if (line.length() > MAX_TEXT + 64) {
                throw new IOException("Слишком длинная команда");
            }
        }
        return null;
    }
}
