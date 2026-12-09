package com.nova.app;

import com.nova.assistant.AssistantEngine;
import com.nova.assistant.CommandProcessor;
import com.nova.assistant.IntentDetector;
import com.nova.assistant.ResponseGenerator;
import com.nova.config.AppConfig;
import com.nova.models.Note;
import com.nova.models.Reminder;
import com.nova.models.Task;
import com.nova.models.UserSettings;
import com.nova.services.AiProvider;
import com.nova.services.BrowserService;
import com.nova.services.OpenAiCompatibleProvider;
import com.nova.services.ReminderService;
import com.nova.services.SystemInfoService;
import com.nova.services.VoiceService;
import com.nova.services.WeatherService;
import com.nova.storage.ChatRepository;
import com.nova.storage.JsonStorage;
import com.nova.storage.NoteRepository;
import com.nova.storage.ReminderRepository;
import com.nova.storage.SettingsRepository;
import com.nova.storage.TaskRepository;
import com.nova.ui.AboutPanel;
import com.nova.ui.CalculatorPanel;
import com.nova.ui.ChatHistoryPanel;
import com.nova.ui.ChatPanel;
import com.nova.ui.DashboardPanel;
import com.nova.ui.IconFactory;
import com.nova.ui.MainFrame;
import com.nova.ui.NotesPanel;
import com.nova.ui.PasswordGeneratorPanel;
import com.nova.ui.ReminderPanel;
import com.nova.ui.SettingsPanel;
import com.nova.ui.TasksPanel;
import com.nova.ui.Theme;
import com.nova.ui.UnitConverterPanel;
import com.nova.ui.VoicePanel;
import com.nova.ui.WeatherPanel;
import com.nova.utilities.DateTimeUtil;

import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Application composition root: wires repositories, services, assistant engine,
 * demo seed data, background reminder scheduler, and all 13 Swing modules.
 */
public class NovaApplication {

    private final JsonStorage storage;
    private final SettingsRepository settingsRepository;
    private final ChatRepository chatRepository;
    private final NoteRepository noteRepository;
    private final TaskRepository taskRepository;
    private final ReminderRepository reminderRepository;

    private final SystemInfoService systemInfoService;
    private final BrowserService browserService;
    private final WeatherService weatherService;
    private final VoiceService voiceService;
    private final ReminderService reminderService;
    private final AssistantEngine assistantEngine;

    private MainFrame mainFrame;

    public NovaApplication() {
        this.storage = new JsonStorage(AppConfig.getDataDirectory());
        this.settingsRepository = new SettingsRepository(storage);
        this.chatRepository = new ChatRepository(storage);
        this.noteRepository = new NoteRepository(storage);
        this.taskRepository = new TaskRepository(storage);
        this.reminderRepository = new ReminderRepository(storage);

        this.systemInfoService = new SystemInfoService();
        this.browserService = new BrowserService();
        this.weatherService = new WeatherService();
        this.voiceService = new VoiceService();
        this.reminderService = new ReminderService(reminderRepository);

        AiProvider aiProvider = new OpenAiCompatibleProvider(settingsRepository);
        IntentDetector intentDetector = new IntentDetector();
        ResponseGenerator responseGenerator = new ResponseGenerator();
        CommandProcessor commandProcessor = new CommandProcessor(
                noteRepository,
                taskRepository,
                reminderRepository,
                settingsRepository,
                browserService,
                weatherService,
                systemInfoService,
                responseGenerator
        );
        this.assistantEngine = new AssistantEngine(
                intentDetector, commandProcessor, chatRepository, settingsRepository, aiProvider);

        seedDemoDataIfNeeded();
    }

    public void start() {
        Theme.installLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            mainFrame = new MainFrame(settingsRepository, this::shutdown);
            registerAllModules(mainFrame);
            mainFrame.navigateTo("DASHBOARD");
            mainFrame.setVisible(true);

            reminderService.setOnReminderDue(reminder ->
                    SwingUtilities.invokeLater(() -> mainFrame.showReminderAlert(reminder)));
            reminderService.start();
        });
    }

    private void registerAllModules(MainFrame frame) {
        DashboardPanel dashboardPanel = new DashboardPanel(
                settingsRepository, chatRepository, taskRepository, noteRepository,
                systemInfoService, assistantEngine, frame::navigateTo);
        ChatPanel chatPanel = new ChatPanel(
                assistantEngine, chatRepository, settingsRepository, voiceService,
                frame::navigateTo, this::requestExit);
        VoicePanel voicePanel = new VoicePanel(voiceService, assistantEngine, frame::navigateTo);
        CalculatorPanel calculatorPanel = new CalculatorPanel();
        NotesPanel notesPanel = new NotesPanel(noteRepository);
        TasksPanel tasksPanel = new TasksPanel(taskRepository);
        ReminderPanel reminderPanel = new ReminderPanel(reminderRepository);
        WeatherPanel weatherPanel = new WeatherPanel(weatherService, settingsRepository);
        PasswordGeneratorPanel passwordPanel = new PasswordGeneratorPanel();
        UnitConverterPanel converterPanel = new UnitConverterPanel();
        ChatHistoryPanel historyPanel = new ChatHistoryPanel(chatRepository, frame::navigateTo);
        SettingsPanel settingsPanel = new SettingsPanel(settingsRepository, frame::refreshAllVisible);
        AboutPanel aboutPanel = new AboutPanel(systemInfoService);

        frame.registerModule("DASHBOARD", "Dashboard", IconFactory.NavIconType.DASHBOARD, dashboardPanel);
        frame.registerModule("CHAT", "AI Chat", IconFactory.NavIconType.CHAT, chatPanel);
        frame.registerModule("VOICE", "Voice Assistant", IconFactory.NavIconType.VOICE, voicePanel);
        frame.registerModule("CALCULATOR", "Calculator", IconFactory.NavIconType.CALCULATOR, calculatorPanel);
        frame.registerModule("NOTES", "Notes", IconFactory.NavIconType.NOTES, notesPanel);
        frame.registerModule("TASKS", "Tasks", IconFactory.NavIconType.TASKS, tasksPanel);
        frame.registerModule("REMINDERS", "Reminders", IconFactory.NavIconType.REMINDERS, reminderPanel);
        frame.registerModule("WEATHER", "Weather", IconFactory.NavIconType.WEATHER, weatherPanel);
        frame.registerModule("PASSWORD", "Password Generator", IconFactory.NavIconType.PASSWORD, passwordPanel);
        frame.registerModule("CONVERTER", "Unit Converter", IconFactory.NavIconType.CONVERTER, converterPanel);
        frame.registerModule("HISTORY", "Chat History", IconFactory.NavIconType.HISTORY, historyPanel);
        frame.registerModule("SETTINGS", "Settings", IconFactory.NavIconType.SETTINGS, settingsPanel);
        frame.registerModule("ABOUT", "About", IconFactory.NavIconType.ABOUT, aboutPanel);
    }

    private void seedDemoDataIfNeeded() {
        UserSettings settings = settingsRepository.get();
        if (settings.isDemoDataSeeded()) {
            return;
        }

        if (noteRepository.count() == 0) {
            Note welcomeNote = new Note(
                    "Welcome to CYBERA AI",
                    "Use this workspace to capture ideas, organize study/work notes, and search them anytime.\n"
                            + "All notes are saved locally in JSON format.",
                    "General"
            );
            welcomeNote.setPinned(true);
            noteRepository.save(welcomeNote);

            noteRepository.save(new Note(
                    "Java Portfolio Highlights",
                    "Demonstrates OOP, Swing + FlatLaf dark UI, Gson persistence, SecureRandom, ScheduledExecutorService, and JUnit 5 tests.",
                    "Work"
            ));
        }

        if (taskRepository.totalCount() == 0) {
            String today = LocalDate.now().format(DateTimeUtil.SHORT_DATE);
            taskRepository.save(new Task(
                    "Explore CYBERA AI Chat Commands",
                    "Try 'Calculate 250 * 45' or 'Convert 10 kilometers to miles' in AI Chat.",
                    Task.Priority.HIGH,
                    today
            ));
            taskRepository.save(new Task(
                    "Configure Optional Weather API Key",
                    "Set OPENWEATHER_API_KEY in .env if live weather forecasts are needed.",
                    Task.Priority.MEDIUM,
                    today
            ));
            Task completedSample = new Task(
                    "Launch CYBERA AI Desktop Workspace",
                    "Initial setup verified.",
                    Task.Priority.LOW,
                    today
            );
            completedSample.setCompleted(true);
            taskRepository.save(completedSample);
        }

        if (reminderRepository.findAll().isEmpty()) {
            String upcoming = LocalDateTime.now().plusHours(2).format(DateTimeUtil.INPUT_DATE_TIME);
            reminderRepository.save(new Reminder(
                    "Daily Project Check-in",
                    "Review pending tasks and backup notes.",
                    upcoming
            ));
        }

        if (chatRepository.count() == 0) {
            chatRepository.add(assistantEngine.createWelcomeMessage());
        }

        settings.setDemoDataSeeded(true);
        settingsRepository.save(settings);
    }

    private void requestExit() {
        shutdown();
        if (mainFrame != null) {
            mainFrame.dispose();
        }
        System.exit(0);
    }

    public void shutdown() {
        reminderService.shutdown();
        voiceService.shutdown();
    }
}
