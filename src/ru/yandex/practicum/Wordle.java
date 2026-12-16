package ru.yandex.practicum;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

import static ru.yandex.practicum.WordleDictionary.WORD_LENGTH;

public class Wordle {

    public static void main(String[] args) {
        try (Logger logger = new Logger(); Scanner scanner = new Scanner(System.in)) {
            logger.logInfo("Программа запущена");
            WordleDictionaryLoader wdl = new WordleDictionaryLoader(logger);
            WordleDictionary wd;

            try {
                wd = wdl.readWordsFromFile("words_ru.txt");
            } catch (IOException e) {
                logger.logError(e);
                System.out.println("Критическая ошибка: не удалось прочитать файл словаря.");
                return;
            }

            if (wd == null || wd.getWords().isEmpty()) {
                System.out.println("Словарь пуст.");
                return;
            }
            WordleGame game = new WordleGame(wd, 6, logger);

            game.guessWord();

            boolean playable = true;
            while (playable) {

                String userWord = scanner.nextLine();
                ArrayList<Character> result = null;
                if (userWord.isEmpty()) {
                    String hint = game.getHint();
                    System.out.println("Компьютер подсказывает: " + hint);
                    logger.logInfo("Игрок запросил подсказку.");
                    continue;

                } else if (userWord.length() == WORD_LENGTH) {

                    try {
                        result = game.makeMove(userWord);
                    } catch (InvalidWordLengthException invalidWordLengthException) {
                        System.out.println(invalidWordLengthException.getMessage());
                        logger.logError(invalidWordLengthException);
                    } catch (WordNotFoundInDictionary wordNotFoundInDictionary) {
                        System.out.println(wordNotFoundInDictionary.getMessage());
                        logger.logError(wordNotFoundInDictionary);
                    }


                } else {
                    System.out.println("Введенное слово не подходит по длине");
                    logger.logInfo("Пользователь ввел слово не подходящей длины");
                    continue;

                }
                if (result != null) {
                    String resultString = game.makeResult(result);
                    logger.logInfo("В консоль выведется " + resultString);
                    System.out.println(resultString);

                    if (resultString.equals("+++++")) {
                        System.out.println("Поздравляю! Вы угадали слово! Загаданное слово было: " + game.getAnswer());
                        playable = false;
                    } else if (game.getCurrentStep() >= game.getMaxSteps()) {
                        System.out.println("Увы, попытки закончились. Загаданное слово было: " + game.getAnswer());
                        playable = false;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Произошла системная ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
