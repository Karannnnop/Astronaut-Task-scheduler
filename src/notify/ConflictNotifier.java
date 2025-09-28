package notify;

import model.TaskItem;

/**
 * Simple console + silent notifier. Could be extended to email/SMS.
 */
public class ConflictNotifier implements ConflictListener {

    @Override
    public void onConflict(TaskItem attempted, TaskItem conflicting) {
        System.out.println("⚠ Conflict detected:");
        System.out.printf("  New: %s (%s - %s)%n",
                attempted.getTitle(), attempted.getStart(), attempted.getEnd());
        System.out.printf("  Conflicts with: %s (%s - %s)%n",
                conflicting.getTitle(), conflicting.getStart(), conflicting.getEnd());
    }

    @Override
    public void onUpdate(TaskItem updated) {
        System.out.println("ℹ Task updated: " + updated.getTitle());
    }
}

