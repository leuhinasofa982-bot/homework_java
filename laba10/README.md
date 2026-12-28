# Лабораторная работа № 10. Многопользовательский TCP-чат

Леухина Софья  
КБ-251

## Сборка проекта
```bash
mvn clean package
```

## Запуск сервера
```bash
java -jar target/chat.jar server
```

## Запуск клиента
```bash
java -jar target/chat.jar client
```

## Логирование
Логирование реализовано с помощью SLF4J и Logback.
- `logs/chat.log` — сообщения, подключения и отключения пользователей.
- `logs/errors.log` — предупреждения и ошибки.

## Тестирование
```bash
mvn test
```