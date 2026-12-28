package exceptions;

public class FileReadException extends Exception { //проверяемое исключение
    public FileReadException(String message) {
        super(message);
    }

    public FileReadException(String message, Throwable cause) {super(message, cause);}
}
