package com.nova.assistant;

import com.nova.models.Task;
import com.nova.services.BrowserService;
import com.nova.services.SystemInfoService;
import com.nova.services.WeatherService;
import com.nova.storage.ChatRepository;
import com.nova.storage.JsonStorage;
import com.nova.storage.NoteRepository;
import com.nova.storage.ReminderRepository;
import com.nova.storage.SettingsRepository;
import com.nova.storage.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssistantEngineTest {

    @TempDir
    Path tempDir;

    private AssistantEngine engine;
    private NoteRepository noteRepository;
    private TaskRepository taskRepository;
    private ChatRepository chatRepository;

    @BeforeEach
    void setUp() {
        JsonStorage storage = new JsonStorage(tempDir);
        noteRepository = new NoteRepository(storage);
        taskRepository = new TaskRepository(storage);
        ReminderRepository reminderRepository = new ReminderRepository(storage);
        SettingsRepository settingsRepository = new SettingsRepository(storage);
        chatRepository = new ChatRepository(storage);

        BrowserService safeStubBrowser = new BrowserService() {
            @Override
            protected ActionResult browseUri(String url, String successMessage) {
                return new ActionResult(true, successMessage);
            }
        };

        CommandProcessor processor = new CommandProcessor(
                noteRepository,
                taskRepository,
                reminderRepository,
                settingsRepository,
                safeStubBrowser,
                new WeatherService(),
                new SystemInfoService(),
                new ResponseGenerator()
        );

        engine = new AssistantEngine(
                new IntentDetector(),
                processor,
                chatRepository,
                settingsRepository,
                null
        );
    }

    @Test
    void processesCoreExampleCommands() {
        var greeting = engine.handleUserMessage("Good morning");
        assertEquals(IntentDetector.Intent.GREETING, greeting.resolvedIntent());

        var identity = engine.handleUserMessage("What is your name?");
        assertEquals(IntentDetector.Intent.IDENTITY, identity.resolvedIntent());
        assertTrue(identity.responseText().contains("CYBERA AI"));

        var calc = engine.handleUserMessage("Calculate 250 * 45");
        assertEquals(IntentDetector.Intent.CALCULATE, calc.resolvedIntent());
        assertTrue(calc.responseText().contains("11250"));

        var conv = engine.handleUserMessage("Convert 10 kilometers to miles");
        assertEquals(IntentDetector.Intent.CONVERT_UNITS, conv.resolvedIntent());
        assertTrue(conv.responseText().contains("6.2137"));

        var pwd = engine.handleUserMessage("Generate a password");
        assertEquals(IntentDetector.Intent.GENERATE_PASSWORD, pwd.resolvedIntent());
        assertTrue(pwd.responseText().contains("Strength:"));

        var web = engine.handleUserMessage("Open Google");
        assertEquals(IntentDetector.Intent.OPEN_WEBSITE, web.resolvedIntent());
        assertTrue(web.responseText().contains("google.com"));

        var search = engine.handleUserMessage("Search Java tutorials");
        assertEquals(IntentDetector.Intent.WEB_SEARCH, search.resolvedIntent());
        assertTrue(search.responseText().contains("Java tutorials"));
    }

    @Test
    void createsNotesAndListsTasksAndHandlesUnknownAndExit() {
        var noteOutcome = engine.handleUserMessage("Create a note: Finish Java Swing portfolio");
        assertEquals(IntentDetector.Intent.CREATE_NOTE, noteOutcome.resolvedIntent());
        assertEquals(1, noteRepository.count());

        taskRepository.save(new Task("Demo Task", "Check", Task.Priority.HIGH, "2026-12-10"));
        var tasksOutcome = engine.handleUserMessage("Show my tasks");
        assertEquals(IntentDetector.Intent.SHOW_TASKS, tasksOutcome.resolvedIntent());
        assertTrue(tasksOutcome.responseText().contains("Demo Task"));

        var unknownOutcome = engine.handleUserMessage("blargle flargle xyz");
        assertEquals(IntentDetector.Intent.UNKNOWN, unknownOutcome.resolvedIntent());

        var invalidCalc = engine.handleUserMessage("Calculate 10 / 0");
        assertTrue(invalidCalc.responseText().contains("Division by zero"));

        var exitOutcome = engine.handleUserMessage("Exit");
        assertTrue(exitOutcome.shouldExit());
        assertFalse(chatRepository.findAll().isEmpty());
    }

    @Test
    void rejectsUnsafeApplicationsInBrowserService() {
        BrowserService bs = new BrowserService();
        BrowserService.ActionResult res = bs.openApplication("rm -rf /");
        assertFalse(res.success());
        assertTrue(res.message().contains("allowlist") || res.message().contains("Windows"));
    }
}
