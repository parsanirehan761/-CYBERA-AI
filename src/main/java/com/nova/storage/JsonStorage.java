package com.nova.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Safe local JSON persistence layer using Gson.
 * Protects against empty/malformed files by backing up corrupted files
 * and using atomic-style writes to prevent partial file corruption.
 */
public class JsonStorage {

    private static final Logger LOGGER = Logger.getLogger(JsonStorage.class.getName());
    private final Gson gson;
    private final Path baseDirectory;

    public JsonStorage(Path baseDirectory) {
        this.baseDirectory = baseDirectory;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        ensureDirectoryExists();
    }

    public Path getBaseDirectory() {
        return baseDirectory;
    }

    public Path resolveFile(String fileName) {
        return baseDirectory.resolve(fileName);
    }

    /**
     * Reads JSON from the given file into the target type.
     * Returns fallbackSupplier.get() if the file is missing, empty, or malformed.
     */
    public synchronized <T> T read(String fileName, Type typeOfT, Supplier<T> fallbackSupplier) {
        Path file = resolveFile(fileName);
        if (!Files.exists(file)) {
            return fallbackSupplier.get();
        }
        try {
            String raw = Files.readString(file, StandardCharsets.UTF_8);
            if (raw == null || raw.isBlank()) {
                return fallbackSupplier.get();
            }
            T parsed = gson.fromJson(raw, typeOfT);
            return parsed != null ? parsed : fallbackSupplier.get();
        } catch (JsonParseException | IOException e) {
            LOGGER.log(Level.WARNING, "Failed to read JSON file " + file + "; backing up and using default.", e);
            backupCorruptFile(file);
            return fallbackSupplier.get();
        }
    }

    /**
     * Safely writes an object as pretty-printed JSON using a temporary file first.
     */
    public synchronized void write(String fileName, Object data) {
        ensureDirectoryExists();
        Path target = resolveFile(fileName);
        Path temp = resolveFile(fileName + ".tmp");
        try {
            String json = gson.toJson(data);
            Files.writeString(temp, json, StandardCharsets.UTF_8);
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to write JSON file " + target, e);
            throw new StorageException("Could not save data to " + target.getFileName(), e);
        } finally {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
            }
        }
    }

    private void ensureDirectoryExists() {
        try {
            if (!Files.exists(baseDirectory)) {
                Files.createDirectories(baseDirectory);
            }
        } catch (IOException e) {
            throw new StorageException("Could not create data directory: " + baseDirectory, e);
        }
    }

    private void backupCorruptFile(Path file) {
        try {
            if (Files.exists(file)) {
                Path backup = file.resolveSibling(file.getFileName().toString() + ".corrupt." + System.currentTimeMillis() + ".bak");
                Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            LOGGER.log(Level.WARNING, "Unable to back up corrupt file " + file, ex);
        }
    }

    public static class StorageException extends RuntimeException {
        public StorageException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
