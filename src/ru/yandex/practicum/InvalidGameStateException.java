package ru.yandex.practicum;

public class InvalidGameStateException extends GameException {
    public InvalidGameStateException(String message) {
        super(message);
    }
}
