package model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * TaskItem represents a scheduled activity for the astronaut.
 * Uses a UUID so tasks can be uniquely referenced (helps editing).
 */
public class TaskItem {
    private final String id;
    private String title;
    private LocalTime start;
    private LocalTime end;
    private String priority; // High / Medium / Low
    private boolean completed;

    public TaskItem(String title, LocalTime start, LocalTime end, String priority) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.start = start;
        this.end = end;
        this.priority = priority;
        this.completed = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }
    public String getPriority() { return priority; }
    public boolean isCompleted() { return completed; }

    public void setTitle(String title) { this.title = title; }
    public void setStart(LocalTime start) { this.start = start; }
    public void setEnd(LocalTime end) { this.end = end; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return String.format("%s | %s - %s : %s [%s]%s",
                id.substring(0, 8), // short id for display
                start.format(fmt), end.format(fmt),
                title,
                priority,
                completed ? " (Completed)" : "");
    }
}

