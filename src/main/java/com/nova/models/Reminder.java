package com.nova.models;

import com.nova.utilities.DateTimeUtil;

import java.util.UUID;

/**
 * Represents a scheduled reminder with target date-time and trigger status.
 */
public class Reminder {

    private String id;
    private String title;
    private String message;
    private String remindAt; // yyyy-MM-dd HH:mm
    private boolean completed;
    private boolean triggered;
    private String createdAt;

    public Reminder() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = DateTimeUtil.nowIso();
    }

    public Reminder(String title, String message, String remindAt) {
        this();
        this.title = title;
        this.message = message;
        this.remindAt = remindAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title != null ? title : "";
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message != null ? message : "";
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRemindAt() {
        return remindAt != null ? remindAt : "";
    }

    public void setRemindAt(String remindAt) {
        this.remindAt = remindAt;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isTriggered() {
        return triggered;
    }

    public void setTriggered(boolean triggered) {
        this.triggered = triggered;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
