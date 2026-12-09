package com.nova.services;

import com.nova.models.ChatMessage;

import java.util.List;
import java.util.Optional;

/**
 * Interface for optional external AI language model providers.
 * Allows CYBERA AI to upgrade conversational responses when an API key is configured,
 * while remaining 100% functional offline using its local command engine.
 */
public interface AiProvider {

    boolean isConfigured();

    String getProviderName();

    Optional<String> generateReply(List<ChatMessage> recentHistory, String userMessage, String userName);
}
