package com.nova.services;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.TargetDataLine;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * Provides non-blocking Text-to-Speech (TTS) and Speech-to-Text (STT) services.
 * Uses built-in Windows 10/11 Speech APIs via safe Base64-encoded PowerShell invocation
 * and javax.sound.sampled microphone probing, with graceful error reporting and text fallback.
 */
public class VoiceService {

    public record MicrophoneStatus(boolean available, String message) {
    }

    private final ExecutorService voiceExecutor = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "cybera-voice-worker");
        t.setDaemon(true);
        return t;
    });

    private final AtomicBoolean listening = new AtomicBoolean(false);
    private final AtomicBoolean speaking = new AtomicBoolean(false);
    private final AtomicReference<Process> activeListenProcess = new AtomicReference<>();
    private final AtomicReference<Process> activeSpeakProcess = new AtomicReference<>();

    public boolean isListening() {
        return listening.get();
    }

    public boolean isSpeaking() {
        return speaking.get();
    }

    /**
     * Checks whether a recording microphone is accessible via Java Sound API.
     */
    public MicrophoneStatus checkMicrophone() {
        AudioFormat format = new AudioFormat(16000.0f, 16, 1, true, false);
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
        if (!AudioSystem.isLineSupported(info)) {
            return new MicrophoneStatus(false,
                    "No compatible microphone detected. Please connect a microphone or use text chat.");
        }
        try (TargetDataLine line = (TargetDataLine) AudioSystem.getLine(info)) {
            line.open(format);
            return new MicrophoneStatus(true, "Microphone ready.");
        } catch (LineUnavailableException e) {
            return new MicrophoneStatus(false,
                    "Microphone is unavailable or busy (" + e.getMessage() + "). Check Windows microphone permissions.");
        } catch (SecurityException e) {
            return new MicrophoneStatus(false,
                    "Microphone permission denied (" + e.getMessage() + "). Enable microphone access in Windows Privacy Settings.");
        }
    }

    /**
     * Speaks text asynchronously without blocking the Swing Event Dispatch Thread.
     */
    public void speakAsync(String text, Runnable onStarted, Runnable onFinished, Consumer<String> onError) {
        if (text == null || text.isBlank()) {
            return;
        }
        stopSpeaking();

        voiceExecutor.submit(() -> {
            if (!isWindows()) {
                if (onError != null) {
                    onError.accept("Built-in System.Speech TTS requires Windows 10/11. See README for FreeTTS setup.");
                }
                return;
            }
            speaking.set(true);
            if (onStarted != null) {
                onStarted.run();
            }
            try {
                // Clean markdown-like bullets/symbols so speech sounds natural
                String cleanText = text
                        .replace("•", ",")
                        .replace("→", " to ")
                        .replaceAll("[*`#_]", "")
                        .trim();
                if (cleanText.length() > 800) {
                    cleanText = cleanText.substring(0, 800);
                }

                // Pass spoken text via environment variable to avoid any script injection
                String script = "Add-Type -AssemblyName System.Speech; "
                        + "$s = New-Object System.Speech.Synthesis.SpeechSynthesizer; "
                        + "$s.Rate = 0; "
                        + "$s.Speak($env:CYBERA_TTS_TEXT);";

                ProcessBuilder pb = buildPowerShellCommand(script);
                pb.environment().put("CYBERA_TTS_TEXT", cleanText);
                Process proc = pb.start();
                activeSpeakProcess.set(proc);
                proc.waitFor();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                if (onError != null) {
                    onError.accept("Text-to-speech failed: " + e.getMessage());
                }
            } finally {
                activeSpeakProcess.set(null);
                speaking.set(false);
                if (onFinished != null) {
                    onFinished.run();
                }
            }
        });
    }

    public void stopSpeaking() {
        Process proc = activeSpeakProcess.getAndSet(null);
        if (proc != null && proc.isAlive()) {
            proc.destroyForcibly();
        }
        speaking.set(false);
    }

    /**
     * Listens for one spoken phrase asynchronously using Windows Speech Recognition
     * after verifying microphone availability and permissions.
     */
    public void startListeningAsync(Consumer<String> onRecognized,
                                    Consumer<String> onError,
                                    Runnable onFinished) {
        if (listening.get()) {
            return;
        }
        listening.set(true);
        voiceExecutor.submit(() -> {
            try {
                MicrophoneStatus mic = checkMicrophone();
                if (!mic.available()) {
                    if (onError != null) {
                        onError.accept(mic.message());
                    }
                    return;
                }
                if (!isWindows()) {
                    if (onError != null) {
                        onError.accept("Built-in Speech Recognition requires Windows 10/11. Falling back to text chat.");
                    }
                    return;
                }

                String script = "Add-Type -AssemblyName System.Speech; "
                        + "$rec = New-Object System.Speech.Recognition.SpeechRecognitionEngine; "
                        + "$rec.LoadGrammar((New-Object System.Speech.Recognition.DictationGrammar)); "
                        + "$rec.SetInputToDefaultAudioDevice(); "
                        + "$res = $rec.Recognize([TimeSpan]::FromSeconds(8)); "
                        + "if ($res -ne $null -and $res.Text) { [Console]::Out.WriteLine($res.Text) } "
                        + "$rec.Dispose();";

                ProcessBuilder pb = buildPowerShellCommand(script);
                pb.redirectErrorStream(true);
                Process proc = pb.start();
                activeListenProcess.set(proc);

                StringBuilder output = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (!line.isBlank()) {
                            output.append(line.trim()).append(' ');
                        }
                    }
                }
                int exitCode = proc.waitFor();
                String recognized = output.toString().trim();

                if (!listening.get()) {
                    return; // Stopped manually by user
                }
                if (exitCode != 0 && recognized.isEmpty()) {
                    if (onError != null) {
                        onError.accept("Windows Speech Recognition could not initialize. "
                                + "Verify a speech language pack is enabled in Windows Settings, or use text input.");
                    }
                } else if (recognized.isEmpty()) {
                    if (onError != null) {
                        onError.accept("No speech detected within 8 seconds. Please try again or type your command.");
                    }
                } else if (recognized.contains("Exception") || recognized.contains("Error")) {
                    if (onError != null) {
                        onError.accept("Voice recognition error: " + recognized);
                    }
                } else {
                    if (onRecognized != null) {
                        onRecognized.accept(recognized);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (IOException e) {
                if (onError != null) {
                    onError.accept("Voice listener error: " + e.getMessage());
                }
            } finally {
                activeListenProcess.set(null);
                listening.set(false);
                if (onFinished != null) {
                    onFinished.run();
                }
            }
        });
    }

    public void stopListening() {
        listening.set(false);
        Process proc = activeListenProcess.getAndSet(null);
        if (proc != null && proc.isAlive()) {
            proc.destroyForcibly();
        }
    }

    public void shutdown() {
        stopListening();
        stopSpeaking();
        voiceExecutor.shutdownNow();
    }

    private ProcessBuilder buildPowerShellCommand(String script) {
        byte[] utf16le = script.getBytes(StandardCharsets.UTF_16LE);
        String encoded = Base64.getEncoder().encodeToString(utf16le);
        return new ProcessBuilder(
                "powershell.exe",
                "-NoProfile",
                "-NonInteractive",
                "-EncodedCommand",
                encoded
        );
    }

    private boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }
}
