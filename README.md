🪐 AstronautScheduler

Use Case Overview:

The AstronautScheduler is a console-based Java application designed to help astronauts—or anyone with a demanding schedule—plan, monitor, and update their daily activities.
It provides a central hub for creating tasks, validating schedules, detecting conflicts, and keeping all stakeholders informed of updates in real time.



Key Features:

AstronautScheduler allows users to create tasks with a description, start time, end time, and a priority level such as High, Medium, or Low.
Users can edit tasks, remove them, or mark them as completed once finished.
A built-in conflict detection mechanism instantly warns if a new or edited task overlaps with an existing one, keeping the schedule safe and consistent.
For quick reviews, tasks can also be filtered by priority to focus on the most important missions first.
Unlike typical schedulers, the time input is extremely flexible: you can type 7am, 7:30 PM, 19:30, 7.30 pm, or even 0730 and the system will intelligently interpret and normalize it.
All actions are logged to a persistent file (scheduler.log) for auditing and debugging.


  Design Patterns Used:

-->Singleton Pattern:

The scheduler’s core is managed by a single ScheduleManager instance.
This pattern guarantees that every operation—whether adding a task or checking for conflicts—interacts with one authoritative schedule, eliminating the risk of inconsistent data.

-->Factory Pattern:
Task creation is centralized in the TaskFactory.
Instead of scattering validation logic throughout the code, the factory receives raw user input, parses a wide variety of time formats, validates start/end times, and produces a ready-to-use TaskItem object.
This makes the creation process both safe and easily extensible.

-->Observer Pattern:
To keep the user informed in real time, the scheduler employs an observer mechanism.
Whenever a new task is added or an existing task is updated, the ScheduleManager notifies all registered listeners.
The built-in ConflictNotifier responds by printing warnings or updates to the console, and additional observers (such as a future GUI or email service) could be added without altering the core logic.


Project Structure:

The application is organized into well-defined packages to respect SOLID principles and promote maintainability.

app – Contains MainApp, the entry point and console user interface. It handles menu display, user input, and high-level flow, while delegating all scheduling work to the core manager.

core – Holds ScheduleManager, the singleton scheduler responsible for storing tasks, detecting conflicts, and notifying observers.

model – Contains TaskItem, a pure data class representing each scheduled task, complete with ID, title, start and end times, priority, and completion status.

factory – Contains TaskFactory, the component that validates user input and creates fully constructed TaskItem instances.

notify – Defines the observer system. ConflictListener is the interface for receiving updates, and ConflictNotifier is a ready-made observer that prints messages to the console.

util – Provides cross-cutting utilities, currently LogConfig, which configures application-wide logging to both the console and the scheduler.log file.


Building and Running:

To compile the project, navigate to the root folder in a terminal and execute:

mkdir -p bin
javac -d bin src/app/MainApp.java src/core/.java src/model/.java \
src/factory/.java src/notify/.java src/util/*.java


This command compiles all source files and places the class files inside the bin directory while preserving package structure.

To run the application:

java -cp bin app.MainApp


You will then see the interactive menu where you can add tasks, edit them, mark them as completed, filter by priority, or exit the program.


Technology Stack:

AstronautScheduler is written entirely in Java 17, taking advantage of the language’s strong object-oriented model and built-in libraries such as java.util.logging for robust logging.
The code is compiled with javac and executed using the standard Java Runtime (java), ensuring easy portability across operating systems.
For version control and collaboration, Git is recommended.

Example Session:

After launching the program, you might see:

=== Astronaut Daily Schedule ===
1) Add Task
2) Remove Task
3) View All Tasks
4) Edit Task
5) Mark Task Completed
6) View Tasks by Priority
7) Exit
Select option: 1
Title: Morning Exercise
Start (HH:mm): 7am
End (HH:mm): 8 30
Priority (High/Medium/Low): High
Task added successfully.


This simple interaction demonstrates flexible time input and instant feedback.







