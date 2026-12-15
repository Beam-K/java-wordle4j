package ru.yandex.practicum;

import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Logger {
    PrintWriter writer;

    public Logger(PrintWriter writer) {
        this.writer = writer;
    }

    public Logger() {
        try {
            // true означает, что мы дописываем в конец, а не стираем старое
            this.writer = new PrintWriter(new FileWriter("gameLog.log", true));
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать лог-файл", e);
        }
    }

    public void logInfo (String msg)  {
        writer.println(msg);
        writer.flush();
    }


    public void logError(Exception e) {
        e.printStackTrace(writer);
        writer.flush();
    }

    public void close() {
        writer.close();
    }
}
