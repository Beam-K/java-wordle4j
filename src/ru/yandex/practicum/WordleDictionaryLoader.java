package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/*
этот класс содержит в себе всю рутину по работе с файлами словарей и с кодировками
    ему нужны методы по загрузке списка слов из файла по имени файла
    на выходе должен быть класс WordleDictionary
 */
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
