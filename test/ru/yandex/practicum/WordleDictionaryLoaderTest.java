package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryLoaderTest {
    private WordleDictionaryLoader loader;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        loader = new WordleDictionaryLoader();
    }

    @Test
    void testLoadValidWords() throws IOException {
        Path tempFile = tempDir.resolve("test_dict.txt");

        try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
            writer.write("слово\n");
            writer.write("второй\n");
            writer.write("третий\n");
            writer.write("четыре\n");
            writer.write("пятка\n");
        }

        WordleDictionary dictionary = loader.readAndReformDiction(tempFile.toString());

        assertFalse(dictionary.getWords().isEmpty());
        assertTrue(dictionary.contains("слово") || dictionary.contains("пятка"));
    }

    @Test
    void testSkipInvalidWords() throws IOException {
        Path tempFile = tempDir.resolve("test_dict.txt");

        try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
            writer.write("слишкомдлинное\n");
            writer.write("кор\n");
            writer.write("word5\n");
            writer.write("hello\n");
            writer.write("  \n");
            writer.write("правильно\n");
            writer.write("слово\n");
            writer.write("море\n");
        }

        WordleDictionary dictionary = loader.readAndReformDiction(tempFile.toString());

        assertEquals(1, dictionary.getWords().size());
        assertTrue(dictionary.contains("слово"));
        assertFalse(dictionary.contains("море"));
    }

    @Test
    void testReplaceLetterYo() throws IOException {
        Path tempFile = tempDir.resolve("test_dict.txt");

        try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {

            writer.write("ёлкий\n");
            writer.write("ёжики\n");
            writer.write("счёт\n");
            writer.write("берёз\n");
            writer.write("актёр\n");
        }

        WordleDictionary dictionary = loader.readAndReformDiction(tempFile.toString());

        assertTrue(dictionary.contains("елкий"));
        assertTrue(dictionary.contains("ежики"));
        assertTrue(dictionary.contains("берез"));
        assertTrue(dictionary.contains("актер"));
        assertFalse(dictionary.contains("ёлкий"));
    }

    @Test
    void testEmptyFile() throws IOException {
        Path tempFile = tempDir.resolve("empty_dict.txt");
        Files.createFile(tempFile);

        WordleDictionary dictionary = loader.readAndReformDiction(tempFile.toString());
        assertTrue(dictionary.getWords().isEmpty());
    }

    @Test
    void testMixedCaseAndSpaces() throws IOException {
        Path tempFile = tempDir.resolve("test_dict.txt");

        try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
            writer.write("  СЛОВО  \n");
            writer.write("  второй  \n");
            writer.write("ТреТий\n");
            writer.write("пЯтКа\n");
        }

        WordleDictionary dictionary = loader.readAndReformDiction(tempFile.toString());

        assertTrue(dictionary.contains("слово"));
        assertFalse(dictionary.contains("второй"));
        assertFalse(dictionary.contains("третий"));
        assertTrue(dictionary.contains("пятка"));
    }

}