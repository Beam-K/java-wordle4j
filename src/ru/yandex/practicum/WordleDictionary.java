package ru.yandex.practicum;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/*
    этот класс содержит в себе список слов List<String>
    его методы похожи на методы списка, но учитывают особенности игры
    также этот класс может содержать рутинные функции по сравнению слов, букв и т.д.
 */
public class WordleDictionary {
    static final int WORD_LENGTH = 5;
    Logger logger = new Logger();
    private List<String> words;

    public WordleDictionary(List<String> words) {
        this.words = words;
    }

    public void add(String rawWord){
        if (rawWord != null && rawWord.length() == WORD_LENGTH){

            String clearWord = rawWord.toLowerCase().replace("ё", "е").trim();
            words.add(clearWord);
        }
    }

    public String getRandomWord() {
        if (words.isEmpty()) return null;
        int index = (int) (Math.random() * words.size());
        return words.get(index);
    }

    public List<String> getWords (){
        return words;
    }


}
