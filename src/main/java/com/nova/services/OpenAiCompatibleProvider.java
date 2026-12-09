package com.nova.services;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nova.config.AppConfig;
import com.nova.models.ChatMessage;
import com.nova.storage.SettingsRepository;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Optional OpenAI-compatible HTTP client.
 * Reads API keys exclusively from environment variables or .env (CYBERA_AI_API_KEY).
 */
public class OpenAiCompatibleProvider implements AiProvider {

    private static final Logger LOGGER = Logger.getLogger(OpenAiCompatibleProvider.class.getName());

    private final SettingsRepository settingsRepository;
    private final HttpClient httpClient;
    private final Gson gson = new Gson();

    public OpenAiCompatibleProvider(SettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public boolean isConfigured() {
        String key = AppConfig.getAiApiKey();
        return settingsRepository.get().isExternalAiEnabled() && key != null && !key.isBlank();
    }

    @Override
    public String getProviderName() {
        String model = settingsRepository.get().getAiModel();
        return "External AI (" + model + ")";
    }

    @Override
    public Optional<String> generateReply(List<ChatMessage> recentHistory, String userMessage, String userName) {
        if (!isConfigured()) {
            return Optional.empty();
        }
        String apiKey = AppConfig.getAiApiKey();
        String endpoint = settingsRepository.get().getAiEndpoint();
        if (endpoint.isBlank()) {
            endpoint = AppConfig.getAiEndpoint();
        }
        String model = settingsRepository.get().getAiModel();
        if (model.isBlank()) {
            model = AppConfig.getAiModel();
        }

        try {
            JsonObject payload = new JsonObject();
            payload.addProperty("model", model);
            payload.addProperty("temperature", 0.6);

            JsonArray messages = new JsonArray();
            JsonObject systemMsg = new JsonObject();
            systemMsg.addProperty("role", "system");
            systemMsg.addProperty("content",
                    "You are CYBERA AI, a helpful, concise desktop personal assistant for " + userName + ".");
            messages.add(systemMsg);

            int start = Math.max(0, recentHistory.size() - 6);
            for (int i = start; i < recentHistory.size(); i++) {
                ChatMessage msg = recentHistory.get(i);
                if (msg.getSender() == ChatMessage.Sender.SYSTEM) {
                    continue;
                }
                JsonObject item = new JsonObject();
                item.addProperty("role", msg.getSender() == ChatMessage.Sender.USER ? "user" : "assistant");
                item.addProperty("content", msg.getContent());
                messages.add(item);
            }

            JsonObject current = new JsonObject();
            current.addProperty("role", "user");
            current.addProperty("content", userMessage);
            messages.add(current);

            payload.add("messages", messages);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(payload)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                LOGGER.log(Level.WARNING, "External AI API returned HTTP {0}", response.statusCode());
                return Optional.empty();
            }

            JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray choices = root.getAsJsonArray("choices");
            if (choices != null && !choices.isEmpty()) {
                JsonObject messageObj = choices.get(0).getAsJsonObject().getAsJsonObject("message");
                if (messageObj != null && messageObj.has("content")) {
                    return Optional.of(messageObj.get("content").getAsString().trim());
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "External AI request failed; falling back to local engine.", e);
        }
        return Optional.empty();
    }
}
