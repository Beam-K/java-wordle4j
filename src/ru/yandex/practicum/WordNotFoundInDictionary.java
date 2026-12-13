package ru.yandex.practicum;

public class WordNotFoundInDictionary extends IllegalArgumentException  {
    public WordNotFoundInDictionary(String word) {
        super("Слово \"" + word + "\" отсутствует в словаре. Введите корректное слово.");
    }
}
