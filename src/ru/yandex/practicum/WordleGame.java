package ru.yandex.practicum;

import ru.yandex.practicum.exception.GameOverException;
import ru.yandex.practicum.exception.InvalidGameStateException;
import ru.yandex.practicum.exception.NoMoreHintsException;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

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
    private final String answer;
    public static final int STEPS = 6;
    private WordleDictionary dictionary;
    private int stepCounter = 0;
    private List<String> previousWord = new ArrayList<>();
    private List<String> filteredDictionary;

    public WordleGame(String answer, WordleDictionary dictionary) {
        if (answer == null || answer.isEmpty()) {
            throw new InvalidGameStateException("Загаданное слово не может быть пустым");
        }
        if (dictionary == null || dictionary.getWords().isEmpty()) {
            throw new InvalidGameStateException("Словарь не может быть пустым");
        }

        this.answer = answer;
        this.dictionary = dictionary;
        this.filteredDictionary = new ArrayList<>(dictionary.getWords());
        this.filteredDictionary.remove(answer);
    }

    public String processWordEntered(String word) {
        if (stepCounter >= STEPS) {
            throw new GameOverException("Превышено количество шагов");
        }

        previousWord.add(word);
        String result = checkWord(word, answer);
        filteredDictionary = filterDictionary(filteredDictionary, word, result);

        return result;
    }

    public String emptyEnter() throws NoMoreHintsException {
        if (filteredDictionary.isEmpty()) {
            throw new NoMoreHintsException("Нет подсказок");
        }

        Random random = new Random();
        String emptyWordEnter = filteredDictionary.get(random.nextInt(filteredDictionary.size()));

        filteredDictionary.remove(emptyWordEnter);

        return emptyWordEnter;
    }

    public String checkWord(String word, String answer) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < WordleDictionary.WORDLENGTH; i++) {
            char wordChar = word.charAt(i);
            char answerChar = answer.charAt(i);
            if (wordChar == answerChar) {
                result.append("+");
            } else if (answer.indexOf(wordChar) != -1) {
                result.append("^");
            } else {
                result.append("-");
            }
        }

        return result.toString();
    }

    public List<String> filterDictionary(List<String> dictionary, String word, String resultFromCheckWord) {
        Iterator<String> iterator = dictionary.iterator();
        while (iterator.hasNext()) {
            String wordFromDict = iterator.next();
            String check = checkWord(word, wordFromDict);
            if (!check.equals(resultFromCheckWord)) {
                iterator.remove();
            }
        }
        return dictionary;
    }

    public boolean contains(String word) {
        return dictionary.getWords().contains(word);
    }

    public boolean isWordEnter(String word) {
        return word.equals(answer);
    }

    public void incrementStepCounter() {
        stepCounter++;
    }

    public int getStepCounter() {
        return stepCounter;
    }

    public String getAnswer() {
        return answer;
    }

    public WordleDictionary getDictionary() {
        return dictionary;
    }
}