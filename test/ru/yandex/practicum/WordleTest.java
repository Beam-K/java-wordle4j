package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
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
    void testLoadNonExistentFileThrowsException() {
        WordleDictionaryLoader wdl = new WordleDictionaryLoader(testLogger);

        assertThrows(IOException.class, () -> {
            wdl.readWordsFromFile("non_existent_file_xyz.txt");
        });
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
    void NoStepsTakenOverlyShortWord() {
        game.setAnswerForTest("книга");
        int stepsBefore = game.getCurrentStep();

        try {
            game.makeMove("котя"); //4 буквы -пограничное значение
        } catch (InvalidWordLengthException ignored) {}

        assertEquals(stepsBefore, game.getCurrentStep(),
                "Некорректный ввод не должен увеличивать счетчик шагов");
    }
    @Test
    void StepsTakenNormalWord() {
        game.setAnswerForTest("книга");
        int stepsBefore = game.getCurrentStep();

        try {
            game.makeMove("диван");
        } catch (InvalidWordLengthException ignored) {}

        assertEquals(stepsBefore + 1, game.getCurrentStep(),
                "Корректный ввод должен увеличивать счетчик шагов");
    }

    @Test
    void NoStepsTakenOverlyLongWord() {
        game.setAnswerForTest("книга"); //6 букв -пограничное значение
        int stepsBefore = game.getCurrentStep();

        try {
            game.makeMove("коллаж");
        } catch (InvalidWordLengthException ignored) {}

        assertEquals(stepsBefore, game.getCurrentStep(),
                "Некорректный ввод не должен увеличивать счетчик шагов");
    }
}

