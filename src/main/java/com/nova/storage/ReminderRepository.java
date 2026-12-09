package com.nova.storage;

import com.google.gson.reflect.TypeToken;
import com.nova.models.Reminder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Persistent repository for scheduled reminders.
 */
public class ReminderRepository {

    private static final String FILE_NAME = "reminders.json";
    private static final Type LIST_TYPE = new TypeToken<ArrayList<Reminder>>() { }.getType();

    private final JsonStorage storage;
    private final List<Reminder> reminders;

    public ReminderRepository(JsonStorage storage) {
        this.storage = storage;
        this.reminders = new ArrayList<>(storage.read(FILE_NAME, LIST_TYPE, ArrayList::new));
    }

    public synchronized List<Reminder> findAll() {
        return reminders.stream()
                .sorted(Comparator.comparing(Reminder::isCompleted)
                        .thenComparing(Reminder::getRemindAt))
                .collect(Collectors.toList());
    }

    public synchronized List<Reminder> findActive() {
        return findAll().stream()
                .filter(r -> !r.isCompleted())
                .collect(Collectors.toList());
    }

    public synchronized Optional<Reminder> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return reminders.stream().filter(r -> id.equals(r.getId())).findFirst();
    }

    public synchronized Reminder save(Reminder reminder) {
        if (reminder == null) {
            throw new IllegalArgumentException("Reminder must not be null");
        }
        Optional<Reminder> existing = findById(reminder.getId());
        if (existing.isPresent()) {
            reminders.set(reminders.indexOf(existing.get()), reminder);
        } else {
            reminders.add(reminder);
        }
        persist();
        return reminder;
    }

    public synchronized boolean delete(String id) {
        boolean removed = reminders.removeIf(r -> r.getId().equals(id));
        if (removed) {
            persist();
        }
        return removed;
    }

    public synchronized void markCompleted(String id) {
        findById(id).ifPresent(r -> {
            r.setCompleted(true);
            persist();
        });
    }

    public synchronized void markTriggered(String id) {
        findById(id).ifPresent(r -> {
            r.setTriggered(true);
            persist();
        });
    }

    private void persist() {
        storage.write(FILE_NAME, reminders);
    }
}
