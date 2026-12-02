package simulator;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.awt.*;

public class Logger {

    public static enum LogLevel {
        INFO,
        WARN,
        ERROR,
        FATAL
    }

    public static class LogEntry {

        public final LogLevel logLevel;
        public final String message;
        public final String timestamp;
        public final String printString;

        public LogEntry(LogLevel logLevel, String message) {
            this.logLevel = logLevel;
            this.message = message;
            this.timestamp = DATE_FORMATTER.format(Instant.now());
            this.printString = String.format("%s [%-5s]: %s", 
                timestamp, 
                logLevel.toString().toUpperCase(), 
                message
            );
        }

        @Override
        public String toString() {
            return printString;
        }
    }

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss.SSS").withZone(ZoneId.systemDefault());
    private static final List<LogEntry> logs = new ArrayList<>(10);
    private static final List<String> logsString = new ArrayList<>(10);
    private static final StringBuilder stringBuilder = new StringBuilder();
    private static final List<LoggerListener> listeners = new ArrayList<>();
    private static final Object LOCK = new Object();
    private static final ThreadLocal<Boolean> inCallback = ThreadLocal.withInitial(() -> false);

    private Logger() {}

    public static void log(LogLevel logLevel, String message) {
        LogEntry entry;
        List<LoggerListener> callbacksToRun;
        synchronized (LOCK) {
            entry = new LogEntry(logLevel, message);
            logs.add(entry);
            stringBuilder.append(entry.printString + "\n");
            logsString.add(entry.printString);
            callbacksToRun = new ArrayList<>(listeners);
        }
        if (inCallback.get()) return;
        inCallback.set(true);
        try {
            for (LoggerListener callback : callbacksToRun) {
                try {
                    callback.onLog(entry);
                } catch (Throwable t) {
                    System.err.println("Log callback failed:");
                    t.printStackTrace();
                }
            }
        } finally {
            inCallback.set(false);
        }
    }

    public static void info(String message) {
        log(LogLevel.INFO, message);
    }

    public static void warn(String message) {
        log(LogLevel.WARN, message);
    }
    
    public static void error(String message) {
        log(LogLevel.ERROR, message);
    }

    public static void exception(Throwable error) {
        StringWriter trace = new StringWriter();
        error.printStackTrace(new PrintWriter(trace));
        String traceText = trace.toString();
        error(traceText);
    }

    public static void fatal(String message) {
        log(LogLevel.FATAL, message);
    }

    public static String getStringLogs() {
        synchronized (LOCK) {
            return stringBuilder.toString();
        }
    }

    public static List<String> getStringLogsArr() {
        synchronized (LOCK) {
            return new ArrayList<>(logsString);
        }
    }

    public static List<LogEntry> getEntryLogs() {
        synchronized (LOCK) {
            return new ArrayList<>(logs);
        }
    }

    public static void clearLogs() {
        synchronized (LOCK) {
            logs.clear();
            logsString.clear();
            stringBuilder.setLength(0);
        }
    }

    public static void addListener(LoggerListener listener) {
        synchronized (LOCK) {
            listeners.add(listener);
        }
    }

    public static void removeListener(LoggerListener listener) {
        synchronized (LOCK) {
            listeners.remove(listener);
        }
    }

    public static Color colorFor(LogEntry entry) {
        return colorFor(entry.logLevel);
    }

    public static Color colorFor(Logger.LogLevel level) {
        switch (level) {
            case WARN:  return new Color(170, 100, 0);
            case ERROR:
            case FATAL: return new Color(190, 30, 30);
            default:    return null;
        }
    }
}