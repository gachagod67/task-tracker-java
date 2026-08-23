package dev.roadmap.tasktracker;

import java.util.List;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.ArrayList;

public final class TaskJsonCodec {
    private TaskJsonCodec() {
    }

    public static String toJson(Task task) {
        if (task == null) {
            throw new IllegalArgumentException(
                    "Task must not be null"
            );
        }

        return "{\n"
                + "  \"id\": " + task.getId() + ",\n"
                + "  \"description\": \""
                + escape(task.getDescription()) + "\",\n"
                + "  \"status\": \""
                + task.getStatus().name() + "\",\n"
                + "  \"createdAt\": \""
                + task.getCreatedAt() + "\",\n"
                + "  \"updatedAt\": \""
                + task.getUpdatedAt() + "\"\n"
                + "}";
    }

    public static String toJson(List<Task> tasks) {
        if (tasks == null) {
            throw new IllegalArgumentException(
                    "Tasks must not be null"
            );
        }

        StringBuilder json = new StringBuilder("[");

        if (!tasks.isEmpty()) {
            json.append('\n');
        }

        for (int index = 0; index < tasks.size(); index++) {
            String taskJson = toJson(tasks.get(index))
                    .indent(2)
                    .stripTrailing();

            json.append(taskJson);

            if (index < tasks.size() - 1) {
                json.append(',');
            }

            json.append('\n');
        }

        json.append(']');
        return json.toString();
    }

    private static String escape(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static Task fromJsonObject(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException(
                    "Task JSON must not be blank"
            );
        }

        try {
            int id = extractInt(json, "id");

            String description = extractString(
                    json,
                    "description"
            );

            TaskStatus status = TaskStatus.valueOf(
                    extractString(json, "status")
            );

            LocalDateTime createdAt = LocalDateTime.parse(
                    extractString(json, "createdAt")
            );

            LocalDateTime updatedAt = LocalDateTime.parse(
                    extractString(json, "updatedAt")
            );

            return Task.restore(
                    id,
                    description,
                    status,
                    createdAt,
                    updatedAt
            );
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException(
                    "Invalid task JSON",
                    exception
            );
        }
    }

    private static int extractInt(
            String json,
            String fieldName
    ) {
        Pattern pattern = Pattern.compile(
                "\""
                        + Pattern.quote(fieldName)
                        + "\"\\s*:\\s*(\\d+)"
        );

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new IllegalArgumentException(
                    "Missing integer field: " + fieldName
            );
        }

        return Integer.parseInt(matcher.group(1));
    }

    private static String extractString(
            String json,
            String fieldName
    ) {
        Pattern pattern = Pattern.compile(
                "\""
                        + Pattern.quote(fieldName)
                        + "\"\\s*:\\s*\""
                        + "((?:\\\\.|[^\"\\\\])*)\""
        );

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new IllegalArgumentException(
                    "Missing string field: " + fieldName
            );
        }

        return unescape(matcher.group(1));
    }

    private static String unescape(String value) {
        StringBuilder result = new StringBuilder();
        boolean escaping = false;

        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);

            if (!escaping) {
                if (current == '\\') {
                    escaping = true;
                } else {
                    result.append(current);
                }

                continue;
            }

            switch (current) {
                case '"' -> result.append('"');
                case '\\' -> result.append('\\');
                case 'b' -> result.append('\b');
                case 'f' -> result.append('\f');
                case 'n' -> result.append('\n');
                case 'r' -> result.append('\r');
                case 't' -> result.append('\t');
                default -> throw new IllegalArgumentException(
                        "Invalid JSON escape: \\" + current
                );
            }

            escaping = false;
        }

        if (escaping) {
            throw new IllegalArgumentException(
                    "Incomplete JSON escape"
            );
        }

        return result.toString();
    }
    public static List<Task> fromJson(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException(
                    "Tasks JSON must not be blank"
            );
        }

        String trimmedJson = json.trim();

        if (!trimmedJson.startsWith("[")
                || !trimmedJson.endsWith("]")) {
            throw new IllegalArgumentException(
                    "Tasks JSON must be an array"
            );
        }

        String content = trimmedJson
                .substring(1, trimmedJson.length() - 1)
                .trim();

        if (content.isEmpty()) {
            return List.of();
        }

        List<String> objects = extractJsonObjects(content);
        List<Task> tasks = new ArrayList<>();

        for (String object : objects) {
            tasks.add(fromJsonObject(object));
        }

        return List.copyOf(tasks);
    }

    private static List<String> extractJsonObjects(
            String content
    ) {
        List<String> objects = new ArrayList<>();

        int depth = 0;
        int objectStart = -1;

        boolean inString = false;
        boolean escaping = false;
        boolean expectingObject = true;

        for (int index = 0; index < content.length(); index++) {
            char current = content.charAt(index);

            if (inString) {
                if (escaping) {
                    escaping = false;
                } else if (current == '\\') {
                    escaping = true;
                } else if (current == '"') {
                    inString = false;
                }

                continue;
            }

            if (current == '"') {
                if (depth == 0) {
                    throw new IllegalArgumentException(
                            "String outside JSON object"
                    );
                }

                inString = true;
                continue;
            }

            if (depth > 0) {
                if (current == '{') {
                    depth++;
                } else if (current == '}') {
                    depth--;

                    if (depth == 0) {
                        objects.add(
                                content.substring(
                                        objectStart,
                                        index + 1
                                )
                        );

                        objectStart = -1;
                        expectingObject = false;
                    }
                }

                continue;
            }

            if (Character.isWhitespace(current)) {
                continue;
            }

            if (current == '{') {
                if (!expectingObject) {
                    throw new IllegalArgumentException(
                            "Missing comma between tasks"
                    );
                }

                objectStart = index;
                depth = 1;
                continue;
            }

            if (current == ',') {
                if (expectingObject || objects.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Unexpected comma"
                    );
                }

                expectingObject = true;
                continue;
            }

            throw new IllegalArgumentException(
                    "Unexpected character in task array: "
                            + current
            );
        }

        if (depth != 0 || inString) {
            throw new IllegalArgumentException(
                    "Incomplete JSON object"
            );
        }

        if (expectingObject && !objects.isEmpty()) {
            throw new IllegalArgumentException(
                    "Trailing comma is not allowed"
            );
        }

        return objects;
    }
}