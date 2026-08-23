package dev.roadmap.tasktracker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class TaskFileStore {
    private final Path filePath;

    public TaskFileStore(String fileName) {
        this.filePath = Path.of(fileName);
    }

    public void initialize() {
        try {
            if (Files.notExists(filePath)) {
                Files.writeString(
                        filePath,
                        "[]",
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE_NEW
                );
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not initialize task storage",
                    exception
            );
        }
    }

    public String readJson() {
        initialize();

        try {
            return Files.readString(
                    filePath,
                    StandardCharsets.UTF_8
            );
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not read task storage",
                    exception
            );
        }
    }

    public void writeJson(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException(
                    "JSON must not be blank"
            );
        }

        initialize();

        try {
            Files.writeString(
                    filePath,
                    json,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not write task storage",
                    exception
            );
        }
    }
}