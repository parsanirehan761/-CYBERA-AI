package com.nova.assistant;

import com.nova.models.Note;
import com.nova.models.Reminder;
import com.nova.models.Task;
import com.nova.services.BrowserService;
import com.nova.services.SystemInfoService;
import com.nova.services.WeatherService;
import com.nova.storage.NoteRepository;
import com.nova.storage.ReminderRepository;
import com.nova.storage.SettingsRepository;
import com.nova.storage.TaskRepository;
import com.nova.utilities.Calculator;
import com.nova.utilities.DateTimeUtil;
import com.nova.utilities.PasswordGenerator;
import com.nova.utilities.UnitConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Routes detected intents to the appropriate domain service, repository, or utility.
 */
public class CommandProcessor {

    public record CommandOutcome(
            String responseText,
            IntentDetector.Intent resolvedIntent,
            String navigationTarget,
            boolean shouldClearChat,
            boolean shouldExit
    ) {
        public static CommandOutcome reply(String text, IntentDetector.Intent intent) {
            return new CommandOutcome(text, intent, null, false, false);
        }

        public static CommandOutcome navigate(String text, IntentDetector.Intent intent, String targetPanel) {
            return new CommandOutcome(text, intent, targetPanel, false, false);
        }
    }

    private static final Pattern CONVERSION_PATTERN = Pattern.compile(
            "(-?\\d+(?:\\.\\d+)?)\\s+([a-zA-Z°]+)\\s+(?:to|in)\\s+([a-zA-Z°]+)",
            Pattern.CASE_INSENSITIVE
    );

    private final NoteRepository noteRepository;
    private final TaskRepository taskRepository;
    private final ReminderRepository reminderRepository;
    private final SettingsRepository settingsRepository;
    private final BrowserService browserService;
    private final WeatherService weatherService;
    private final SystemInfoService systemInfoService;
    private final ResponseGenerator responseGenerator;

    private IntentDetector.Intent lastIntent = IntentDetector.Intent.UNKNOWN;
    private String lastCalculatedValue = null;

    public CommandProcessor(NoteRepository noteRepository,
                            TaskRepository taskRepository,
                            ReminderRepository reminderRepository,
                            SettingsRepository settingsRepository,
                            BrowserService browserService,
                            WeatherService weatherService,
                            SystemInfoService systemInfoService,
                            ResponseGenerator responseGenerator) {
        this.noteRepository = noteRepository;
        this.taskRepository = taskRepository;
        this.reminderRepository = reminderRepository;
        this.settingsRepository = settingsRepository;
        this.browserService = browserService;
        this.weatherService = weatherService;
        this.systemInfoService = systemInfoService;
        this.responseGenerator = responseGenerator;
    }

    public CommandOutcome process(IntentDetector.Intent intent, String rawInput) {
        String userName = settingsRepository.get().getUserName();
        IntentDetector.Intent effectiveIntent = intent;

        if (intent == IntentDetector.Intent.FOLLOW_UP_ANOTHER) {
            if (lastIntent == IntentDetector.Intent.JOKE) {
                effectiveIntent = IntentDetector.Intent.JOKE;
            } else if (lastIntent == IntentDetector.Intent.GENERATE_PASSWORD) {
                effectiveIntent = IntentDetector.Intent.GENERATE_PASSWORD;
            }
        }

        CommandOutcome outcome = switch (effectiveIntent) {
            case GREETING -> CommandOutcome.reply(responseGenerator.greeting(userName), effectiveIntent);
            case GOODBYE -> CommandOutcome.reply(responseGenerator.goodbye(userName), effectiveIntent);
            case IDENTITY -> CommandOutcome.reply(responseGenerator.identity(), effectiveIntent);
            case CAPABILITIES -> CommandOutcome.reply(responseGenerator.capabilities(), effectiveIntent);
            case TIME -> CommandOutcome.reply(
                    "The current time is " + LocalTime.now().format(DateTimeUtil.DISPLAY_TIME) + ".", effectiveIntent);
            case DATE -> CommandOutcome.reply(
                    "Today is " + LocalDate.now().format(DateTimeUtil.DISPLAY_DATE) + ".", effectiveIntent);
            case CALCULATE -> handleCalculate(rawInput);
            case OPEN_WEBSITE -> handleOpenWebsite(rawInput);
            case WEB_SEARCH -> handleWebSearch(rawInput);
            case OPEN_APP -> handleOpenApp(rawInput);
            case CREATE_NOTE -> handleCreateNote(rawInput);
            case SHOW_NOTES -> handleShowNotes();
            case CREATE_TASK -> handleCreateTask(rawInput);
            case SHOW_TASKS -> handleShowTasks();
            case SHOW_REMINDERS -> handleShowReminders();
            case GENERATE_PASSWORD -> handleGeneratePassword();
            case CONVERT_UNITS -> handleConvertUnits(rawInput);
            case WEATHER -> handleWeather(rawInput);
            case SYSTEM_INFO -> CommandOutcome.reply(systemInfoService.getFormattedSummary(), effectiveIntent);
            case JOKE -> CommandOutcome.reply(responseGenerator.nextJoke(), effectiveIntent);
            case CLEAR_CHAT -> new CommandOutcome("Chat history cleared.", effectiveIntent, null, true, false);
            case EXIT -> new CommandOutcome("Closing CYBERA AI. See you soon, " + userName + "!", effectiveIntent, null, false, true);
            case FOLLOW_UP_ANOTHER, UNKNOWN -> CommandOutcome.reply(responseGenerator.unknownCommand(rawInput), IntentDetector.Intent.UNKNOWN);
        };

        lastIntent = outcome.resolvedIntent();
        return outcome;
    }

    private CommandOutcome handleCalculate(String rawInput) {
        String expr = rawInput.trim();
        expr = expr.replaceFirst("(?i)^(calculate|compute|eval|evaluate|math|what is)\\s+", "").trim();
        if (expr.endsWith("?")) {
            expr = expr.substring(0, expr.length() - 1).trim();
        }
        if (lastCalculatedValue != null && expr.toLowerCase(Locale.ROOT).contains("ans")) {
            expr = expr.replaceAll("(?i)\\bans\\b", lastCalculatedValue);
        }
        try {
            double result = Calculator.evaluate(expr);
            String formatted = Calculator.formatResult(result);
            lastCalculatedValue = formatted;
            return CommandOutcome.reply(expr + " = " + formatted, IntentDetector.Intent.CALCULATE);
        } catch (IllegalArgumentException e) {
            return CommandOutcome.reply("Calculation error: " + e.getMessage(), IntentDetector.Intent.CALCULATE);
        }
    }

    private CommandOutcome handleOpenWebsite(String rawInput) {
        String target = rawInput.trim().replaceFirst("(?i)^open\\s+", "").trim();
        BrowserService.ActionResult result = browserService.openWebsite(target);
        return CommandOutcome.reply(result.message(), IntentDetector.Intent.OPEN_WEBSITE);
    }

    private CommandOutcome handleWebSearch(String rawInput) {
        String query = rawInput.trim()
                .replaceFirst("(?i)^(search\\s+for|search|google|look\\s+up)\\s+", "").trim();
        BrowserService.ActionResult result = browserService.searchWeb(query);
        return CommandOutcome.reply(result.message(), IntentDetector.Intent.WEB_SEARCH);
    }

    private CommandOutcome handleOpenApp(String rawInput) {
        String app = rawInput.trim().replaceFirst("(?i)^open\\s+", "").trim();
        // Allow navigating directly to internal modules via chat too
        String lower = app.toLowerCase(Locale.ROOT);
        if (lower.contains("calculator module")) {
            return CommandOutcome.navigate("Opening Calculator module.", IntentDetector.Intent.OPEN_APP, "CALCULATOR");
        }
        if (lower.contains("notes")) {
            return CommandOutcome.navigate("Opening Notes module.", IntentDetector.Intent.OPEN_APP, "NOTES");
        }
        if (lower.contains("tasks")) {
            return CommandOutcome.navigate("Opening Tasks module.", IntentDetector.Intent.OPEN_APP, "TASKS");
        }
        if (lower.contains("reminders")) {
            return CommandOutcome.navigate("Opening Reminders module.", IntentDetector.Intent.OPEN_APP, "REMINDERS");
        }
        if (lower.contains("weather")) {
            return CommandOutcome.navigate("Opening Weather module.", IntentDetector.Intent.OPEN_APP, "WEATHER");
        }
        if (lower.contains("settings")) {
            return CommandOutcome.navigate("Opening Settings.", IntentDetector.Intent.OPEN_APP, "SETTINGS");
        }

        BrowserService.ActionResult result = browserService.openApplication(app);
        return CommandOutcome.reply(result.message(), IntentDetector.Intent.OPEN_APP);
    }

    private CommandOutcome handleCreateNote(String rawInput) {
        String body = rawInput.trim()
                .replaceFirst("(?i)^(create\\s+a\\s+note|create\\s+note|new\\s+note|add\\s+note|take\\s+a\\s+note|save\\s+note)[:\\s]*", "")
                .trim();
        if (body.isEmpty()) {
            return CommandOutcome.navigate(
                    "Opening the Notes Manager so you can write and organize your note. (Tip: you can also type \"Create a note: Buy coffee\".)",
                    IntentDetector.Intent.CREATE_NOTE,
                    "NOTES"
            );
        }
        String title = body.length() > 36 ? body.substring(0, 36) + "..." : body;
        Note note = new Note(title, body, "Quick Chat");
        noteRepository.save(note);
        return CommandOutcome.reply("Saved note \"" + note.getTitle() + "\" in category Quick Chat.", IntentDetector.Intent.CREATE_NOTE);
    }

    private CommandOutcome handleShowNotes() {
        List<Note> notes = noteRepository.findAll();
        if (notes.isEmpty()) {
            return CommandOutcome.reply("You don't have any saved notes yet. Say \"Create a note <text>\" or open the Notes tab.",
                    IntentDetector.Intent.SHOW_NOTES);
        }
        StringBuilder sb = new StringBuilder("Your recent notes (" + notes.size() + " total):\n");
        int limit = Math.min(5, notes.size());
        for (int i = 0; i < limit; i++) {
            Note n = notes.get(i);
            sb.append("• ").append(n.getTitle()).append(" [").append(n.getCategory()).append("]\n");
        }
        return CommandOutcome.reply(sb.toString().trim(), IntentDetector.Intent.SHOW_NOTES);
    }

    private CommandOutcome handleCreateTask(String rawInput) {
        String title = rawInput.trim()
                .replaceFirst("(?i)^(add\\s+a\\s+task|add\\s+task|create\\s+task|new\\s+task)[:\\s]*", "")
                .trim();
        if (title.isEmpty()) {
            return CommandOutcome.navigate(
                    "Opening the Task Manager so you can add a new task with priority and due date.",
                    IntentDetector.Intent.CREATE_TASK,
                    "TASKS"
            );
        }
        Task task = new Task(title, "Added via Assistant Chat", Task.Priority.MEDIUM,
                LocalDate.now().format(DateTimeUtil.SHORT_DATE));
        taskRepository.save(task);
        return CommandOutcome.reply("Added task: \"" + task.getTitle() + "\" (Medium priority, due today).",
                IntentDetector.Intent.CREATE_TASK);
    }

    private CommandOutcome handleShowTasks() {
        List<Task> pending = taskRepository.findPending();
        long completed = taskRepository.completedCount();
        if (pending.isEmpty()) {
            return CommandOutcome.reply(
                    "You have 0 pending tasks (" + completed + " completed). Great job!",
                    IntentDetector.Intent.SHOW_TASKS);
        }
        StringBuilder sb = new StringBuilder(
                String.format("Pending tasks (%d pending, %d completed):\n", pending.size(), completed));
        int limit = Math.min(6, pending.size());
        for (int i = 0; i < limit; i++) {
            Task t = pending.get(i);
            sb.append("• [").append(t.getPriority()).append("] ").append(t.getTitle());
            if (!t.getDueDate().isBlank()) {
                sb.append(" (due ").append(t.getDueDate()).append(")");
            }
            sb.append("\n");
        }
        return CommandOutcome.reply(sb.toString().trim(), IntentDetector.Intent.SHOW_TASKS);
    }

    private CommandOutcome handleShowReminders() {
        List<Reminder> active = reminderRepository.findActive();
        if (active.isEmpty()) {
            return CommandOutcome.reply("You have no active reminders. Open the Reminders tab to schedule one.",
                    IntentDetector.Intent.SHOW_REMINDERS);
        }
        StringBuilder sb = new StringBuilder("Upcoming reminders (" + active.size() + "):\n");
        int limit = Math.min(5, active.size());
        for (int i = 0; i < limit; i++) {
            Reminder r = active.get(i);
            sb.append("• ").append(r.getTitle()).append(" at ").append(r.getRemindAt()).append("\n");
        }
        return CommandOutcome.reply(sb.toString().trim(), IntentDetector.Intent.SHOW_REMINDERS);
    }

    private CommandOutcome handleGeneratePassword() {
        String pwd = PasswordGenerator.generate(16, true, true, true, true);
        return CommandOutcome.reply(
                "Generated a 16-character secure password:\n" + pwd + "\n(Strength: " + PasswordGenerator.evaluateStrength(pwd) + ")",
                IntentDetector.Intent.GENERATE_PASSWORD
        );
    }

    private CommandOutcome handleConvertUnits(String rawInput) {
        Matcher matcher = CONVERSION_PATTERN.matcher(rawInput);
        if (!matcher.find()) {
            return CommandOutcome.reply(
                    "Please use a format like \"Convert 10 kilometers to miles\" or \"Convert 25 celsius to fahrenheit\".",
                    IntentDetector.Intent.CONVERT_UNITS);
        }
        try {
            double value = Double.parseDouble(matcher.group(1));
            String from = normalizeUnit(matcher.group(2));
            String to = normalizeUnit(matcher.group(3));

            UnitConverter.ConversionType type = resolveConversionType(from, to);
            if (type == null) {
                return CommandOutcome.reply(
                        "Unsupported conversion (" + matcher.group(2) + " → " + matcher.group(3)
                                + "). Supported: km↔miles, kg↔lbs, celsius↔fahrenheit, meters↔feet.",
                        IntentDetector.Intent.CONVERT_UNITS);
            }
            return CommandOutcome.reply(UnitConverter.formatConversion(value, type), IntentDetector.Intent.CONVERT_UNITS);
        } catch (NumberFormatException e) {
            return CommandOutcome.reply("Could not parse the numeric value for conversion.", IntentDetector.Intent.CONVERT_UNITS);
        }
    }

    private CommandOutcome handleWeather(String rawInput) {
        if (!weatherService.isConfigured()) {
            return CommandOutcome.navigate(
                    "Weather API key is not configured yet. Opening the Weather module for setup instructions.",
                    IntentDetector.Intent.WEATHER,
                    "WEATHER"
            );
        }
        String city = settingsRepository.get().getDefaultCity();
        Matcher m = Pattern.compile("(?i)(?:weather|forecast|temperature)\\s+(?:in|for|at)\\s+(.+)").matcher(rawInput.trim());
        if (m.find()) {
            city = m.group(1).replace("?", "").trim();
        }
        WeatherService.WeatherData data = weatherService.fetchWeather(city, settingsRepository.get().getTemperatureUnit());
        if (!data.success()) {
            return CommandOutcome.reply(data.errorMessage(), IntentDetector.Intent.WEATHER);
        }
        String reply = String.format("Weather in %s, %s: %.1f%s (%s), Humidity %d%%, Wind %.1f %s.",
                data.city(), data.country(), data.temperature(), data.unitSymbol(),
                data.description(), data.humidity(), data.windSpeed(), data.windUnit());
        return CommandOutcome.reply(reply, IntentDetector.Intent.WEATHER);
    }

    private String normalizeUnit(String unit) {
        String u = unit.toLowerCase(Locale.ROOT).replace("°", "");
        return switch (u) {
            case "km", "kilometer", "kilometers", "kilometre", "kilometres" -> "km";
            case "mi", "mile", "miles" -> "miles";
            case "kg", "kilogram", "kilograms" -> "kg";
            case "lb", "lbs", "pound", "pounds" -> "lbs";
            case "c", "celsius", "centigrade" -> "c";
            case "f", "fahrenheit" -> "f";
            case "m", "meter", "meters", "metre", "metres" -> "m";
            case "ft", "foot", "feet" -> "ft";
            default -> u;
        };
    }

    private UnitConverter.ConversionType resolveConversionType(String from, String to) {
        if ("km".equals(from) && "miles".equals(to)) return UnitConverter.ConversionType.KM_TO_MILES;
        if ("miles".equals(from) && "km".equals(to)) return UnitConverter.ConversionType.MILES_TO_KM;
        if ("kg".equals(from) && "lbs".equals(to)) return UnitConverter.ConversionType.KG_TO_LBS;
        if ("lbs".equals(from) && "kg".equals(to)) return UnitConverter.ConversionType.LBS_TO_KG;
        if ("c".equals(from) && "f".equals(to)) return UnitConverter.ConversionType.CELSIUS_TO_FAHRENHEIT;
        if ("f".equals(from) && "c".equals(to)) return UnitConverter.ConversionType.FAHRENHEIT_TO_CELSIUS;
        if ("m".equals(from) && "ft".equals(to)) return UnitConverter.ConversionType.METERS_TO_FEET;
        if ("ft".equals(from) && "m".equals(to)) return UnitConverter.ConversionType.FEET_TO_METERS;
        return null;
    }
}
