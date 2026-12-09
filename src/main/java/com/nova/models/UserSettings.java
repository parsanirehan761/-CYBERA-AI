package com.nova.models;

/**
 * Persistent user preferences and optional external integration settings.
 */
public class UserSettings {

    private String userName = "Alex";
    private String defaultCity = "London";
    private String temperatureUnit = "metric"; // metric (C) or imperial (F)
    private boolean voiceAutoSpeak = false;
    private boolean soundNotifications = true;
    private boolean externalAiEnabled = false;
    private String aiEndpoint = "";
    private String aiModel = "gpt-4o-mini";
    private boolean demoDataSeeded = false;

    public String getUserName() {
        return userName != null && !userName.isBlank() ? userName : "User";
    }

    public void setUserName(String userName) {
        this.userName = (userName != null && !userName.isBlank()) ? userName.trim() : "User";
    }

    public String getDefaultCity() {
        return defaultCity != null && !defaultCity.isBlank() ? defaultCity : "London";
    }

    public void setDefaultCity(String defaultCity) {
        this.defaultCity = (defaultCity != null && !defaultCity.isBlank()) ? defaultCity.trim() : "London";
    }

    public String getTemperatureUnit() {
        return "imperial".equalsIgnoreCase(temperatureUnit) ? "imperial" : "metric";
    }

    public void setTemperatureUnit(String temperatureUnit) {
        this.temperatureUnit = "imperial".equalsIgnoreCase(temperatureUnit) ? "imperial" : "metric";
    }

    public boolean isVoiceAutoSpeak() {
        return voiceAutoSpeak;
    }

    public void setVoiceAutoSpeak(boolean voiceAutoSpeak) {
        this.voiceAutoSpeak = voiceAutoSpeak;
    }

    public boolean isSoundNotifications() {
        return soundNotifications;
    }

    public void setSoundNotifications(boolean soundNotifications) {
        this.soundNotifications = soundNotifications;
    }

    public boolean isExternalAiEnabled() {
        return externalAiEnabled;
    }

    public void setExternalAiEnabled(boolean externalAiEnabled) {
        this.externalAiEnabled = externalAiEnabled;
    }

    public String getAiEndpoint() {
        return aiEndpoint != null ? aiEndpoint : "";
    }

    public void setAiEndpoint(String aiEndpoint) {
        this.aiEndpoint = aiEndpoint != null ? aiEndpoint.trim() : "";
    }

    public String getAiModel() {
        return aiModel != null && !aiModel.isBlank() ? aiModel : "gpt-4o-mini";
    }

    public void setAiModel(String aiModel) {
        this.aiModel = (aiModel != null && !aiModel.isBlank()) ? aiModel.trim() : "gpt-4o-mini";
    }

    public boolean isDemoDataSeeded() {
        return demoDataSeeded;
    }

    public void setDemoDataSeeded(boolean demoDataSeeded) {
        this.demoDataSeeded = demoDataSeeded;
    }
}
