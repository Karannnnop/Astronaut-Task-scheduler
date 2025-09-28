package factory;

import model.TaskItem;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * TaskFactory encapsulates parsing and validation for creating TaskItem objects.
 * Now supports flexible time inputs (e.g., "7am", "7:30 PM", "19:30", "7.30", "0730").
 */
public final class TaskFactory {

    private TaskFactory() {}

    /**
     * Creates a TaskItem after validating times and priority.
     * Accepts many time formats and normalizes them internally.
     * @throws IllegalArgumentException on invalid inputs
     */
    public static TaskItem build(String title, String startTime, String endTime, String priority) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }

        LocalTime start = parseFlexibleTime(startTime);
        LocalTime end   = parseFlexibleTime(endTime);

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time.");
        }

        String normalizedPriority = normalizePriority(priority);
        return new TaskItem(title.trim(), start, end, normalizedPriority);
    }

    /**
     * Try multiple patterns until one parses successfully.
     * Add more patterns here if you want to accept additional formats.
     */
    private static LocalTime parseFlexibleTime(String input) {
        if (input == null) throw new IllegalArgumentException("Time cannot be null.");
        String raw = input.trim().toUpperCase(Locale.ROOT);

        // List of patterns to try (from most to least common)
        String[] patterns = {
            "H:mm",      // 7:30, 19:30
            "HH:mm",     // 07:30
            "h:mm a",    // 7:30 AM
            "hh:mm a",   // 07:30 PM
            "h a",       // 7 AM
            "hh a",      // 07 AM
            "H.mm",      // 7.30
            "h.mm a",    // 7.30 PM
            "HHmm",      // 0730
            "H mm"       // 7 30
        };

        for (String p : patterns) {
            try {
                return LocalTime.parse(raw, DateTimeFormatter.ofPattern(p).withLocale(Locale.ENGLISH));
            } catch (DateTimeParseException ignored) {}
        }
        throw new IllegalArgumentException(
                "Invalid time format. Try formats like 7:30, 7 AM, 19:30, 0730.");
    }

    private static String normalizePriority(String p) {
        if (p == null) return "Medium";
        String s = p.trim().toLowerCase(Locale.ROOT);
        return switch (s) {
            case "high" -> "High";
            case "low"  -> "Low";
            default     -> "Medium";
        };
    }
}
