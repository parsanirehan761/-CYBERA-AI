package com.nova.assistant;

import com.nova.models.ChatMessage;
import com.nova.services.AiProvider;
import com.nova.storage.ChatRepository;
import com.nova.storage.SettingsRepository;

import java.util.Optional;

/**
 * Coordinates intent detection, local command execution, optional external AI fallback,
 * and persistent chat history recording.
 */
public class AssistantEngine {

    private final IntentDetector intentDetector;
    private final CommandProcessor commandProcessor;
    private final ChatRepository chatRepository;
    private final SettingsRepository settingsRepository;
    private final AiProvider aiProvider;

    public AssistantEngine(IntentDetector intentDetector,
                           CommandProcessor commandProcessor,
                           ChatRepository chatRepository,
                           SettingsRepository settingsRepository,
                           AiProvider aiProvider) {
        this.intentDetector = intentDetector;
        this.commandProcessor = commandProcessor;
        this.chatRepository = chatRepository;
        this.settingsRepository = settingsRepository;
        this.aiProvider = aiProvider;
    }

    public String getStatusLabel() {
        if (aiProvider != null && aiProvider.isConfigured()) {
            return "Online • " + aiProvider.getProviderName();
        }
        return "Online • Local Smart Engine";
    }

    public ChatMessage createWelcomeMessage() {
        String name = settingsRepository.get().getUserName();
        return new ChatMessage(
                ChatMessage.Sender.ASSISTANT,
                "Welcome back, " + name + "! Ask me to calculate expressions, manage notes & tasks, convert units, generate passwords, or type \"What can you do?\" for all commands.",
                "WELCOME"
        );
    }

    /**
     * Processes a user message, persists both user & assistant messages,
     * and returns the structured outcome for the UI.
     */
    public CommandProcessor.CommandOutcome handleUserMessage(String userInput) {
        if (userInput == null || userInput.isBlank()) {
            return CommandProcessor.CommandOutcome.reply(
                    "Please enter a message or command.", IntentDetector.Intent.UNKNOWN);
        }

        String trimmed = userInput.trim();
        ChatMessage userMessage = new ChatMessage(ChatMessage.Sender.USER, trimmed);
        chatRepository.add(userMessage);

        IntentDetector.Intent detected = intentDetector.detect(trimmed);
        CommandProcessor.CommandOutcome outcome;

        if (detected == IntentDetector.Intent.UNKNOWN && aiProvider != null && aiProvider.isConfigured()) {
            Optional<String> aiReply = aiProvider.generateReply(
                    chatRepository.findRecent(10), trimmed, settingsRepository.get().getUserName());
            if (aiReply.isPresent()) {
                outcome = CommandProcessor.CommandOutcome.reply(aiReply.get(), IntentDetector.Intent.UNKNOWN);
            } else {
                outcome = commandProcessor.process(detected, trimmed);
            }
        } else {
            outcome = commandProcessor.process(detected, trimmed);
        }

        if (outcome.shouldClearChat()) {
            chatRepository.clear();
            ChatMessage welcome = createWelcomeMessage();
            chatRepository.add(welcome);
        } else {
            ChatMessage replyMsg = new ChatMessage(
                    ChatMessage.Sender.ASSISTANT,
                    outcome.responseText(),
                    outcome.resolvedIntent().name()
            );
            chatRepository.add(replyMsg);
        }

        return outcome;
    }
}
