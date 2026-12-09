package com.nova.assistant;

import com.nova.config.AppConfig;
import com.nova.utilities.DateTimeUtil;

import java.util.List;
import java.util.Random;

/**
 * Formats friendly, context-aware assistant responses and maintains light conversational variety.
 */
public class ResponseGenerator {

    private static final List<String> JOKES = List.of(
            "Why do Java programmers wear glasses? Because they don't C#.",
            "A SQL query walks into a bar, walks up to two tables, and asks: \"May I join you?\"",
            "There are 10 types of people in the world: those who understand binary and those who don't.",
            "Why was the developer broke? Because they used up all their cache.",
            "Debugging: being the detective in a crime movie where you are also the murderer."
    );

    private int jokeIndex = new Random().nextInt(JOKES.size());

    public String greeting(String userName) {
        return String.format("%s, %s! I'm %s, ready to help with your tasks, notes, calculations, and quick commands.",
                DateTimeUtil.greetingForTimeOfDay(), userName, AppConfig.APP_NAME);
    }

    public String goodbye(String userName) {
        return "Goodbye, " + userName + "! Your notes, tasks, and chat history are safely saved.";
    }

    public String identity() {
        return String.format("I am %s (%s Edition, v%s) — %s. I run locally in Java with modular productivity tools and optional external AI/Weather integration.",
                AppConfig.APP_NAME, AppConfig.APP_CODENAME, AppConfig.APP_VERSION, AppConfig.APP_TAGLINE);
    }

    public String capabilities() {
        return "Here is what I can do for you:\n"
                + "• Math & Conversions: \"Calculate 250 * 45\", \"Convert 10 kilometers to miles\"\n"
                + "• Notes & Tasks: \"Create a note Buy groceries\", \"Show my tasks\", \"Add task Finish report\"\n"
                + "• Security: \"Generate a password\"\n"
                + "• Web & Apps: \"Open Google\", \"Search Java tutorials\", \"Open Notepad\"\n"
                + "• Time & System: \"What time is it?\", \"What is today's date?\", \"System status\"\n"
                + "• Weather & Fun: \"Weather in London\", \"Tell me a joke\"\n"
                + "• Session: \"Clear chat\", \"Exit\"";
    }

    public String nextJoke() {
        String joke = JOKES.get(jokeIndex % JOKES.size());
        jokeIndex++;
        return joke;
    }

    public String unknownCommand(String rawInput) {
        return "I'm running in local command mode and didn't recognize \"" + rawInput + "\".\n"
                + "Try \"What can you do?\" to see supported commands, or enable an external AI API key in Settings for open-ended conversation.";
    }
}
