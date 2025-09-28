
package core;

import model.TaskItem;
import notify.ConflictListener;

import java.time.LocalTime;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * ScheduleManager is a thread-safe singleton that stores tasks and notifies listeners.
 * This class implements:
 * - addTask
 * - removeTask
 * - editTask
 * - markCompleted
 * - listTasks (all / by priority)
 */
public class ScheduleManager {
    private static ScheduleManager instance;
    private final List<TaskItem> tasks = new ArrayList<>();
    private final List<ConflictListener> listeners = new ArrayList<>();
    private final Logger log = Logger.getLogger(ScheduleManager.class.getName());

    private ScheduleManager() {}

    public static synchronized ScheduleManager get() {
        if (instance == null) instance = new ScheduleManager();
        return instance;
    }

    public synchronized void registerListener(ConflictListener l) {
        if (l != null) listeners.add(l);
    }

    /**
     * Adds a task if it doesn't overlap. Returns true on success.
     */
    public synchronized boolean addTask(TaskItem t) {
        Objects.requireNonNull(t, "Task cannot be null");
        Optional<TaskItem> conflict = findOverlap(t.getStart(), t.getEnd());
        if (conflict.isPresent()) {
            log.log(Level.WARNING, "AddTask conflict: {0} conflicts with {1}",
                    new Object[]{t.getTitle(), conflict.get().getTitle()});
            listeners.forEach(l -> l.onConflict(t, conflict.get()));
            return false;
        }
        tasks.add(t);
        sortTasks();
        log.log(Level.INFO, "Task added: {0} ({1}-{2})", new Object[]{t.getTitle(), t.getStart(), t.getEnd()});
        return true;
    }

    /**
     * Removes a task by id or title (case-insensitive). Returns true if removed.
     */
    public synchronized boolean removeTaskByIdOrTitle(String idOrTitle) {
        Objects.requireNonNull(idOrTitle);
        boolean removed = tasks.removeIf(t -> t.getId().equalsIgnoreCase(idOrTitle)
                || t.getTitle().equalsIgnoreCase(idOrTitle));
        if (removed) log.log(Level.INFO, "Removed task matching: {0}", idOrTitle);
        else log.log(Level.INFO, "Remove requested but not found: {0}", idOrTitle);
        return removed;
    }

    /**
     * Edit a task identified by id (preferred) or title: allows changing title/start/end/priority.
     * Returns true on success.
     */
    public synchronized boolean editTask(String idOrTitle, String newTitle,
                                         LocalTime newStart, LocalTime newEnd, String newPriority) {
        Optional<TaskItem> found = tasks.stream()
                .filter(t -> t.getId().equalsIgnoreCase(idOrTitle)
                          || t.getTitle().equalsIgnoreCase(idOrTitle))
                .findFirst();
        if (found.isEmpty()) {
            log.log(Level.INFO, "Edit failed - task not found: {0}", idOrTitle);
            return false;
        }

        TaskItem t = found.get();

        // Build temp times for conflict check
        LocalTime s = newStart != null ? newStart : t.getStart();
        LocalTime e = newEnd   != null ? newEnd   : t.getEnd();

        // Validate times
        if (!e.isAfter(s)) {
            throw new IllegalArgumentException("End time must be after start time.");
        }

        // Check overlap excluding the task itself
        Optional<TaskItem> conflict = tasks.stream()
                .filter(x -> !x.getId().equals(t.getId()))
                .filter(x -> !(e.isBefore(x.getStart()) || s.isAfter(x.getEnd())))
                .findFirst();

        if (conflict.isPresent()) {
            log.log(Level.WARNING, "Edit conflict: {0} would conflict with {1}",
                    new Object[]{t.getTitle(), conflict.get().getTitle()});
            listeners.forEach(l -> l.onConflict(new TaskItem(newTitle==null? t.getTitle(): newTitle, s, e, (newPriority==null? t.getPriority(): newPriority)), conflict.get()));
            return false;
        }

        if (newTitle != null && !newTitle.isBlank()) t.setTitle(newTitle);
        if (newStart != null) t.setStart(newStart);
        if (newEnd != null) t.setEnd(newEnd);
        if (newPriority != null && !newPriority.isBlank()) t.setPriority(newPriority);
        sortTasks();
        log.log(Level.INFO, "Task edited: {0}", t.getTitle());
        listeners.forEach(l -> l.onUpdate(t));
        return true;
    }

    /** Mark a task complete by id or title. */
    public synchronized boolean markCompleted(String idOrTitle) {
        Optional<TaskItem> found = tasks.stream()
                .filter(t -> t.getId().equalsIgnoreCase(idOrTitle) || t.getTitle().equalsIgnoreCase(idOrTitle))
                .findFirst();
        if (found.isEmpty()) return false;
        TaskItem t = found.get();
        t.setCompleted(true);
        log.log(Level.INFO, "Task marked completed: {0}", t.getTitle());
        listeners.forEach(l -> l.onUpdate(t));
        return true;
    }

    /** List all tasks sorted by start time (unmodifiable copy). */
    public synchronized List<TaskItem> listAll() {
        return Collections.unmodifiableList(new ArrayList<>(tasks));
    }

    /** List tasks filtered by priority (High/Medium/Low). */
    public synchronized List<TaskItem> listByPriority(String priority) {
        if (priority == null) return listAll();
        String norm = priority.trim();
        return tasks.stream()
                .filter(t -> t.getPriority().equalsIgnoreCase(norm))
                .collect(Collectors.toList());
    }

    /** Find any existing task that overlaps given range. */
    private Optional<TaskItem> findOverlap(LocalTime s, LocalTime e) {
        return tasks.stream()
                .filter(t -> !(e.isBefore(t.getStart()) || s.isAfter(t.getEnd())))
                .findFirst();
    }

    private void sortTasks() {
        tasks.sort(Comparator.comparing(TaskItem::getStart));
    }
}

