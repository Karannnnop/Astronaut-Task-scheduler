package notify;

import model.TaskItem;

/**
 * Observer interface for schedule conflict or update events.
 */
public interface ConflictListener {
    void onConflict(TaskItem attempted, TaskItem conflicting);
    void onUpdate(TaskItem updated);
}
