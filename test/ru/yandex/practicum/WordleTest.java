package ru.yandex.practicum;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exception.GameOverException;
import ru.yandex.practicum.exception.NoMoreHintsException;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {
    private WordleDictionary dictionary;
    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        dictionary = new WordleDictionary();
        dictionary.add("столб");
        dictionary.add("столи");
        dictionary.add("стокс");
        dictionary.add("сталь");
        dictionary.add("метро");
        dictionary.add("парта");
        dictionary.add("ручка");
        dictionary.add("доска");

        outputStream = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outputStream, true));
    }

    @Test
    void testGameWinningScenario() {
        WordleGame game = new WordleGame("столб", dictionary);

        String result1 = game.processWordEntered("столи");
        assertEquals("++++-", result1);
        game.incrementStepCounter();

        String result2 = game.processWordEntered("столб");
        assertEquals("+++++", result2);
        game.incrementStepCounter();

        assertTrue(game.isWordEnter("столб"));
        assertEquals(2, game.getStepCounter());
    }

    @Test
    void testGameLosingScenario() {
        WordleGame game = new WordleGame("столб", dictionary);

        for (int i = 0; i < WordleGame.STEPS; i++) {
            game.processWordEntered("метро");
            game.incrementStepCounter();
        }

        assertEquals(WordleGame.STEPS, game.getStepCounter());
        assertFalse(game.isWordEnter("метро"));

        assertThrows(GameOverException.class, () -> {
            game.processWordEntered("метро");
        });
    }

    @Test
    void testHintMechanism() {
        WordleGame game = new WordleGame("столб", dictionary);

        String hint1 = game.emptyEnter();
        assertNotNull(hint1);
        assertTrue(dictionary.contains(hint1));
        assertNotEquals("столб", hint1);

        String hint2 = game.emptyEnter();
        assertNotNull(hint2);
        assertTrue(dictionary.contains(hint2));

        if (dictionary.getWords().size() > 3) {
            assertNotEquals(hint1, hint2);
        }
    }

    @Test
    void testInputValidationThroughDictionary() {
        WordleGame game = new WordleGame("столб", dictionary);

        assertTrue(game.contains("столб"));
        assertTrue(game.contains("столи"));
        assertTrue(game.contains("метро"));
        assertFalse(game.contains("несуществующееслово"));
        assertFalse(game.contains(""));
        assertFalse(game.contains(null));
    }

    @Test
    void testWithMinimalDictionary() {
        WordleDictionary smallDict = new WordleDictionary();
        smallDict.add("слово");
        smallDict.add("второе");
        smallDict.add("треть");

        WordleGame game = new WordleGame("слово", smallDict);

        String hint = game.emptyEnter();
        assertTrue(hint.equals("второе") || hint.equals("треть"));

        game.emptyEnter();
        assertThrows(NoMoreHintsException.class, () -> {
            game.emptyEnter();
        });
    }

    @Test
    void testFilterDictionaryForTwoWords() {
        WordleGame game = new WordleGame("столб", dictionary);

        String result1 = game.processWordEntered("столи");
        assertEquals("++++-", result1);

        String result2 = game.processWordEntered("стокс");
        assertEquals("+++-^", result2);

    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }
}