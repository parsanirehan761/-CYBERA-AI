package com.nova.ui;

import com.nova.assistant.AssistantEngine;
import com.nova.assistant.CommandProcessor;
import com.nova.services.VoiceService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.function.Consumer;

/**
 * Voice Assistant panel supporting asynchronous Speech-to-Text, Text-to-Speech,
 * microphone diagnostics, error handling, and graceful fallback to text commands.
 */
public class VoicePanel extends JPanel implements RefreshablePanel {

    private final VoiceService voiceService;
    private final AssistantEngine assistantEngine;
    private final Consumer<String> navigator;

    private JButton micButton;
    private JButton stopSpeakButton;
    private JButton testVoiceButton;
    private JCheckBox speakResponsesBox;
    private JLabel micStatusLabel;
    private JTextArea transcriptArea;
    private JTextArea responseArea;
    private JTextField fallbackInput;

    public VoicePanel(VoiceService voiceService,
                      AssistantEngine assistantEngine,
                      Consumer<String> navigator) {
        this.voiceService = voiceService;
        this.assistantEngine = assistantEngine;
        this.navigator = navigator;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFallbackBar(), BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel buildHeader() {
        RoundedPanel header = new RoundedPanel(new BorderLayout(12, 4));
        header.setBorder(Theme.cardPadding(18));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(Theme.sectionTitle("Voice Assistant"));
        left.add(Box.createVerticalStrut(4));
        left.add(Theme.mutedLabel("Hands-free voice commands with Windows Speech API & graceful text fallback"));

        speakResponsesBox = new JCheckBox("Speak assistant responses aloud");
        speakResponsesBox.setSelected(true);
        speakResponsesBox.setOpaque(false);
        speakResponsesBox.setForeground(Theme.TEXT);
        speakResponsesBox.setFont(Theme.FONT_BODY);

        header.add(left, BorderLayout.WEST);
        header.add(speakResponsesBox, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);

        RoundedPanel controlCard = new RoundedPanel(new BorderLayout(0, 12));
        controlCard.setBorder(Theme.cardPadding(22));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 6));
        btnRow.setOpaque(false);

        micButton = Theme.primaryButton("Start Listening");
        micButton.setPreferredSize(new Dimension(180, 44));
        micButton.addActionListener(e -> toggleListening());

        testVoiceButton = Theme.secondaryButton("Test Voice Output");
        testVoiceButton.addActionListener(e -> speakText("Hello! CYBERA AI voice synthesis is ready."));

        stopSpeakButton = Theme.dangerButton("Stop Speaking");
        stopSpeakButton.addActionListener(e -> {
            voiceService.stopSpeaking();
            micStatusLabel.setText("Speech output stopped.");
            micStatusLabel.setForeground(Theme.TEXT_SECONDARY);
        });

        btnRow.add(micButton);
        btnRow.add(testVoiceButton);
        btnRow.add(stopSpeakButton);

        micStatusLabel = new JLabel("Checking microphone...");
        micStatusLabel.setFont(Theme.FONT_BODY);
        micStatusLabel.setForeground(Theme.TEXT_SECONDARY);
        micStatusLabel.setHorizontalAlignment(JLabel.CENTER);

        controlCard.add(btnRow, BorderLayout.CENTER);
        controlCard.add(micStatusLabel, BorderLayout.SOUTH);

        RoundedPanel ioCard = new RoundedPanel(new BorderLayout(0, 12));
        ioCard.setBorder(Theme.cardPadding(18));

        transcriptArea = createReadOnlyBox("Recognized voice input will appear here...");
        responseArea = createReadOnlyBox("Assistant response will appear here...");

        JPanel boxes = new JPanel(new java.awt.GridLayout(1, 2, 14, 0));
        boxes.setOpaque(false);

        JPanel leftBox = new JPanel(new BorderLayout(0, 6));
        leftBox.setOpaque(false);
        leftBox.add(Theme.cardTitle("Heard Command"), BorderLayout.NORTH);
        leftBox.add(new JScrollPane(transcriptArea), BorderLayout.CENTER);

        JPanel rightBox = new JPanel(new BorderLayout(0, 6));
        rightBox.setOpaque(false);
        rightBox.add(Theme.cardTitle("Assistant Response"), BorderLayout.NORTH);
        rightBox.add(new JScrollPane(responseArea), BorderLayout.CENTER);

        boxes.add(leftBox);
        boxes.add(rightBox);
        ioCard.add(boxes, BorderLayout.CENTER);

        center.add(controlCard, BorderLayout.NORTH);
        center.add(ioCard, BorderLayout.CENTER);
        return center;
    }

    private JPanel buildFallbackBar() {
        RoundedPanel bar = new RoundedPanel(new BorderLayout(10, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel label = Theme.mutedLabel("Text Fallback:");
        fallbackInput = Theme.styledField("Type a command here if microphone is unavailable (e.g., \"What time is it?\")...");
        fallbackInput.addActionListener(e -> runFallbackCommand());

        JButton runBtn = Theme.primaryButton("Execute");
        runBtn.addActionListener(e -> runFallbackCommand());

        bar.add(label, BorderLayout.WEST);
        bar.add(fallbackInput, BorderLayout.CENTER);
        bar.add(runBtn, BorderLayout.EAST);
        return bar;
    }

    private JTextArea createReadOnlyBox(String placeholder) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Theme.FONT_BODY);
        area.setBackground(Theme.CARD_ALT);
        area.setForeground(Theme.TEXT);
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        area.putClientProperty("JTextArea.placeholderText", placeholder);
        return area;
    }

    private void toggleListening() {
        if (voiceService.isListening()) {
            voiceService.stopListening();
            resetListenButton();
            micStatusLabel.setText("Listening stopped.");
            micStatusLabel.setForeground(Theme.TEXT_SECONDARY);
            return;
        }

        micButton.setText("Stop Listening");
        micButton.setBackground(Theme.DANGER);
        micStatusLabel.setText("Listening... Speak a command clearly (up to 8 seconds).");
        micStatusLabel.setForeground(Theme.PRIMARY);

        voiceService.startListeningAsync(
                recognized -> SwingUtilities.invokeLater(() -> {
                    transcriptArea.setText(recognized);
                    executeVoiceCommand(recognized);
                }),
                error -> SwingUtilities.invokeLater(() -> {
                    micStatusLabel.setText(error);
                    micStatusLabel.setForeground(Theme.WARNING);
                }),
                () -> SwingUtilities.invokeLater(this::resetListenButton)
        );
    }

    private void runFallbackCommand() {
        String text = fallbackInput.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        fallbackInput.setText("");
        transcriptArea.setText(text);
        executeVoiceCommand(text);
    }

    private void executeVoiceCommand(String commandText) {
        micStatusLabel.setText("Processing \"" + commandText + "\"...");
        micStatusLabel.setForeground(Theme.ACCENT);

        SwingWorker<CommandProcessor.CommandOutcome, Void> worker = new SwingWorker<>() {
            @Override
            protected CommandProcessor.CommandOutcome doInBackground() {
                return assistantEngine.handleUserMessage(commandText);
            }

            @Override
            protected void done() {
                try {
                    CommandProcessor.CommandOutcome outcome = get();
                    responseArea.setText(outcome.responseText());
                    micStatusLabel.setText("Command executed.");
                    micStatusLabel.setForeground(Theme.SUCCESS);

                    if (speakResponsesBox.isSelected()) {
                        speakText(outcome.responseText());
                    }
                    if (outcome.navigationTarget() != null) {
                        navigator.accept(outcome.navigationTarget());
                    }
                } catch (Exception ex) {
                    micStatusLabel.setText("Error executing command: " + ex.getMessage());
                    micStatusLabel.setForeground(Theme.DANGER);
                }
            }
        };
        worker.execute();
    }

    private void speakText(String text) {
        voiceService.speakAsync(
                text,
                () -> SwingUtilities.invokeLater(() -> {
                    micStatusLabel.setText("Speaking response...");
                    micStatusLabel.setForeground(Theme.PRIMARY);
                }),
                () -> SwingUtilities.invokeLater(() -> {
                    micStatusLabel.setText("Ready.");
                    micStatusLabel.setForeground(Theme.SUCCESS);
                }),
                err -> SwingUtilities.invokeLater(() -> {
                    micStatusLabel.setText(err);
                    micStatusLabel.setForeground(Theme.WARNING);
                })
        );
    }

    private void resetListenButton() {
        micButton.setText("Start Listening");
        micButton.setBackground(Theme.PRIMARY);
    }

    @Override
    public void refreshData() {
        SwingWorker<VoiceService.MicrophoneStatus, Void> probe = new SwingWorker<>() {
            @Override
            protected VoiceService.MicrophoneStatus doInBackground() {
                return voiceService.checkMicrophone();
            }

            @Override
            protected void done() {
                try {
                    VoiceService.MicrophoneStatus status = get();
                    micStatusLabel.setText(status.message());
                    micStatusLabel.setForeground(status.available() ? Theme.SUCCESS : Theme.WARNING);
                } catch (Exception e) {
                    micStatusLabel.setText("Microphone check failed; text fallback is ready.");
                    micStatusLabel.setForeground(Theme.WARNING);
                }
            }
        };
        probe.execute();
    }
}
