package dev.roadmap.tasktracker;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class TaskManager {
    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextId = 1;

    public TaskManager() {
    }

    public TaskManager(List<Task> initialTasks) {
        if (initialTasks == null) {
            throw new IllegalArgumentException(
                    "Initial tasks must not be null"
            );
        }

        for (Task task : initialTasks) {
            if (task == null) {
                throw new IllegalArgumentException(
                        "Task must not be null"
                );
            }

            Task existingTask = tasks.putIfAbsent(
                    task.getId(),
                    task
            );

            if (existingTask != null) {
                throw new IllegalArgumentException(
                        "Duplicate task ID: " + task.getId()
                );
            }

            nextId = Math.max(
                    nextId,
                    task.getId() + 1
            );
        }
    }

    public Task addTask(String description) {
        Task task = new Task(nextId, description);
        nextId++;

        tasks.put(task.getId(), task);
        return task;
    }

    public List<Task> getAllTasks() {
        return List.copyOf(tasks.values());
    }

    public Task findTaskById(int id) {
        Task task = tasks.get(id);

        if (task == null) {
            throw new IllegalArgumentException("Task not found: " + id);
        }

        return task;
    }

    public Task updateTask(int id, String newDescription) {
        Task task = findTaskById(id);
        task.updateDescription(newDescription);
        return task;
    }

    public Task deleteTask(int id) {
        Task removedTask = tasks.remove(id);

        if (removedTask == null) {
            throw new IllegalArgumentException("Task not found: " + id);
        }

        return removedTask;
    }

    public Task markTaskInProgress(int id) {
        return changeTaskStatus(id, TaskStatus.IN_PROGRESS);
    }

    public Task markTaskDone(int id) {
        return changeTaskStatus(id, TaskStatus.DONE);
    }

    private Task changeTaskStatus(int id, TaskStatus newStatus) {
        Task task = findTaskById(id);
        task.changeStatus(newStatus);
        return task;
    }

    public List<Task> getTasksByStatus(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status must not be null");
        }

        List<Task> filteredTasks = new ArrayList<>();

        for (Task task : tasks.values()) {
            if (task.getStatus() == status) {
                filteredTasks.add(task);
            }
        }

        return List.copyOf(filteredTasks);
    }
}