package util;

import java.io.IOException;
import java.util.logging.*;

/**
 * Sets up java.util.logging for the application.
 * Writes logs to scheduler.log and to console.
 */
public final class LogConfig {
    private static final String LOG_FILE = "scheduler.log";
    private static final Logger root = Logger.getLogger("");

    private LogConfig() {}

    public static void configure() {
        // Avoid adding multiple handlers on repeated calls
        if (System.getProperty("scheduler.logging.initialized") != null) return;

        try {
            // Remove default handlers
            Handler[] handlers = root.getHandlers();
            for (Handler h : handlers) root.removeHandler(h);

            // File handler (append)
            Handler fileHandler = new FileHandler(LOG_FILE, true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.ALL);
            root.addHandler(fileHandler);

            // Console handler
            ConsoleHandler console = new ConsoleHandler();
            console.setLevel(Level.INFO);
            console.setFormatter(new SimpleFormatter());
            root.addHandler(console);

            root.setLevel(Level.ALL);
            System.setProperty("scheduler.logging.initialized", "true");
            root.info("Logging initialized (file: " + LOG_FILE + ")");
        } catch (IOException e) {
            System.err.println("Failed to setup logging: " + e.getMessage());
        }
    }
}
