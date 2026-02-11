package ru.yandex.practicum.exception;

public class GameException extends RuntimeException {
    public GameException(final String message) {
        super(message);
    }

    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}
