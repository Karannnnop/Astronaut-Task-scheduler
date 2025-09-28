import core.ScheduleManager;
import factory.TaskFactory;
import model.TaskItem;
import notify.ConflictNotifier;
import util.LogConfig;

import java.time.LocalTime;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

/**
 * Console UI for AstronautScheduler.
 * Provides menu-driven commands supporting all mandatory and optional features.
 */
public class MainApp {
    private static final ScheduleManager manager = ScheduleManager.get();
    private static final Logger log = Logger.getLogger(MainApp.class.getName());

    public static void main(String[] args) {
        // initialize logging
        LogConfig.configure();

        // register observer
        manager.registerListener(new ConflictNotifier());

        Scanner sc = new Scanner(System.in);
        printWelcome();
        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleAdd(sc);
                    case "2" -> handleRemove(sc);
                    case "3" -> handleViewAll();
                    case "4" -> handleEdit(sc);
                    case "5" -> handleMarkComplete(sc);
                    case "6" -> handleFilterPriority(sc);
                    case "7" -> { System.out.println("Exiting. Goodbye!"); return; }
                    default -> System.out.println("Invalid choice. Enter a number 1-7.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
                log.severe("Unhandled error in main loop: " + ex.getMessage());
            }
        }
    }

    private static void printWelcome() {
        System.out.println("=== Astronaut Daily Schedule (AstronautScheduler) ===");
        System.out.println("All times use HH:mm (e.g. 07:30).");
    }

    private static void printMenu() {
        System.out.println("\nMenu:");
        System.out.println("1) Add Task");
        System.out.println("2) Remove Task (by ID or title)");
        System.out.println("3) View All Tasks");
        System.out.println("4) Edit Task (by ID or title)");
        System.out.println("5) Mark Task Completed (by ID or title)");
        System.out.println("6) View Tasks by Priority");
        System.out.println("7) Exit");
        System.out.print("Select option: ");
    }

    private static void handleAdd(Scanner sc) {
        try {
            System.out.print("Title: "); String title = sc.nextLine();
            System.out.print("Start (HH:mm): "); String start = sc.nextLine();
            System.out.print("End (HH:mm): ");   String end = sc.nextLine();
            System.out.print("Priority (High/Medium/Low): "); String priority = sc.nextLine();
            TaskItem t = TaskFactory.build(title, start, end, priority);
            boolean ok = manager.addTask(t);
            if (ok) System.out.println("Task added successfully.");
            else System.out.println("Task not added due to conflict (a conflict message has been shown).");
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid input: " + ex.getMessage());
            log.warning("Add failed: " + ex.getMessage());
        }
    }

    private static void handleRemove(Scanner sc) {
        System.out.print("Enter task ID (first 8 chars) or full title to remove: ");
        String key = sc.nextLine().trim();
        boolean removed = manager.removeTaskByIdOrTitle(key);
        System.out.println(removed ? "Task removed successfully." : "Error: Task not found.");
    }

    private static void handleViewAll() {
        List<TaskItem> tasks = manager.listAll();
        if (tasks.isEmpty()) {
            System.out.println("No tasks scheduled for the day.");
            return;
        }
        System.out.println("Scheduled tasks:");
        tasks.forEach(System.out::println);
    }

    private static void handleEdit(Scanner sc) {
        System.out.print("Enter task ID (first 8 chars) or title to edit: ");
        String key = sc.nextLine().trim();
        System.out.println("Leave a field empty to keep it unchanged.");
        System.out.print("New Title: "); String newTitle = sc.nextLine().trim();
        System.out.print("New Start (HH:mm): "); String newStart = sc.nextLine().trim();
        System.out.print("New End (HH:mm): ");   String newEnd = sc.nextLine().trim();
        System.out.print("New Priority (High/Medium/Low): "); String newPriority = sc.nextLine().trim();

        try {
            LocalTime s = newStart.isBlank() ? null : LocalTime.parse(newStart);
            LocalTime e = newEnd.isBlank() ? null : LocalTime.parse(newEnd);
            String p = newPriority.isBlank() ? null : newPriority;
            String t = newTitle.isBlank() ? null : newTitle;
            boolean ok = manager.editTask(key, t, s, e, p);
            System.out.println(ok ? "Task updated successfully." : "Task update failed (conflict or not found).");
        } catch (Exception ex) {
            System.out.println("Invalid input while editing: " + ex.getMessage());
            log.warning("Edit failed: " + ex.getMessage());
        }
    }

    private static void handleMarkComplete(Scanner sc) {
        System.out.print("Enter task ID (first 8 chars) or title to mark complete: ");
        String key = sc.nextLine().trim();
        boolean ok = manager.markCompleted(key);
        System.out.println(ok ? "Task marked as completed." : "Error: Task not found.");
    }

    private static void handleFilterPriority(Scanner sc) {
        System.out.print("Enter priority to filter by (High/Medium/Low): ");
        String p = sc.nextLine().trim();
        if (p.isBlank()) { System.out.println("No priority entered."); return; }
        List<TaskItem> list = manager.listByPriority(p);
        if (list.isEmpty()) System.out.println("No tasks found with priority: " + p);
        else list.forEach(System.out::println);
    }
}
