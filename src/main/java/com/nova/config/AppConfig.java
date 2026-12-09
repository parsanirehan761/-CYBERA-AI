package com.nova.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Central application configuration, branding constants, color palette,
 * and environment/dot-env credential resolution.
 */
public final class AppConfig {

    public static final String APP_NAME = "CYBERA AI";
    public static final String APP_CODENAME = "CYBERA AI";
    public static final String APP_TAGLINE = "Your Personal Smart Assistant";
    public static final String APP_VERSION = "1.0.0";

    // Theme Color Palette
    public static final String COLOR_BG_HEX = "#10131C";
    public static final String COLOR_SIDEBAR_HEX = "#171C29";
    public static final String COLOR_CARD_HEX = "#1B2130";
    public static final String COLOR_CARD_ALT_HEX = "#232A3D";
    public static final String COLOR_PRIMARY_HEX = "#6C8CFF";
    public static final String COLOR_ACCENT_HEX = "#9B7BFF";
    public static final String COLOR_SUCCESS_HEX = "#48C78E";
    public static final String COLOR_WARNING_HEX = "#F5BE55";
    public static final String COLOR_DANGER_HEX = "#EF6B73";
    public static final String COLOR_TEXT_HEX = "#F4F5FA";
    public static final String COLOR_TEXT_SECONDARY_HEX = "#9BA4B5";

    private static final Map<String, String> DOT_ENV = loadDotEnv();

    private AppConfig() {
    }

    /**
     * Resolves the persistent local data directory in a portable, non-hardcoded way.
     */
    public static Path getDataDirectory() {
        String override = getEnv("CYBERA_DATA_DIR");
        if (override == null || override.isBlank()) {
            override = getEnv("NOVA_DATA_DIR");
        }
        if (override != null && !override.isBlank()) {
            return Paths.get(override.trim());
        }
        return Paths.get(System.getProperty("user.home"), ".cybera-ai", "data");
    }

    /**
     * Looks up a configuration value from OS environment variables first,
     * then falls back to a local .env file in the working directory.
     */
    public static String getEnv(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        String sysVal = System.getenv(key);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String envVal = DOT_ENV.get(key);
        return (envVal != null && !envVal.isBlank()) ? envVal.trim() : null;
    }

    public static String getWeatherApiKey() {
        return getEnv("OPENWEATHER_API_KEY");
    }

    public static String getAiApiKey() {
        String value = getEnv("CYBERA_AI_API_KEY");
        return value != null ? value : getEnv("NOVA_AI_API_KEY");
    }

    public static String getAiEndpoint() {
        String endpoint = getEnv("CYBERA_AI_ENDPOINT");
        if (endpoint == null) {
            endpoint = getEnv("NOVA_AI_ENDPOINT");
        }
        return endpoint != null ? endpoint : "https://api.openai.com/v1/chat/completions";
    }

    public static String getAiModel() {
        String model = getEnv("CYBERA_AI_MODEL");
        if (model == null) {
            model = getEnv("NOVA_AI_MODEL");
        }
        return model != null ? model : "gpt-4o-mini";
    }

    private static Map<String, String> loadDotEnv() {
        Path envFile = Paths.get(".env");
        if (!Files.exists(envFile) || !Files.isRegularFile(envFile)) {
            return Collections.emptyMap();
        }
        Map<String, String> values = new HashMap<>();
        try {
            List<String> lines = Files.readAllLines(envFile, StandardCharsets.UTF_8);
            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int idx = line.indexOf('=');
                if (idx <= 0) {
                    continue;
                }
                String key = line.substring(0, idx).trim();
                String val = line.substring(idx + 1).trim();
                if ((val.startsWith("\"") && val.endsWith("\""))
                        || (val.startsWith("'") && val.endsWith("'"))) {
                    if (val.length() >= 2) {
                        val = val.substring(1, val.length() - 1);
                    }
                }
                values.put(key, val);
            }
        } catch (IOException ignored) {
            // Silently fall back to OS environment variables
        }
        return Collections.unmodifiableMap(values);
    }
}
