package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class WordleDictionaryLoader {
    Logger logger;

    public WordleDictionaryLoader(Logger logger) {
        this.logger = logger;
    }

    public WordleDictionary readWordsFromFile(String filename) {

        WordleDictionary formattedDictionary = new WordleDictionary(new ArrayList<>(), logger);
        logger.logInfo("Начинаем загрузку словаря из файла: " + filename);
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {

                formattedDictionary.add(line);
            }
        } catch (IOException e) {
            logger.logError(e);
        }
        logger.logInfo("Загрузка завершена. Слов в словаре: " + formattedDictionary.getWords().size());
        return formattedDictionary;
    }
}
