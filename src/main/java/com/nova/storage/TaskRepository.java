package com.nova.storage;

import com.google.gson.reflect.TypeToken;
import com.nova.models.Task;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Persistent repository for tasks with filtering and statistics.
 */
public class TaskRepository {

    private static final String FILE_NAME = "tasks.json";
    private static final Type LIST_TYPE = new TypeToken<ArrayList<Task>>() { }.getType();

    private final JsonStorage storage;
    private final List<Task> tasks;

    public TaskRepository(JsonStorage storage) {
        this.storage = storage;
        this.tasks = new ArrayList<>(storage.read(FILE_NAME, LIST_TYPE, ArrayList::new));
    }

    public synchronized List<Task> findAll() {
        return tasks.stream()
                .sorted(Comparator.comparing(Task::isCompleted)
                        .thenComparing(t -> t.getPriority().ordinal())
                        .thenComparing(Task::getDueDate))
                .collect(Collectors.toList());
    }

    public synchronized List<Task> findPending() {
        return findAll().stream().filter(t -> !t.isCompleted()).collect(Collectors.toList());
    }

    public synchronized List<Task> findCompleted() {
        return findAll().stream().filter(Task::isCompleted).collect(Collectors.toList());
    }

    public synchronized List<Task> search(String query, String priorityFilter, Boolean completedFilter) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return findAll().stream()
                .filter(t -> completedFilter == null || t.isCompleted() == completedFilter)
                .filter(t -> priorityFilter == null || "All".equalsIgnoreCase(priorityFilter)
                        || t.getPriority().name().equalsIgnoreCase(priorityFilter))
                .filter(t -> needle.isEmpty()
                        || t.getTitle().toLowerCase(Locale.ROOT).contains(needle)
                        || t.getDescription().toLowerCase(Locale.ROOT).contains(needle))
                .collect(Collectors.toList());
    }

    public synchronized Optional<Task> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return tasks.stream().filter(t -> id.equals(t.getId())).findFirst();
    }

    public synchronized Task save(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task must not be null");
        }
        Optional<Task> existing = findById(task.getId());
        if (existing.isPresent()) {
            tasks.set(tasks.indexOf(existing.get()), task);
        } else {
            tasks.add(task);
        }
        persist();
        return task;
    }

    public synchronized boolean toggleCompleted(String id) {
        Optional<Task> existing = findById(id);
        if (existing.isPresent()) {
            Task task = existing.get();
            task.setCompleted(!task.isCompleted());
            persist();
            return true;
        }
        return false;
    }

    public synchronized boolean delete(String id) {
        boolean removed = tasks.removeIf(t -> t.getId().equals(id));
        if (removed) {
            persist();
        }
        return removed;
    }

    public synchronized int totalCount() {
        return tasks.size();
    }

    public synchronized long completedCount() {
        return tasks.stream().filter(Task::isCompleted).count();
    }

    public synchronized long pendingCount() {
        return tasks.stream().filter(t -> !t.isCompleted()).count();
    }

    public synchronized int completionPercentage() {
        if (tasks.isEmpty()) {
            return 0;
        }
        return (int) Math.round((completedCount() * 100.0) / tasks.size());
    }

    private void persist() {
        storage.write(FILE_NAME, tasks);
    }
}
