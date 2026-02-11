package ru.yandex.practicum.exception;

public class InvalidGameStateException extends GameException {
    public InvalidGameStateException(String message) {
        super(message);
    }
}
