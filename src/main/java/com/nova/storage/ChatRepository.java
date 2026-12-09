package com.nova.storage;

import com.google.gson.reflect.TypeToken;
import com.nova.models.ChatMessage;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Persistent repository for chat messages.
 */
public class ChatRepository {

    private static final String FILE_NAME = "chat_history.json";
    private static final Type LIST_TYPE = new TypeToken<ArrayList<ChatMessage>>() { }.getType();

    private final JsonStorage storage;
    private final List<ChatMessage> messages;

    public ChatRepository(JsonStorage storage) {
        this.storage = storage;
        this.messages = new ArrayList<>(storage.read(FILE_NAME, LIST_TYPE, ArrayList::new));
    }

    public synchronized List<ChatMessage> findAll() {
        return new ArrayList<>(messages);
    }

    public synchronized List<ChatMessage> findRecent(int limit) {
        if (limit <= 0 || messages.isEmpty()) {
            return List.of();
        }
        int start = Math.max(0, messages.size() - limit);
        return new ArrayList<>(messages.subList(start, messages.size()));
    }

    public synchronized List<ChatMessage> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        return messages.stream()
                .filter(m -> m.getContent().toLowerCase(Locale.ROOT).contains(needle)
                        || m.getSender().name().toLowerCase(Locale.ROOT).contains(needle))
                .collect(Collectors.toList());
    }

    public synchronized void add(ChatMessage message) {
        if (message == null) {
            return;
        }
        messages.add(message);
        persist();
    }

    public synchronized void clear() {
        messages.clear();
        persist();
    }

    public synchronized int count() {
        return messages.size();
    }

    private void persist() {
        storage.write(FILE_NAME, messages);
    }
}
