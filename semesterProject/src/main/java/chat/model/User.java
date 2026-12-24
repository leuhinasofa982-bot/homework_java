package chat.model;

// Модель остаётся на сервере и никогда не сериализуется для клиента.
public record User(String username, String passwordHash) {
    @Override public String toString() {
        return username;
    }
}
