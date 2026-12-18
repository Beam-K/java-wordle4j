package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class WordleDictionaryLoader {
    Logger logger;

    public WordleDictionaryLoader(Logger logger) {
        this.logger = logger;
    }

    public WordleDictionary readWordsFromFile(String filename) throws IOException {

        WordleDictionary formattedDictionary = new WordleDictionary(new ArrayList<>(), logger);
        logger.logInfo("Начинаем загрузку словаря из файла: " + filename);
        try (BufferedReader br = new BufferedReader(new FileReader(filename, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {

                formattedDictionary.add(line);
            }
        }
        logger.logInfo("Загрузка завершена. Слов в словаре: " + formattedDictionary.getWords().size());
        return formattedDictionary;
    }
}
