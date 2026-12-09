package com.nova.models;

import com.nova.utilities.DateTimeUtil;

import java.util.UUID;

/**
 * Represents a persistent user note with category and timestamps.
 */
public class Note {

    private String id;
    private String title;
    private String content;
    private String category;
    private boolean pinned;
    private String createdAt;
    private String updatedAt;

    public Note() {
        this.id = UUID.randomUUID().toString();
        this.category = "General";
        String now = DateTimeUtil.nowIso();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Note(String title, String content, String category) {
        this();
        this.title = title;
        this.content = content;
        if (category != null && !category.isBlank()) {
            this.category = category.trim();
        }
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

    public String getContent() {
        return content != null ? content : "";
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCategory() {
        return category != null && !category.isBlank() ? category : "General";
    }

    public void setCategory(String category) {
        this.category = (category != null && !category.isBlank()) ? category.trim() : "General";
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void touchUpdatedAt() {
        this.updatedAt = DateTimeUtil.nowIso();
    }

    @Override
    public String toString() {
        return (pinned ? "★ " : "") + getTitle();
    }
}
