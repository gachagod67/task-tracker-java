package dev.roadmap.tasktracker;

import java.util.List;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String command = args[0];

        try {
            TaskFileStore fileStore =
                    new TaskFileStore("tasks.json");

            fileStore.initialize();

            List<Task> loadedTasks = TaskJsonCodec.fromJson(
                    fileStore.readJson()
            );

            TaskManager manager =
                    new TaskManager(loadedTasks);

            switch (command) {
                case "add" ->
                        handleAdd(manager, fileStore, args);

                case "update" ->
                        handleUpdate(manager, fileStore, args);

                case "delete" ->
                        handleDelete(manager, fileStore, args);

                case "mark-in-progress" ->
                        handleMarkInProgress(
                                manager,
                                fileStore,
                                args
                        );

                case "mark-done" ->
                        handleMarkDone(
                                manager,
                                fileStore,
                                args
                        );

                case "list" ->
                        handleList(manager, args);

                default ->
                        System.err.println(
                                "Unknown command: " + command
                        );
            }
        } catch (
                IllegalArgumentException
                | IllegalStateException exception
        ) {
            System.err.println(
                    "Error: " + exception.getMessage()
            );
        }
    }

    private static void printUsage() {
        System.out.println(
                "Usage: add | update | delete "
                        + "| mark-in-progress | mark-done | list"
        );
    }

    private static void handleAdd(
            TaskManager manager,
            TaskFileStore fileStore,
            String[] args
    ) {
        if (args.length != 2) {
            throw new IllegalArgumentException(
                    "Usage: add \"description\""
            );
        }

        Task task = manager.addTask(args[1]);

        saveTasks(manager, fileStore);

        System.out.printf(
                "Task added successfully (ID: %d)%n",
                task.getId()
        );
    }

    private static void handleList(
            TaskManager manager,
            String[] args
    ) {
        if (args.length < 1 || args.length > 2) {
            throw new IllegalArgumentException(
                    "Usage: list [todo|in-progress|done]"
            );
        }

        List<Task> tasks;

        if (args.length == 1) {
            tasks = manager.getAllTasks();
        } else {
            TaskStatus status = switch (args[1]) {
                case "todo" -> TaskStatus.TODO;
                case "in-progress" -> TaskStatus.IN_PROGRESS;
                case "done" -> TaskStatus.DONE;
                default -> throw new IllegalArgumentException(
                        "Unknown status: " + args[1]
                );
            };

            tasks = manager.getTasksByStatus(status);
        }

        if (tasks.isEmpty()) {
            System.out.println("No tasks found");
            return;
        }

        for (Task task : tasks) {
            System.out.printf(
                    "[%d] [%s] %s%n",
                    task.getId(),
                    task.getStatus(),
                    task.getDescription()
            );
        }
    }

    private static int parseTaskId(String value) {
        final int id;

        try {
            id = Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "ID must be a number: " + value
            );
        }

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID must be positive"
            );
        }

        return id;
    }

    private static void handleUpdate(
            TaskManager manager,
            TaskFileStore fileStore,
            String[] args
    ) {
        if (args.length != 3) {
            throw new IllegalArgumentException(
                    "Usage: update <id> \"description\""
            );
        }

        int id = parseTaskId(args[1]);
        Task task = manager.updateTask(id, args[2]);

        saveTasks(manager, fileStore);

        System.out.printf(
                "Task updated successfully (ID: %d)%n",
                task.getId()
        );
    }

    private static void handleDelete(
            TaskManager manager,
            TaskFileStore fileStore,
            String[] args
    ) {
        if (args.length != 2) {
            throw new IllegalArgumentException(
                    "Usage: delete <id>"
            );
        }

        int id = parseTaskId(args[1]);
        Task deletedTask = manager.deleteTask(id);

        saveTasks(manager, fileStore);

        System.out.printf(
                "Task deleted successfully (ID: %d)%n",
                deletedTask.getId()
        );
    }

    private static void saveTasks(
            TaskManager manager,
            TaskFileStore fileStore
    ) {
        String json = TaskJsonCodec.toJson(
                manager.getAllTasks()
        );
        fileStore.writeJson(json);
    }

    private static void handleMarkInProgress(
            TaskManager manager,
            TaskFileStore fileStore,
            String[] args
    ) {
        if (args.length != 2) {
            throw new IllegalArgumentException(
                    "Usage: mark-in-progress <id>"
            );
        }

        int id = parseTaskId(args[1]);
        Task task = manager.markTaskInProgress(id);

        saveTasks(manager, fileStore);

        System.out.printf(
                "Task marked as in progress (ID: %d)%n",
                task.getId()
        );
    }

    private static void handleMarkDone(
            TaskManager manager,
            TaskFileStore fileStore,
            String[] args
    ) {
        if (args.length != 2) {
            throw new IllegalArgumentException(
                    "Usage: mark-done <id>"
            );
        }

        int id = parseTaskId(args[1]);
        Task task = manager.markTaskDone(id);

        saveTasks(manager, fileStore);

        System.out.printf(
                "Task marked as done (ID: %d)%n",
                task.getId()
        );
    }
}
