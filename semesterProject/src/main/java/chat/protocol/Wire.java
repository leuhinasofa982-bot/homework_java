package chat.protocol;

import chat.exception.InvalidMessageException;
import com.google.gson.*;
import com.google.gson.stream.*;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public class Wire {
    private static final Gson GSON = new GsonBuilder().setStrictness(Strictness.STRICT).create();
    private final BufferedReader input;
    private final BufferedWriter output;

    public Wire(Socket socket) throws IOException {
        input = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8.newDecoder()));
        output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
    }

    public void write(Packet packet) throws IOException {
        // Gson экранирует переводы строк внутри строковых значений.
        output.write(GSON.toJson(packet));
        output.write('\n');
        output.flush();
    }

    public Packet read() throws IOException {
        // TCP передаёт поток байтов. Границу объекта задаёт LF, а не размер чтения.
        StringBuilder line = new StringBuilder();
        while (true) {
            int c = input.read();
            if (c == -1 && line.isEmpty()) return null;
            if (c == -1 || line.length() > 65536) throw new IOException("Нарушена граница пакета");
            if (c == '\n') return parse(line.toString());
            line.append((char) c);
        }
    }

    public static Packet parse(String line) {
        // Плоский объект. Проверяем типы до преобразования, иначе Gson может
        // автоматически превратить числовой пароль в строку.
        try (JsonReader reader = GSON.newJsonReader(new StringReader(line))) {
            JsonObject fields = new JsonObject();
            reader.beginObject();
            while (reader.hasNext()) {
                String key = reader.nextName();
                if (fields.has(key)) throw invalid();
                if (key.equals("count") && reader.peek() == JsonToken.NUMBER) {
                    fields.addProperty(key, reader.nextInt());
                } else if (reader.peek() == JsonToken.STRING && !key.equals("count")) {
                    String value = reader.nextString();
                    if (!StandardCharsets.UTF_8.newEncoder().canEncode(value)) throw invalid();
                    fields.addProperty(key, value);
                } else throw invalid();
            }
            reader.endObject();
            if (reader.peek() != JsonToken.END_DOCUMENT || !fields.has("type")) throw invalid();
            Type type = Type.valueOf(fields.get("type").getAsString());
            Set<String> expected = switch (type) {
                case LOGIN -> Set.of("type", "username", "password");
                case REGISTER -> Set.of("type", "username", "password", "confirmation");
                case LOGOUT, REGISTERED -> Set.of("type");
                case SEND, ERROR -> Set.of("type", "text");
                case AUTH_OK -> Set.of("type", "username");
                case SYSTEM -> Set.of("type", "text", "time");
                case MESSAGE -> Set.of("type", "username", "text", "time");
                case ONLINE -> Set.of("type", "count");
            };
            if (!expected.equals(fields.keySet())) throw invalid();
            return GSON.fromJson(fields, Packet.class);
        } catch (IOException | IllegalStateException | IllegalArgumentException | JsonParseException e) {
            // Диагностика парсера может содержать ввод пользователя.
            throw invalid();
        }
    }

    private static InvalidMessageException invalid() {
        return new InvalidMessageException("Некорректный JSON или неизвестная команда.");
    }
}
