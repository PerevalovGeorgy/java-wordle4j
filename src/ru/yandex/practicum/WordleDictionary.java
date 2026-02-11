package ru.yandex.practicum;

import ru.yandex.practicum.exception.DictionaryEmptyException;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/*
этот класс содержит в себе список слов List<String>
    его методы похожи на методы списка, но учитывают особенности игры
    также этот класс может содержать рутинные функции по сравнению слов, букв и т.д.
 */
public class WordleDictionary {
    private List<String> words;
    public static final int WORDLENGTH = 6;

    public WordleDictionary() {
        this.words = new ArrayList<>();
    }

    public List<String> getWords() {
        return new ArrayList<>(words);
    }


    public void add(String word) {
        this.words.add(word);
    }

    public boolean contains(String word) {
        return words.contains(word);
    }

    public String randomWord(List<String> wordList) {
        if (wordList == null || wordList.isEmpty()) {
            throw new DictionaryEmptyException("Список слов пуст");
        }
        Random random = new Random();
        return wordList.get(random.nextInt(wordList.size()));
    }

    public static String normalize(String string) {
        string = string.trim()
                .replaceAll("\\s", "")
                .toLowerCase()
                .replace("ё", "е");
        return string;
    }
}
