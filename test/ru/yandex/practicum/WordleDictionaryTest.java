package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exception.DictionaryEmptyException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryTest {
    private WordleDictionary dictionary;

    @BeforeEach
    void setUp() {
        dictionary = new WordleDictionary();
    }

    @Test
    void testAddAndContains() {
        dictionary.add("слово");
        assertTrue(dictionary.contains("слово"));
        assertFalse(dictionary.contains("неттакого"));
    }

    @Test
    void testGetWordsReturnsCopy() {
        dictionary.add("слово");
        List<String> words = dictionary.getWords();
        words.add("другое");

        assertTrue(dictionary.contains("слово"));
        assertFalse(dictionary.contains("другое"));
    }

    @Test
    void testRandomWordWithValidDictionary() {
        dictionary.add("слово");
        dictionary.add("второе");
        dictionary.add("третье");

        String randomWord = dictionary.randomWord(dictionary.getWords());
        assertNotNull(randomWord);
        assertTrue(dictionary.contains(randomWord));
    }

    @Test
    void testRandomWordWithEmptyList() {
        assertThrows(DictionaryEmptyException.class, () -> {
            dictionary.randomWord(dictionary.getWords());
        });
    }

    @Test
    void testRandomWordWithNullList() {
        assertThrows(DictionaryEmptyException.class, () -> {
            dictionary.randomWord(null);
        });
    }
}