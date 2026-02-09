package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/*
этот класс содержит в себе всю рутину по работе с файлами словарей и с кодировками
    ему нужны методы по загрузке списка слов из файла по имени файла
    на выходе должен быть класс WordleDictionary
 */
public class WordleDictionaryLoader {

    public WordleDictionary readAndReformDiction() throws DictionaryLoadingException {
        return readAndReformDiction("words_ru.txt");
    }

    public WordleDictionary readAndReformDiction(String filePath) throws DictionaryLoadingException  {
        WordleDictionary wordsList = new WordleDictionary();

        try {
            wordsList = loadDictionaryFromFile(filePath);
        } catch (FileNotFoundException e) {
            throw new DictionaryLoadingException("Файл словаря не найден: " + filePath, e);
        } catch (IOException e) {
            throw new DictionaryLoadingException("Ошибка при чтении файла словаря: " + filePath, e);
        }

        return wordsList;
    }

    private WordleDictionary loadDictionaryFromFile(String filePath) throws IOException {
        WordleDictionary wordsList = new WordleDictionary();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim()
                        .replaceAll("\\s", "")
                        .toLowerCase()
                        .replace("ё", "е");

                if (!line.isBlank() && line.length() == 5 && line.matches("^[а-я]+$")) {
                    wordsList.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла: " + filePath);
        }
        return wordsList;
    }

}
