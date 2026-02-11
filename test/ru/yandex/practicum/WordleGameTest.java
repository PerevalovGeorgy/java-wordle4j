package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exception.GameOverException;
import ru.yandex.practicum.exception.InvalidGameStateException;
import ru.yandex.practicum.exception.NoMoreHintsException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {
    private WordleDictionary dictionary;
    private WordleGame game;

    @BeforeEach
    void setUp() {
        dictionary = new WordleDictionary();
        dictionary.add("столб");
        dictionary.add("столи");
        dictionary.add("стокс");
        dictionary.add("сталь");
        dictionary.add("метро");
        dictionary.add("парта");
    }

    @Test
    void testGameInitialization() {
        game = new WordleGame("столб", dictionary);
        assertEquals(0, game.getStepCounter());
        assertEquals("столб", game.getAnswer());
        assertNotNull(game.getDictionary());
    }

    @Test
    void testGameInitializationWithInvalidAnswer() {
        assertThrows(InvalidGameStateException.class, () -> {
            new WordleGame(null, dictionary);
        });

        assertThrows(InvalidGameStateException.class, () -> {
            new WordleGame("", dictionary);
        });
    }

    @Test
    void testGameInitializationWithInvalidDictionary() {
        WordleDictionary emptyDict = new WordleDictionary();
        assertThrows(InvalidGameStateException.class, () -> {
            new WordleGame("слово", emptyDict);
        });

        assertThrows(InvalidGameStateException.class, () -> {
            new WordleGame("слово", null);
        });
    }

    @Test
    void testCheckWordCorrect() {
        game = new WordleGame("столб", dictionary);
        String result = game.checkWord("столб", "столб");
        assertEquals("+++++", result);
    }

    @Test
    void testCheckWordPartialMatch() {
        game = new WordleGame("столб", dictionary);
        String result = game.checkWord("столи", "столб");
        assertEquals("++++-", result);
    }

    @Test
    void testCheckWordNoMatch() {
        game = new WordleGame("столб", dictionary);
        String result = game.checkWord("метро", "столб");
        assertEquals("--^-^", result);
    }

    @Test
    void testProcessWordEntered() {
        game = new WordleGame("столб", dictionary);
        String result = game.processWordEntered("столи");
        assertEquals("++++-", result);
        assertEquals(0, game.getStepCounter());
    }

    @Test
    void testProcessWordEnteredWinning() {
        game = new WordleGame("столб", dictionary);
        String result = game.processWordEntered("столб");
        assertEquals("+++++", result);
        assertTrue(game.isWordEnter("столб"));
    }

    @Test
    void testProcessWordEnteredExceedSteps() {
        game = new WordleGame("столб", dictionary);

        for (int i = 0; i < WordleGame.STEPS; i++) {
            game.processWordEntered("метро");
            game.incrementStepCounter();
        }

        assertThrows(GameOverException.class, () -> {
            game.processWordEntered("метро");
        });
    }

    @Test
    void testEmptyEnter() {
        game = new WordleGame("столб", dictionary);
        String hint = game.emptyEnter();
        assertNotNull(hint);
        assertTrue(dictionary.contains(hint));
        assertNotEquals("столб", hint);
    }

    @Test
    void testEmptyEnterNoMoreHints() {
        WordleDictionary smallDict = new WordleDictionary();
        smallDict.add("столб");

        game = new WordleGame("столб", smallDict);
        assertThrows(NoMoreHintsException.class, () -> {
            game.emptyEnter();
        });
    }

    @Test
    void testMultipleEmptyEnters() {
        WordleDictionary smallDict = new WordleDictionary();
        smallDict.add("столб");
        smallDict.add("столи");
        smallDict.add("стокс");

        game = new WordleGame("столб", smallDict);

        String hint1 = game.emptyEnter();
        assertNotNull(hint1);
        assertTrue(hint1.equals("столи") || hint1.equals("стокс"));

        String hint2 = game.emptyEnter();
        assertNotNull(hint2);

        assertThrows(NoMoreHintsException.class, () -> {
            game.emptyEnter();
        });
    }

    @Test
    void testFilterDictionary() {
        game = new WordleGame("столб", dictionary);
        List<String> testDict = new ArrayList<>(Arrays.asList("столб", "столи", "стокс", "сталь", "метро"));
        String result = game.checkWord("столи", "столб");

        List<String> filtered = game.filterDictionary(testDict, "столи", result);

        assertTrue(filtered.contains("столб"));
        assertFalse(filtered.contains("стокс"));
        assertFalse(filtered.contains("сталь"));
        assertFalse(filtered.contains("метро"));
    }

    @Test
    void testIncrementStepCounter() {
        game = new WordleGame("столб", dictionary);
        assertEquals(0, game.getStepCounter());
        game.incrementStepCounter();
        assertEquals(1, game.getStepCounter());
    }

    @Test
    void testContainsMethod() {
        game = new WordleGame("столб", dictionary);
        assertTrue(game.contains("столб"));
        assertTrue(game.contains("метро"));
        assertFalse(game.contains("несуществующее"));
    }
}