package ru.yandex.practicum.exception;

public class InvalidWordLengthException extends GameException {
    public InvalidWordLengthException(String message) {
        super(message);
    }
}