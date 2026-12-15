package ru.yandex.practicum;

public class InvalidWordLengthException extends IllegalArgumentException {
    public InvalidWordLengthException(String word) {
        super("Слово \"" + word + "\" не соответсвует требуемой длине. Введите корректное слово.");
    }
}
