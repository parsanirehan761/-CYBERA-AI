package com.nova.models;

import com.nova.utilities.DateTimeUtil;

import java.util.UUID;

/**
 * Represents a task with priority, due date, and completion state.
 */
public class Task {

    public enum Priority {
        HIGH,
        MEDIUM,
        LOW
    }

    private String id;
    private String title;
    private String description;
    private Priority priority;
    private String dueDate; // yyyy-MM-dd
    private boolean completed;
    private String createdAt;
    private String completedAt;

    public Task() {
        this.id = UUID.randomUUID().toString();
        this.priority = Priority.MEDIUM;
        this.createdAt = DateTimeUtil.nowIso();
    }

    public Task(String title, String description, Priority priority, String dueDate) {
        this();
        this.title = title;
        this.description = description;
        this.priority = priority != null ? priority : Priority.MEDIUM;
        this.dueDate = dueDate;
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

    public String getDescription() {
        return description != null ? description : "";
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priority getPriority() {
        return priority != null ? priority : Priority.MEDIUM;
    }

    public void setPriority(Priority priority) {
        this.priority = priority != null ? priority : Priority.MEDIUM;
    }

    public String getDueDate() {
        return dueDate != null ? dueDate : "";
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
        this.completedAt = completed ? DateTimeUtil.nowIso() : null;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(String completedAt) {
        this.completedAt = completedAt;
    }
}
