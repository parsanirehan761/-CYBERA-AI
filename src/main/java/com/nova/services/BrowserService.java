package com.nova.services;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Safely opens approved websites, search queries, and allowlisted desktop applications.
 * Never executes arbitrary user input as a shell command.
 */
public class BrowserService {

    public record ActionResult(boolean success, String message) {
    }

    private static final Map<String, String> KNOWN_SITES = Map.of(
            "google", "https://www.google.com",
            "youtube", "https://www.youtube.com",
            "github", "https://www.github.com",
            "wikipedia", "https://www.wikipedia.org",
            "stackoverflow", "https://stackoverflow.com"
    );

    // Strictly allowlisted local Windows/desktop GUI applications (no shell interpreters)
    private static final Map<String, List<String>> WINDOWS_APP_ALLOWLIST = Map.of(
            "notepad", List.of("notepad.exe"),
            "calculator", List.of("calc.exe"),
            "calc", List.of("calc.exe"),
            "paint", List.of("mspaint.exe"),
            "mspaint", List.of("mspaint.exe"),
            "explorer", List.of("explorer.exe")
    );

    public ActionResult openWebsite(String siteKeyOrUrl) {
        if (siteKeyOrUrl == null || siteKeyOrUrl.isBlank()) {
            return new ActionResult(false, "Please specify a website to open.");
        }
        String normalized = siteKeyOrUrl.trim().toLowerCase(Locale.ROOT);
        String url = KNOWN_SITES.getOrDefault(normalized, null);
        if (url == null) {
            if (normalized.startsWith("https://") || normalized.startsWith("http://")) {
                url = siteKeyOrUrl.trim();
            } else {
                return new ActionResult(false, "Unsupported website '" + siteKeyOrUrl + "'. Try Google, YouTube, or GitHub.");
            }
        }
        return browseUri(url, "Opened " + url + " in your default browser.");
    }

    public ActionResult searchWeb(String query) {
        if (query == null || query.isBlank()) {
            return new ActionResult(false, "Please provide a search query.");
        }
        String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        String url = "https://www.google.com/search?q=" + encoded;
        return browseUri(url, "Searching Google for \"" + query.trim() + "\" in your browser.");
    }

    public ActionResult openApplication(String appName) {
        if (appName == null || appName.isBlank()) {
            return new ActionResult(false, "Please specify an application name.");
        }
        String key = appName.trim().toLowerCase(Locale.ROOT);
        if (!isWindows()) {
            return new ActionResult(false, "Launching local system apps is currently configured for Windows 10/11.");
        }
        List<String> command = WINDOWS_APP_ALLOWLIST.get(key);
        if (command == null) {
            return new ActionResult(false,
                    "'" + appName.trim() + "' is not in the safe application allowlist (supported: Notepad, Calculator, Paint, Explorer).");
        }
        try {
            new ProcessBuilder(command).start();
            return new ActionResult(true, "Launched " + capitalize(key) + ".");
        } catch (IOException e) {
            return new ActionResult(false, "Could not launch " + key + ": " + e.getMessage());
        }
    }

    public List<String> getSupportedApps() {
        return List.of("Notepad", "Calculator", "Paint", "Explorer");
    }

    protected ActionResult browseUri(String url, String successMessage) {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            return new ActionResult(false, "Desktop browser launch is not supported in this environment. URL: " + url);
        }
        try {
            Desktop.getDesktop().browse(URI.create(url));
            return new ActionResult(true, successMessage);
        } catch (IOException | IllegalArgumentException e) {
            return new ActionResult(false, "Failed to open browser: " + e.getMessage());
        }
    }

    private boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    private String capitalize(String s) {
        if (s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
