package ru.yandex.practicum;

import java.util.Collections;
import java.util.List;

public class WordleDictionary {
    static final int WORD_LENGTH = 5;
    private Logger logger;
    private List<String> words;

    public WordleDictionary(List<String> words, Logger logger) {
        this.words = words;
        this.logger = logger;
    }

    public void add(String rawWord) {
        if (rawWord != null && rawWord.length() == WORD_LENGTH) {

            String clearWord = rawWord.toLowerCase().replace("ё", "е").trim();
            words.add(clearWord);
        }
    }

    public String getRandomWord() {
        if (words.isEmpty()) return null;
        int index = (int) (Math.random() * words.size());
        return words.get(index);
    }

    public List<String> getWords() {
        return words;
    }

    public boolean contains(String word) {
        String cleanWord = word.toLowerCase().replace('ё', 'е').trim();
        for (String dictWord : words) {

            if (dictWord.equals(cleanWord)) {
                return true;
            }
        }
        return false;
    }


}
