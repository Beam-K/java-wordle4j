package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {
    private WordleDictionary dictionary;
    private Logger testLogger;
    private WordleGame game;

    @BeforeEach
    void setUp() {
        testLogger = new Logger(new PrintWriter(System.out, true));
        dictionary = new WordleDictionary(new ArrayList<>(), testLogger);

        dictionary.add("диван");
        dictionary.add("арбуз");
        dictionary.add("книга");
        dictionary.add("поезд");
        dictionary.add("яхонт");
        dictionary.add("ездок");
        dictionary.add("багет");
        dictionary.add("касса");
        game = new WordleGame(dictionary, 6, testLogger);
    }

    @Test
    void testExactMatch() {
        game.setAnswerForTest("диван");
        String result = game.makeResult(game.makeMove("диван"));
        assertEquals("+++++", result, "Все буквы должны быть зелеными");
    }

    @Test
    void testNoMatches() {
        game.setAnswerForTest("яхонт");
        String result = game.makeResult(game.makeMove("арбуз"));
        assertEquals("-----", result, "Все буквы должны быть серыми");
    }

    @Test
    void testWrongPosition() {
        game.setAnswerForTest("поезд");
        // ЕЗДОК: Е(есть, не там), З(есть, не там), Д(есть, не там), О(есть, не там), К(нет)
        // Ожидаем: ^^^^-
        String result = game.makeResult(game.makeMove("ездок"));
        assertTrue(result.startsWith("^^^^-"), "Буквы должны быть желтыми");
    }

    @Test
    void testMixedResult() {
        game.setAnswerForTest("книга");
        // диван: д(-), и(^), в(-), а(^), н(^) -> -^-^^
        String result = game.makeResult(game.makeMove("диван"));
        assertEquals("-", result.substring(0, 1));
        assertEquals("-", result.substring(2, 3));
    }

    @Test
    void testInvalidLengthException() {
        game.setAnswerForTest("яхонт");
        assertThrows(InvalidWordLengthException.class, () -> {
            game.makeMove("онт");
        });
    }

    @Test
    void testWordNotFoundException() {
        game.setAnswerForTest("поезд");
        assertThrows(WordNotFoundInDictionary.class, () -> {
            game.makeMove("жираф"); // Жирафа нет в нашем тестовом словаре
        });
    }

    @Test
    void testStepCounter() {
        game.setAnswerForTest("арбуз");
        game.makeMove("багет");
        assertEquals(1, game.getCurrentStep(), "После первого хода счетчик должен быть 1");

        game.makeMove("диван");
        assertEquals(2, game.getCurrentStep(), "После второго хода счетчик должен быть 2");
    }

    @Test
    void testNormalizationYoAndCase() {
        dictionary.add("ЁМЕЛЯ");
        assertTrue(dictionary.contains("ЕМЕЛЯ"), "Должен находить слово в верхнем регистре");
        assertTrue(dictionary.contains("ёмеля"), "Должен находить слово с буквой ё");
        assertTrue(dictionary.contains("емеля"), "Должен находить слово в нижнем регистре без ё");
    }

    @Test
    void testEmptyDictionaryAfterLoad() {
        WordleDictionary emptyDict = new WordleDictionary(new ArrayList<>(), testLogger);
        assertTrue(emptyDict.getWords().isEmpty());
    }

    @Test
    void testEmptyDictionary() throws IOException {
        WordleDictionaryLoader wdl = new WordleDictionaryLoader(testLogger);
        WordleDictionary emptyDict = wdl.readWordsFromFile("words_ru_empty.txt");
        assertTrue(emptyDict.getWords().isEmpty());
    }

    @Test
    void testLoadUtf8FileWithNormalizationAndFiltering() throws IOException {
        WordleDictionaryLoader wdl = new WordleDictionaryLoader(testLogger);
        WordleDictionary dict = wdl.readWordsFromFile("test_dict_utf8.txt");

        List<String> words = dict.getWords();
        System.out.println(words);
        assertEquals(5, words.size(), "Должны остаться только 5-буквенные слова");

        assertTrue(words.contains("книга"), "Слово должно быть в нижнем регистре");
        assertTrue(words.contains("арбуз"), "Слово должно быть в нижнем регистре");

        assertTrue(words.contains("ежики"), "Буква ё должна быть заменена на е");
        assertFalse(words.contains("ёжики"), "Слово с ё не должно сохраняться");

        assertFalse(words.contains("кот"), "Слово из 3 букв не должно попасть в словарь");
    }

    @Test
    void testHintFiltersOutGreyLetters() {
        game.setAnswerForTest("книга");
        game.makeMove("диван");

        String hint = game.getHint();
        assertFalse(hint.contains("д"), "Подсказка не должна содержать исключенные буквы");
    }

    @Test
    void testHintsDoNotRepeat() {
        game.setAnswerForTest("книга");
        String hint1 = game.getHint();
        String hint2 = game.getHint();

        assertNotEquals(hint1, hint2, "Повторный запрос подсказки должен вернуть другое слово");
    }

    @Test
    void testNoStepsTakenOnOverlyShortWord() {
        game.setAnswerForTest("книга");
        int stepsBefore = game.getCurrentStep();

        try {
            game.makeMove("котя"); //4 буквы -пограничное значение
        } catch (InvalidWordLengthException ignored) {
        }

        assertEquals(stepsBefore, game.getCurrentStep(), "Некорректный ввод не должен увеличивать счетчик шагов");
    }

    @Test
    void StepsTakenNormalWord() {
        game.setAnswerForTest("книга");
        int stepsBefore = game.getCurrentStep();

        try {
            game.makeMove("диван");
        } catch (InvalidWordLengthException ignored) {
        }

        assertEquals(stepsBefore + 1, game.getCurrentStep(), "Корректный ввод должен увеличивать счетчик шагов");
    }

    @Test
    void NoStepsTakenOverlyLongWord() {
        game.setAnswerForTest("книга"); //6 букв -пограничное значение
        int stepsBefore = game.getCurrentStep();

        try {
            game.makeMove("коллаж");
        } catch (InvalidWordLengthException ignored) {
        }
        assertEquals(stepsBefore, game.getCurrentStep(), "Некорректный ввод не должен увеличивать счетчик шагов");
    }
    @Test
    void testDuplicateLetterWithExactMatch() {
        game.setAnswerForTest("маска");
        String result = game.makeResult(game.makeMove("касса"));
        assertEquals("^++-+", result, "Единственная 'С' в ответе должна дать только один '+', остальные - '-'");
    }
}

