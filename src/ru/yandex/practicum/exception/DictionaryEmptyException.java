package ru.yandex.practicum.exception;

public class DictionaryEmptyException extends RuntimeException {
    public DictionaryEmptyException(String message) {
        super(message);
    }
}
