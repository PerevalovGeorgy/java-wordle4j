package ru.yandex.practicum;

import java.io.PrintWriter;

public class LogFileWriter {
    private PrintWriter logger;

    public LogFileWriter(PrintWriter logger) {
        this.logger = logger;
    }

    public void doWork() {
        logger.println("Начало записи лога");
    }

    public void endWork() {
        logger.println("Конец записи лога");
    }
}
