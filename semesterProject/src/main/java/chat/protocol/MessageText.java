package chat.protocol;

public final class MessageText {
    private MessageText() {}

    // isBlank() пропускает неразрывные пробелы. Знаки форматирования
    // допустимы внутри текста и составных эмодзи, но сами текста не образуют.
    public static boolean valid(String text, int limit) {
        if (text == null || text.length() > limit) return false;
        if (text.codePoints().anyMatch(c -> Character.isISOControl(c)
                || c == 0x2028 || c == 0x2029)) return false;
        return text.codePoints().anyMatch(c -> !Character.isSpaceChar(c)
                && Character.getType(c) != Character.FORMAT);
    }

    public static String hint(int limit) {
        return "Введите текст от 1 до " + limit + " знаков в одну строку.";
    }
}
