package chat.protocol;

// Только запросы LOGIN и REGISTER содержат данные для входа.
public record Packet(Type type, String username, String password, String confirmation,
                     String text, String time, Integer count) {
    public static Packet credentials(Type type, String name, String password, String confirmation) {
        return new Packet(type, name, password, confirmation, null, null, null);
    }

    public static Packet command(Type type, String text) {
        return new Packet(type, null, null, null, text, null, null);
    }

    public static Packet event(Type type, String name, String text, String time) {
        return new Packet(type, name, null, null, text, time, null);
    }

    public static Packet online(int count) {
        return new Packet(Type.ONLINE, null, null, null, null, null, count);
    }

    @Override public String toString() {
        return "Packet[" + type + "]";
    }
}
