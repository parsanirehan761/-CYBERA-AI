package com.nova.utilities;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utility helpers for formatting and parsing dates, times, and durations consistently.
 */
public final class DateTimeUtil {

    public static final DateTimeFormatter DISPLAY_DATE_TIME = DateTimeFormatter.ofPattern("MMM dd, yyyy • HH:mm");
    public static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("hh:mm a");
    public static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy");
    public static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter INPUT_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private DateTimeUtil() {
    }

    public static String nowIso() {
        return LocalDateTime.now().format(ISO_FORMAT);
    }

    public static String formatIsoForDisplay(String isoDateTime) {
        if (isoDateTime == null || isoDateTime.isBlank()) {
            return "—";
        }
        try {
            return LocalDateTime.parse(isoDateTime, ISO_FORMAT).format(DISPLAY_DATE_TIME);
        } catch (DateTimeParseException e) {
            return isoDateTime;
        }
    }

    public static String formatTimeForDisplay(String isoDateTime) {
        if (isoDateTime == null || isoDateTime.isBlank()) {
            return "";
        }
        try {
            return LocalDateTime.parse(isoDateTime, ISO_FORMAT).format(DISPLAY_TIME);
        } catch (DateTimeParseException e) {
            return isoDateTime;
        }
    }

    public static LocalDateTime parseIso(String isoDateTime) {
        if (isoDateTime == null || isoDateTime.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(isoDateTime, ISO_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalDateTime parseInputDateTime(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String trimmed = text.trim();
        try {
            return LocalDateTime.parse(trimmed, INPUT_DATE_TIME);
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(trimmed, ISO_FORMAT);
            } catch (DateTimeParseException ex) {
                return null;
            }
        }
    }

    public static LocalDate parseShortDate(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), SHORT_DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String formatDuration(long millis) {
        Duration d = Duration.ofMillis(Math.max(0, millis));
        long hours = d.toHours();
        long minutes = d.toMinutesPart();
        long seconds = d.toSecondsPart();
        if (hours > 0) {
            return String.format("%dh %02dm %02ds", hours, minutes, seconds);
        }
        if (minutes > 0) {
            return String.format("%dm %02ds", minutes, seconds);
        }
        return String.format("%ds", seconds);
    }

    public static String greetingForTimeOfDay() {
        int hour = LocalDateTime.now().getHour();
        if (hour < 12) {
            return "Good morning";
        }
        if (hour < 17) {
            return "Good afternoon";
        }
        return "Good evening";
    }
}
