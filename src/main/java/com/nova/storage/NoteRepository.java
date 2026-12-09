package com.nova.storage;

import com.google.gson.reflect.TypeToken;
import com.nova.models.Note;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Persistent repository for user notes.
 */
public class NoteRepository {

    private static final String FILE_NAME = "notes.json";
    private static final Type LIST_TYPE = new TypeToken<ArrayList<Note>>() { }.getType();

    private final JsonStorage storage;
    private final List<Note> notes;

    public NoteRepository(JsonStorage storage) {
        this.storage = storage;
        this.notes = new ArrayList<>(storage.read(FILE_NAME, LIST_TYPE, ArrayList::new));
    }

    public synchronized List<Note> findAll() {
        return notes.stream()
                .sorted(Comparator.comparing(Note::isPinned).reversed()
                        .thenComparing(Note::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    public synchronized Optional<Note> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return notes.stream().filter(n -> id.equals(n.getId())).findFirst();
    }

    public synchronized List<Note> search(String query, String category) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String cat = category == null ? "All" : category.trim();
        return findAll().stream()
                .filter(n -> "All".equalsIgnoreCase(cat) || n.getCategory().equalsIgnoreCase(cat))
                .filter(n -> needle.isEmpty()
                        || n.getTitle().toLowerCase(Locale.ROOT).contains(needle)
                        || n.getContent().toLowerCase(Locale.ROOT).contains(needle)
                        || n.getCategory().toLowerCase(Locale.ROOT).contains(needle))
                .collect(Collectors.toList());
    }

    public synchronized List<String> getCategories() {
        List<String> categories = new ArrayList<>();
        categories.add("All");
        notes.stream()
                .map(Note::getCategory)
                .distinct()
                .sorted(String::compareToIgnoreCase)
                .forEach(categories::add);
        return categories;
    }

    public synchronized Note save(Note note) {
        if (note == null) {
            throw new IllegalArgumentException("Note must not be null");
        }
        Optional<Note> existing = findById(note.getId());
        note.touchUpdatedAt();
        if (existing.isPresent()) {
            int idx = notes.indexOf(existing.get());
            notes.set(idx, note);
        } else {
            notes.add(note);
        }
        persist();
        return note;
    }

    public synchronized boolean delete(String id) {
        boolean removed = notes.removeIf(n -> n.getId().equals(id));
        if (removed) {
            persist();
        }
        return removed;
    }

    public synchronized int count() {
        return notes.size();
    }

    private void persist() {
        storage.write(FILE_NAME, notes);
    }
}
