package ru.yandex.practicum;

import java.util.*;

/*
в этом классе хранится словарь и состояние игры
    текущий шаг
    всё что пользователь вводил
    правильный ответ

в этом классе нужны методы, которые
    проанализируют совпадение слова с ответом
    предложат слово-подсказку с учётом всего, что вводил пользователь ранее

не забудьте про специальные типы исключений для игровых и неигровых ошибок
 */
public class WordleGame {
    private Logger logger;
    private String answer;
    private int maxSteps;
    private int currentStep = 0;
    private WordleDictionary dictionary;
    Map <String, ArrayList<Character>> history = new LinkedHashMap<>();

    public WordleGame(WordleDictionary dictionary, int steps, Logger logger) {
        this.maxSteps = steps;
        this.currentStep = 0;
        this.dictionary = dictionary;
        this.logger = logger;
    }

    public void guessWord() {
        answer = dictionary.getRandomWord(); //загадали слово
        logger.logInfo("Загадали слово: " + answer);
    }

    public ArrayList<Character> makeMove(String userWord) throws InvalidWordLengthException, WordNotFoundInDictionary  {
        String normalizedWord = userWord.toLowerCase().replace('ё', 'е').trim();

        if (normalizedWord.length() != WordleDictionary.WORD_LENGTH) {
            throw new InvalidWordLengthException(userWord);
        }
        if (!dictionary.contains(normalizedWord)) {
            throw new WordNotFoundInDictionary(userWord);
        }
        currentStep++;
        ArrayList<Character> result = new ArrayList<>();

        for (int i = 0; i < normalizedWord.length(); i++) {
            if (normalizedWord.charAt(i) == answer.charAt(i)) {
                result.add('+'); // буква присутствует в ответе и стоит на своем месте
            } else {
                boolean charIsLost = true;
                for (int j = 0; j < normalizedWord.length(); j++){
                    if(normalizedWord.charAt(i) == answer.charAt(j)){
                        charIsLost = false;
                        break;
                    }else {
                        charIsLost = true;
                    }
                }
                if(charIsLost){
                    result.add('-'); // буква отсутствует в ответе
                } else {
                    result.add('^'); //буква присутствует в ответе, но стоит не на своем месте
                }
            }
        }
        history.put(normalizedWord, result);
        return result;
    }
    public String makeResult(ArrayList<Character> result) {
        StringBuilder formattedResult = new StringBuilder();
        for(char c : result){
            formattedResult.append(c);
        }
        return formattedResult.toString();
    }

    public String getHint() {
        List<String> allWords = dictionary.getWords();

        for (String word : allWords) {
            if (isCandidateValid(word)) {
                return word;
            }
        }
        if (currentStep < maxSteps) {
            logger.logError(new RuntimeException("Критическая ошибка алгоритма подсказок: список кандидатов пуст, но игра не завершена."));
        }
        return "Подсказок больше нет :(";
    }

    private boolean isCandidateValid(String candidate) {

        for (Map.Entry<String, ArrayList<Character>> entry : history.entrySet()) {
            String guessedWord = entry.getKey();
            ArrayList<Character> result = entry.getValue();


            for (int i = 0; i < 5; i++) {
                char candidateChar = candidate.charAt(i);
                char status = result.get(i);
                char guessChar = guessedWord.charAt(i);

                if (status == '-') {

                    if (guessedWord.indexOf(candidateChar) != -1) {
                        return false;
                    }
                } else if (status == '+') {

                    if (candidateChar != guessChar) {
                        return false;
                    }
                } else if (status == '^') {

                    if (candidateChar == guessChar) {
                        return false;
                    }
                    if (guessedWord.indexOf(candidateChar) == -1) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public int getCurrentStep() { return currentStep; }
    public int getMaxSteps(){return maxSteps;}
    public String getAnswer() { return answer; }

    // только для тестов!
    public void setAnswerForTest(String answer) {
        this.answer = answer;
    }
}

