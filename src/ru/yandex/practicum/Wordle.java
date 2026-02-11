package ru.yandex.practicum;

import ru.yandex.practicum.exception.*;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/*
в главном классе нам нужно:
    создать лог-файл (он должен передаваться во все классы)+
    создать загрузчик словарей WordleDictionaryLoader+
    загрузить словарь WordleDictionary с помощью класса WordleDictionaryLoader+
    затем создать игру WordleGame и передать ей словарь+
    вызвать игровой метод в котором в цикле опрашивать пользователя и передавать информацию в игру
    вывести состояние игры и конечный результат
 */
public class Wordle {

    public static void main(String[] args) {
        try (PrintWriter logFile = new PrintWriter(new FileWriter("application.log", true), true)) {

            logFile.println("--- Сессия логирования началась ---");

            LogFileWriter writeLog = new LogFileWriter(logFile);
            writeLog.doWork();

            WordleDictionaryLoader loader = new WordleDictionaryLoader();
            WordleDictionary dictionary = loader.readAndReformDiction();

            if (dictionary.getWords().isEmpty()) {
                throw new DictionaryEmptyException("Словарь пуст. Играть не с чем");
            }

            String randomWord = dictionary.randomWord(dictionary.getWords());
            WordleGame game = new WordleGame(randomWord, dictionary);

            logFile.println("Загаданное слово: " + randomWord);

            playGame(game, logFile);
            writeLog.endWork();
            logFile.println("--- Сессия логирования завершена ---");

        } catch (IOException e) {
            System.out.println("Ошибка работы с файлом: " + e.getMessage());
        } catch (DictionaryEmptyException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.out.println("Неизвестная ошибка: " + e.getMessage());
        }
    }

    private static void playGame(WordleGame game, PrintWriter logFile) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        boolean gameWon = false;

        System.out.println("Угадайте слово из 5 букв за 6 шагов");
        System.out.println("Нажмите Enter без ввода слова для автоматической подсказки");

        while (game.getStepCounter() < WordleGame.STEPS && !gameWon) {
            System.out.print("Шаг " + (game.getStepCounter() + 1) + "/6: ");
            String input = scanner.nextLine();
            input = WordleDictionary.normalize(input);

            logFile.println("Шаг " + (game.getStepCounter() + 1) + ": ввод - '" + input + "'");

            String wordToEntered = null;
            boolean isValidInput = false;

            try {
                if (input.isEmpty()) {
                    try {
                        wordToEntered = game.emptyEnter();
                        System.out.println("Подсказка: " + wordToEntered);
                        logFile.println("Подсказка: " + wordToEntered);
                        isValidInput = true;
                    } catch (NoMoreHintsException e) {
                        System.out.println("Нет  подсказок");
                        logFile.println("Нет подсказок");
                        game.incrementStepCounter();
                        continue;
                    }
                } else {
                    if (input.length() != 5) {
                        throw new InvalidWordLengthException("Слово должно состоять из 5 букв");
                    }

                    if (!input.matches("[а-я]+")) {
                        throw new InvalidWordCharactersException("Только русские буквы");
                    }

                    if (!game.getDictionary().contains(input)) {
                        throw new WordNotFoundInDictionaryException("Такого слова нет в словаре");
                    }

                    wordToEntered = input;
                    isValidInput = true;
                }

                if (isValidInput && wordToEntered != null) {
                    String result = game.processWordEntered(wordToEntered);
                    System.out.println("результат: " + result);

                    if (game.isWordEnter(wordToEntered)) {
                        gameWon = true;
                        System.out.println("ВЕРНО!!!");
                        logFile.println("Игра выиграна на шаге " + game.getStepCounter());
                        break;
                    }

                    game.incrementStepCounter();

                    if (!gameWon && game.getStepCounter() < WordleGame.STEPS) {
                        System.out.println("Оставшееся число шагов: " + (WordleGame.STEPS - game.getStepCounter()));
                    }
                }

            } catch (GameException e) {
                System.out.println("Ошибка: " + e.getMessage());
                logFile.println("Игровая ошибка: " + e.getMessage());

            } catch (Exception e) {
                System.out.println("Неизвестная ошибка: " + e.getMessage());
                logFile.println("Неизвестная ошибка: " + e.getMessage());
            }
        }

        if (!gameWon) {
            System.out.println("Проиграли, слово было: " + game.getAnswer());
            logFile.println("Игра проиграна, слово было: " + game.getAnswer());
        }

        scanner.close();
    }


}
