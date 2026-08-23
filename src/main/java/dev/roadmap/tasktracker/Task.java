package dev.roadmap.tasktracker;

import java.time.LocalDateTime;

public class Task {
    private final int id;
    private String description;
    private TaskStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Task(int id, String description) {
        this.id = id;
        this.description = normalizeDescription(description);
        this.status = TaskStatus.TODO;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public void updateDescription(String newDescription) {
        this.description = normalizeDescription(newDescription);
        this.updatedAt = LocalDateTime.now();
    }

    public void changeStatus(TaskStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Status must not be null");
        }

        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    private static String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description must not be blank");
        }

        return description.trim();
    }

    public static Task restore(
            int id,
            String description,
            TaskStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        return new Task(
                id,
                description,
                status,
                createdAt,
                updatedAt
        );
    }

    private Task(
            int id,
            String description,
            TaskStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID must be positive"
            );
        }

        if (status == null) {
            throw new IllegalArgumentException(
                    "Status must not be null"
            );
        }

        if (createdAt == null || updatedAt == null) {
            throw new IllegalArgumentException(
                    "Timestamps must not be null"
            );
        }

        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException(
                    "Updated time must not be before created time"
            );
        }

        this.id = id;
        this.description = normalizeDescription(description);
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
