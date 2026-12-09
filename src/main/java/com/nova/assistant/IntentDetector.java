package com.nova.assistant;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Classifies natural-language user commands into structured assistant intents
 * using keyword matching and pattern detection.
 */
public class IntentDetector {

    public enum Intent {
        GREETING,
        GOODBYE,
        IDENTITY,
        CAPABILITIES,
        TIME,
        DATE,
        CALCULATE,
        OPEN_WEBSITE,
        WEB_SEARCH,
        OPEN_APP,
        CREATE_NOTE,
        SHOW_NOTES,
        SHOW_TASKS,
        CREATE_TASK,
        SHOW_REMINDERS,
        GENERATE_PASSWORD,
        CONVERT_UNITS,
        WEATHER,
        SYSTEM_INFO,
        JOKE,
        CLEAR_CHAT,
        EXIT,
        FOLLOW_UP_ANOTHER,
        UNKNOWN
    }

    private static final Pattern MATH_EXPRESSION_PATTERN =
            Pattern.compile("^[\\d\\s+\\-*/%^().sqrtmod]+$", Pattern.CASE_INSENSITIVE);

    public Intent detect(String input) {
        if (input == null || input.isBlank()) {
            return Intent.UNKNOWN;
        }
        String text = input.trim().toLowerCase(Locale.ROOT);

        if (matchesExactOrWord(text, "exit", "quit", "close app", "close assistant")) {
            return Intent.EXIT;
        }
        if (matchesExactOrWord(text, "clear chat", "clear conversation", "clear history")) {
            return Intent.CLEAR_CHAT;
        }
        if (text.equals("another") || text.equals("one more") || text.equals("tell me another")) {
            return Intent.FOLLOW_UP_ANOTHER;
        }
        if (startsWithAny(text, "hello", "hi", "hey", "good morning", "good afternoon", "good evening", "greetings")) {
            return Intent.GREETING;
        }
        if (startsWithAny(text, "bye", "goodbye", "see you")) {
            return Intent.GOODBYE;
        }
        if (containsAny(text, "your name", "who are you", "what are you")) {
            return Intent.IDENTITY;
        }
        if (containsAny(text, "what can you do", "help", "commands", "capabilities", "features")) {
            return Intent.CAPABILITIES;
        }
        if (containsAny(text, "what time", "current time", "time is it", "tell me the time") || text.equals("time")) {
            return Intent.TIME;
        }
        if (containsAny(text, "today's date", "todays date", "what date", "current date", "what day is it") || text.equals("date")) {
            return Intent.DATE;
        }
        if (containsAny(text, "tell me a joke", "another joke", "joke", "make me laugh")) {
            return Intent.JOKE;
        }
        if (containsAny(text, "generate a password", "generate password", "create password", "random password", "new password")) {
            return Intent.GENERATE_PASSWORD;
        }
        if (startsWithAny(text, "convert ") || containsConversionKeywords(text)) {
            return Intent.CONVERT_UNITS;
        }
        if (startsWithAny(text, "calculate ", "compute ", "eval ", "evaluate ", "math ")
                || (text.startsWith("what is ") && containsMathOperator(text.substring(8)))
                || (MATH_EXPRESSION_PATTERN.matcher(text).matches() && containsMathOperator(text))) {
            return Intent.CALCULATE;
        }
        if (startsWithAny(text, "search ", "google ", "look up ")) {
            return Intent.WEB_SEARCH;
        }
        if (startsWithAny(text, "open ")) {
            if (containsAny(text, "google", "youtube", "github", "wikipedia", "stackoverflow", "http://", "https://")) {
                return Intent.OPEN_WEBSITE;
            }
            return Intent.OPEN_APP;
        }
        if (containsAny(text, "create a note", "create note", "new note", "add note", "take a note", "save note")) {
            return Intent.CREATE_NOTE;
        }
        if (containsAny(text, "show my notes", "show notes", "list notes", "my notes", "open notes")) {
            return Intent.SHOW_NOTES;
        }
        if (containsAny(text, "add a task", "add task", "create task", "new task")) {
            return Intent.CREATE_TASK;
        }
        if (containsAny(text, "show my tasks", "show tasks", "list tasks", "my tasks", "pending tasks", "open tasks")) {
            return Intent.SHOW_TASKS;
        }
        if (containsAny(text, "show reminders", "my reminders", "list reminders", "open reminders")) {
            return Intent.SHOW_REMINDERS;
        }
        if (containsAny(text, "weather", "temperature in", "forecast")) {
            return Intent.WEATHER;
        }
        if (containsAny(text, "system info", "system status", "memory usage", "cpu", "uptime")) {
            return Intent.SYSTEM_INFO;
        }

        return Intent.UNKNOWN;
    }

    private boolean matchesExactOrWord(String text, String... phrases) {
        for (String p : phrases) {
            if (text.equals(p)) {
                return true;
            }
        }
        return false;
    }

    private boolean startsWithAny(String text, String... prefixes) {
        for (String p : prefixes) {
            if (text.equals(p) || text.startsWith(p + " ") || text.startsWith(p + ",") || text.startsWith(p + "!")) {
                return true;
            }
        }
        return false;
    }

    private boolean containsAny(String text, String... phrases) {
        for (String p : phrases) {
            if (text.contains(p)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsMathOperator(String expr) {
        return expr.contains("+") || expr.contains("-") || expr.contains("*")
                || expr.contains("/") || expr.contains("%") || expr.contains("^")
                || expr.contains("sqrt");
    }

    private boolean containsConversionKeywords(String text) {
        return (text.contains("kilometer") || text.contains("km") || text.contains("mile")
                || text.contains("kilogram") || text.contains("kg") || text.contains("pound") || text.contains("lbs")
                || text.contains("celsius") || text.contains("fahrenheit")
                || text.contains("meter") || text.contains("feet") || text.contains("foot"))
                && text.contains(" to ");
    }
}
