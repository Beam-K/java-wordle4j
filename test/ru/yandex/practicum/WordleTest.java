package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;


import static org.junit.jupiter.api.Assertions.*;

class WordleTest {
        private WordleDictionary dictionary;
        private Logger testLogger;
        private WordleGame game;

        @BeforeEach
        void setUp() {
            testLogger = new Logger(new PrintWriter(System.out, true));
            dictionary = new WordleDictionary(new ArrayList<>(), testLogger);

            // Наполняем словарь словами для тестов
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
    }

