# Task Tracker CLI

A dependency-free Java command-line application for tracking tasks in a local JSON file.

This project is a solution to the [Task Tracker project on roadmap.sh](https://roadmap.sh/projects/task-tracker).

## Features

- Add, update, and delete tasks
- Mark tasks as in progress or done
- List every task or filter by status
- Persist tasks to `tasks.json` in the current directory
- Restore IDs, statuses, and timestamps between runs
- Handle invalid commands, IDs, statuses, and malformed JSON gracefully

## Requirements

- JDK 25
- Maven 3.9 or an IDE with Maven support

No third-party libraries or frameworks are used.

## Build

```bash
mvn clean compile
```

## Usage

Run commands from the project directory:

```bash
java -cp target/classes dev.roadmap.tasktracker.Main add "Buy groceries"
java -cp target/classes dev.roadmap.tasktracker.Main update 1 "Buy groceries and cook dinner"
java -cp target/classes dev.roadmap.tasktracker.Main mark-in-progress 1
java -cp target/classes dev.roadmap.tasktracker.Main mark-done 1
java -cp target/classes dev.roadmap.tasktracker.Main delete 1

java -cp target/classes dev.roadmap.tasktracker.Main list
java -cp target/classes dev.roadmap.tasktracker.Main list todo
java -cp target/classes dev.roadmap.tasktracker.Main list in-progress
java -cp target/classes dev.roadmap.tasktracker.Main list done
```

Descriptions containing spaces must be wrapped in quotes.

## Task data

Each task contains:

- `id`: unique numeric identifier
- `description`: non-blank task description
- `status`: `TODO`, `IN_PROGRESS`, or `DONE`
- `createdAt`: creation timestamp
- `updatedAt`: timestamp of the latest change

The application creates `tasks.json` automatically when it does not exist.

## Project structure

```text
src/main/java/dev/roadmap/tasktracker/
├── Main.java
├── Task.java
├── TaskStatus.java
├── TaskManager.java
├── TaskFileStore.java
└── TaskJsonCodec.java
```

- `Task` models and validates task data.
- `TaskManager` implements task operations and ID management.
- `TaskFileStore` reads and writes UTF-8 JSON files.
- `TaskJsonCodec` serializes and deserializes tasks without external libraries.
- `Main` parses CLI arguments, routes commands, and handles errors.
