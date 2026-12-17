package ru.yandex.practicum;

import java.io.IOException;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

import static ru.yandex.practicum.WordleDictionary.WORD_LENGTH;

public class Wordle {

    public static void main(String[] args) {
        // try-with-resources гарантирует закрытие logger и scanner ПОСЛЕ выполнения всего блока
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
                logger.logError(new RuntimeException("Словарь пуст"));
                System.out.println("Словарь пуст.");
                return;
            }

            WordleGame game = new WordleGame(wd, 6, logger);
            game.guessWord();

            boolean playable = true;
            while (playable) {
                String userWord;
                try {
                    userWord = scanner.nextLine();
                } catch (NoSuchElementException e) {
                    logger.logError(e);
                    System.out.println("Ввод завершён пользователем.");
                    break;
                }
                ArrayList<Character> result = null;

                if (userWord.isEmpty()) {
                    String hint = game.getHint();
                    System.out.println("Компьютер подсказывает: " + hint);
                    logger.logInfo("Игрок запросил подсказку.");
                    continue;
                } else if (userWord.length() == WORD_LENGTH) {
                    try {
                        result = game.makeMove(userWord);
                    } catch (InvalidWordLengthException | WordNotFoundInDictionary e) {
                        System.out.println(e.getMessage());
                        logger.logError(e);
                    }
                } else {
                    System.out.println("Введенное слово не подходит по длине");
                    logger.logInfo("Пользователь ввел слово не подходящей длины");
                    continue;
                }

                if (result != null) {
                    String resultString = game.makeResult(result);
                    logger.logInfo("Результат хода: " + resultString);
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
            System.err.println("Не удалось инициализировать системные ресурсы: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
