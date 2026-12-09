package com.nova.storage;

import com.nova.models.UserSettings;

/**
 * Persistent repository for user preferences.
 */
public class SettingsRepository {

    private static final String FILE_NAME = "settings.json";

    private final JsonStorage storage;
    private UserSettings settings;

    public SettingsRepository(JsonStorage storage) {
        this.storage = storage;
        this.settings = storage.read(FILE_NAME, UserSettings.class, UserSettings::new);
    }

    public synchronized UserSettings get() {
        return settings;
    }

    public synchronized void save(UserSettings updated) {
        if (updated == null) {
            throw new IllegalArgumentException("Settings must not be null");
        }
        this.settings = updated;
        storage.write(FILE_NAME, updated);
    }
}
