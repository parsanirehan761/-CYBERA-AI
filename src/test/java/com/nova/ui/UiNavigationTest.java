package com.nova.ui;

import com.nova.assistant.AssistantEngine;
import com.nova.assistant.CommandProcessor;
import com.nova.assistant.IntentDetector;
import com.nova.assistant.ResponseGenerator;
import com.nova.services.BrowserService;
import com.nova.services.SystemInfoService;
import com.nova.services.VoiceService;
import com.nova.services.WeatherService;
import com.nova.storage.ChatRepository;
import com.nova.storage.JsonStorage;
import com.nova.storage.NoteRepository;
import com.nova.storage.ReminderRepository;
import com.nova.storage.SettingsRepository;
import com.nova.storage.TaskRepository;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class UiNavigationTest {

    @TempDir
    Path tempDir;

    @Test
    void constructsAndNavigatesAllThirteenModulesOnEdt() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "Skipping Swing frame test in headless environment");

        SwingUtilities.invokeAndWait(() -> assertDoesNotThrow(() -> {
            Theme.installLookAndFeel();
            JsonStorage storage = new JsonStorage(tempDir);
            SettingsRepository settingsRepo = new SettingsRepository(storage);
            ChatRepository chatRepo = new ChatRepository(storage);
            NoteRepository noteRepo = new NoteRepository(storage);
            TaskRepository taskRepo = new TaskRepository(storage);
            ReminderRepository reminderRepo = new ReminderRepository(storage);

            SystemInfoService sysInfo = new SystemInfoService();
            WeatherService weather = new WeatherService();
            VoiceService voice = new VoiceService();
            AssistantEngine engine = new AssistantEngine(
                    new IntentDetector(),
                    new CommandProcessor(noteRepo, taskRepo, reminderRepo, settingsRepo,
                            new BrowserService(), weather, sysInfo, new ResponseGenerator()),
                    chatRepo, settingsRepo, null
            );

            MainFrame frame = new MainFrame(settingsRepo, null);
            frame.registerModule("DASHBOARD", "Dashboard", IconFactory.NavIconType.DASHBOARD,
                    new DashboardPanel(settingsRepo, chatRepo, taskRepo, noteRepo, sysInfo, engine, frame::navigateTo));
            frame.registerModule("CHAT", "AI Chat", IconFactory.NavIconType.CHAT,
                    new ChatPanel(engine, chatRepo, settingsRepo, voice, frame::navigateTo, () -> {}));
            frame.registerModule("VOICE", "Voice Assistant", IconFactory.NavIconType.VOICE,
                    new VoicePanel(voice, engine, frame::navigateTo));
            frame.registerModule("CALCULATOR", "Calculator", IconFactory.NavIconType.CALCULATOR, new CalculatorPanel());
            frame.registerModule("NOTES", "Notes", IconFactory.NavIconType.NOTES, new NotesPanel(noteRepo));
            frame.registerModule("TASKS", "Tasks", IconFactory.NavIconType.TASKS, new TasksPanel(taskRepo));
            frame.registerModule("REMINDERS", "Reminders", IconFactory.NavIconType.REMINDERS, new ReminderPanel(reminderRepo));
            frame.registerModule("WEATHER", "Weather", IconFactory.NavIconType.WEATHER, new WeatherPanel(weather, settingsRepo));
            frame.registerModule("PASSWORD", "Password Generator", IconFactory.NavIconType.PASSWORD, new PasswordGeneratorPanel());
            frame.registerModule("CONVERTER", "Unit Converter", IconFactory.NavIconType.CONVERTER, new UnitConverterPanel());
            frame.registerModule("HISTORY", "Chat History", IconFactory.NavIconType.HISTORY,
                    new ChatHistoryPanel(chatRepo, frame::navigateTo));
            frame.registerModule("SETTINGS", "Settings", IconFactory.NavIconType.SETTINGS,
                    new SettingsPanel(settingsRepo, frame::refreshAllVisible));
            frame.registerModule("ABOUT", "About", IconFactory.NavIconType.ABOUT, new AboutPanel(sysInfo));

            for (String key : new String[]{
                    "DASHBOARD", "CHAT", "VOICE", "CALCULATOR", "NOTES", "TASKS",
                    "REMINDERS", "WEATHER", "PASSWORD", "CONVERTER", "HISTORY", "SETTINGS", "ABOUT"
            }) {
                frame.navigateTo(key);
            }
            voice.shutdown();
            frame.dispose();
        }));
    }
}
