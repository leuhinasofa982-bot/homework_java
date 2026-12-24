package chat.service;

import chat.dao.UserDao;
import chat.exception.AuthenticationException;
import chat.model.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

public class AuthService {
    private final UserDao users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserDao users) {
        this.users = users;
    }

    private void validate(String name, String password) {
        if (name == null || !name.matches("[а-яА-ЯёЁa-zA-Z0-9_-]{3,24}")) {
            throw new AuthenticationException("Логин от 3 до 24 знаков. Используйте буквы, цифры, _ или -.");
        }
        // Ограничение BCrypt измеряется в байтах. Буква кириллицы занимает два байта.
        if (password == null || password.isBlank() || password.codePointCount(0, password.length()) < 6
                || password.getBytes(StandardCharsets.UTF_8).length > 72
                || password.chars().anyMatch(Character::isISOControl)) {
            throw new AuthenticationException("Пароль от 6 символов до 72 байт UTF-8, без управляющих знаков.");
        }
    }

    public void register(String name, String password, String confirmation) throws SQLException {
        validate(name, password);
        if (!password.equals(confirmation)) throw new AuthenticationException("Пароли не совпадают.");
        // encode сам выбирает случайную соль и включает её в результат.
        users.insert(new User(name, encoder.encode(password)));
    }

    public void login(String name, String password) throws SQLException {
        validate(name, password);
        var user = users.find(name);
        if (user.isEmpty() || !encoder.matches(password, user.get().passwordHash())) {
            throw new AuthenticationException("Неверный логин или пароль.");
        }
    }
}
