package com.nova.models;

import com.nova.utilities.DateTimeUtil;

import java.util.UUID;

/**
 * Represents a single chat message between the user and CYBERA AI.
 */
public class ChatMessage {

    public enum Sender {
        USER,
        ASSISTANT,
        SYSTEM
    }

    private String id;
    private Sender sender;
    private String content;
    private String timestamp;
    private String intentTag;

    public ChatMessage() {
        this.id = UUID.randomUUID().toString();
        this.timestamp = DateTimeUtil.nowIso();
    }

    public ChatMessage(Sender sender, String content) {
        this(sender, content, null);
    }

    public ChatMessage(Sender sender, String content, String intentTag) {
        this.id = UUID.randomUUID().toString();
        this.sender = sender;
        this.content = content;
        this.timestamp = DateTimeUtil.nowIso();
        this.intentTag = intentTag;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Sender getSender() {
        return sender != null ? sender : Sender.ASSISTANT;
    }

    public void setSender(Sender sender) {
        this.sender = sender;
    }

    public String getContent() {
        return content != null ? content : "";
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getIntentTag() {
        return intentTag;
    }

    public void setIntentTag(String intentTag) {
        this.intentTag = intentTag;
    }
}
