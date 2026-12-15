package ru.yandex.practicum;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

import static ru.yandex.practicum.WordleDictionary.WORD_LENGTH;


/*
в главном классе нам нужно:
    создать лог-файл (он должен передаваться во все классы)
    создать загрузчик словарей WordleDictionaryLoader
    загрузить словарь WordleDictionary с помощью класса WordleDictionaryLoader
    затем создать игру WordleGame и передать ей словарь
    вызвать игровой метод в котором в цикле опрашивать пользователя и передавать информацию в игру
    вывести состояние игры и конечный результат
 */
public class Wordle {

    public static void main(String[] args) {
        Logger logger = new Logger();                                         //Создали логгер
        Scanner scanner = new Scanner(System.in);
        logger.logInfo("Программа запущена");
        WordleDictionaryLoader wdl = new WordleDictionaryLoader(logger);      // Создали загрузчик словаря
        WordleDictionary wd = wdl.readWordsFromFile("words_ru.txt");  // Прочитали словарь
        WordleGame game = new WordleGame(wd, 6, logger);               //Создали игру

        game.guessWord();                                                      // загадали слово

        boolean playable = true;
        while(playable){

            String userWord = scanner.nextLine();
            ArrayList<Character> result = null;
            if (userWord.isEmpty()) {
                String hint = game.getHint();
                System.out.println("Компьютер подсказывает: " + hint);
                logger.logInfo("Игрок запросил подсказку.");
                continue;

            }else if (userWord.length() == WORD_LENGTH) {

                try {
                    result = game.makeMove(userWord);
                } catch (InvalidWordLengthException invalidWordLengthException) {
                    System.out.println(invalidWordLengthException.getMessage());
                    logger.logError(invalidWordLengthException);
                } catch (WordNotFoundInDictionary wordNotFoundInDictionary) {
                    System.out.println(wordNotFoundInDictionary.getMessage());
                    logger.logError(wordNotFoundInDictionary);
                }


            }else {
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

        logger.close();
    }

}
