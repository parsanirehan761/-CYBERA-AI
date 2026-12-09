package com.nova.storage;

import com.nova.models.Note;
import com.nova.models.Reminder;
import com.nova.models.Task;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonStorageAndRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void recoversGracefullyFromEmptyAndMalformedJsonFiles() throws Exception {
        JsonStorage storage = new JsonStorage(tempDir);

        Path emptyFile = tempDir.resolve("empty.json");
        Files.writeString(emptyFile, "", StandardCharsets.UTF_8);
        List<String> emptyRead = storage.read("empty.json", List.class, ArrayList::new);
        assertTrue(emptyRead.isEmpty());

        Path corruptFile = tempDir.resolve("notes.json");
        Files.writeString(corruptFile, "{ invalid json !!!", StandardCharsets.UTF_8);
        NoteRepository repo = new NoteRepository(storage);
        assertEquals(0, repo.count());
        assertTrue(Files.list(tempDir).anyMatch(p -> p.getFileName().toString().contains(".corrupt.")));
    }

    @Test
    void persistsNoteCrudAcrossRepositoryReload() {
        JsonStorage storage = new JsonStorage(tempDir);
        NoteRepository repo1 = new NoteRepository(storage);

        Note note = new Note("Architecture", "Layered OOP structure", "Work");
        note.setPinned(true);
        repo1.save(note);
        assertEquals(1, repo1.count());

        // Reload from disk
        NoteRepository repo2 = new NoteRepository(new JsonStorage(tempDir));
        assertEquals(1, repo2.count());
        assertEquals("Architecture", repo2.findAll().get(0).getTitle());
        assertEquals(1, repo2.search("layered", "Work").size());

        note.setTitle("Updated Architecture");
        repo2.save(note);
        assertEquals("Updated Architecture", repo2.findById(note.getId()).orElseThrow().getTitle());

        assertTrue(repo2.delete(note.getId()));
        assertEquals(0, repo2.count());
    }

    @Test
    void persistsTaskCrudAndStatistics() {
        JsonStorage storage = new JsonStorage(tempDir);
        TaskRepository repo = new TaskRepository(storage);

        Task t1 = new Task("Write tests", "JUnit 5 suite", Task.Priority.HIGH, "2026-12-10");
        Task t2 = new Task("Package JAR", "Maven shade", Task.Priority.LOW, "2026-12-11");
        repo.save(t1);
        repo.save(t2);

        assertEquals(2, repo.totalCount());
        assertEquals(2, repo.pendingCount());
        assertEquals(0, repo.completedCount());

        assertTrue(repo.toggleCompleted(t1.getId()));
        assertEquals(1, repo.completedCount());
        assertEquals(50, repo.completionPercentage());

        TaskRepository reloaded = new TaskRepository(new JsonStorage(tempDir));
        assertEquals(2, reloaded.totalCount());
        assertEquals(1, reloaded.findCompleted().size());
        assertTrue(reloaded.delete(t2.getId()));
        assertFalse(reloaded.findById(t2.getId()).isPresent());
    }

    @Test
    void persistsRemindersAcrossReload() {
        JsonStorage storage = new JsonStorage(tempDir);
        ReminderRepository repo = new ReminderRepository(storage);

        Reminder r = new Reminder("Standup", "Daily sync", "2026-12-10 09:00");
        repo.save(r);

        ReminderRepository reloaded = new ReminderRepository(new JsonStorage(tempDir));
        assertEquals(1, reloaded.findActive().size());
        reloaded.markCompleted(r.getId());
        assertEquals(0, reloaded.findActive().size());
    }
}
