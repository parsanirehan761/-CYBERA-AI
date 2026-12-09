package com.nova.ui;

import com.nova.assistant.AssistantEngine;
import com.nova.assistant.CommandProcessor;
import com.nova.models.ChatMessage;
import com.nova.services.VoiceService;
import com.nova.storage.ChatRepository;
import com.nova.storage.SettingsRepository;
import com.nova.utilities.DateTimeUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Consumer;

/**
 * Interactive AI Chat interface featuring rounded user/assistant bubbles,
 * timestamps, animated typing indicator, Enter-key support, and background command execution.
 */
public class ChatPanel extends JPanel implements RefreshablePanel {

    private final AssistantEngine assistantEngine;
    private final ChatRepository chatRepository;
    private final SettingsRepository settingsRepository;
    private final VoiceService voiceService;
    private final Consumer<String> navigator;
    private final Runnable exitCallback;

    private JPanel messagesContainer;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton sendButton;
    private JCheckBox speakToggle;
    private JLabel statusLabel;

    private RoundedPanel typingBubble;
    private JLabel typingDotsLabel;
    private Timer typingTimer;
    private int dotPhase = 0;

    public ChatPanel(AssistantEngine assistantEngine,
                     ChatRepository chatRepository,
                     SettingsRepository settingsRepository,
                     VoiceService voiceService,
                     Consumer<String> navigator,
                     Runnable exitCallback) {
        this.assistantEngine = assistantEngine;
        this.chatRepository = chatRepository;
        this.settingsRepository = settingsRepository;
        this.voiceService = voiceService;
        this.navigator = navigator;
        this.exitCallback = exitCallback;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildConversationArea(), BorderLayout.CENTER);
        add(buildInputArea(), BorderLayout.SOUTH);

        initTypingIndicator();
        refreshData();
    }

    private JPanel buildTopBar() {
        RoundedPanel header = new RoundedPanel(new BorderLayout(12, 6));
        header.setBorder(Theme.cardPadding(16));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = Theme.sectionTitle("CYBERA AI Chat");
        statusLabel = new JLabel("● " + assistantEngine.getStatusLabel());
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.SUCCESS);
        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(statusLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        right.setOpaque(false);

        speakToggle = new JCheckBox("Speak Replies");
        speakToggle.setOpaque(false);
        speakToggle.setForeground(Theme.TEXT);
        speakToggle.setFont(Theme.FONT_BODY);
        speakToggle.setSelected(settingsRepository.get().isVoiceAutoSpeak());
        speakToggle.addActionListener(e -> {
            settingsRepository.get().setVoiceAutoSpeak(speakToggle.isSelected());
            settingsRepository.save(settingsRepository.get());
        });

        JButton clearBtn = Theme.dangerButton("Clear Conversation");
        clearBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Clear all chat messages and start a fresh conversation?",
                    "Clear Chat",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                chatRepository.clear();
                chatRepository.add(assistantEngine.createWelcomeMessage());
                refreshData();
            }
        });

        right.add(speakToggle);
        right.add(clearBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildConversationArea() {
        RoundedPanel wrapper = new RoundedPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        messagesContainer = new JPanel();
        messagesContainer.setOpaque(false);
        messagesContainer.setLayout(new BoxLayout(messagesContainer, BoxLayout.Y_AXIS));
        messagesContainer.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        scrollPane = new JScrollPane(messagesContainer);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);

        wrapper.add(scrollPane, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildInputArea() {
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);

        // Quick prompt suggestions
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        for (String suggestion : new String[]{
                "What can you do?",
                "Calculate 250 * 45",
                "Show my tasks",
                "Generate a password",
                "Convert 10 kilometers to miles",
                "Tell me a joke"
        }) {
            JButton chip = Theme.secondaryButton(suggestion);
            chip.setFont(Theme.FONT_SMALL);
            chip.addActionListener(e -> sendPrompt(suggestion));
            chips.add(chip);
        }

        RoundedPanel inputCard = new RoundedPanel(new BorderLayout(10, 0));
        inputCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        inputField = Theme.styledField("Ask CYBERA AI anything or type a command (e.g., \"Calculate 250 * 45\")...");
        inputField.addActionListener(e -> sendCurrentInput());

        sendButton = Theme.primaryButton("Send");
        sendButton.addActionListener(e -> sendCurrentInput());

        inputCard.add(inputField, BorderLayout.CENTER);
        inputCard.add(sendButton, BorderLayout.EAST);

        bottom.add(chips, BorderLayout.NORTH);
        bottom.add(inputCard, BorderLayout.CENTER);
        return bottom;
    }

    private void initTypingIndicator() {
        typingBubble = new RoundedPanel(16, Theme.CARD_ALT, Theme.ACCENT);
        typingBubble.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        typingBubble.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        typingBubble.setMaximumSize(new Dimension(240, 40));
        typingBubble.setAlignmentX(LEFT_ALIGNMENT);

        typingDotsLabel = new JLabel("CYBERA AI is thinking...");
        typingDotsLabel.setFont(Theme.FONT_SMALL);
        typingDotsLabel.setForeground(Theme.ACCENT);
        typingBubble.add(typingDotsLabel);

        typingTimer = new Timer(320, e -> {
            dotPhase = (dotPhase + 1) % 4;
            String dots = ".".repeat(dotPhase == 0 ? 3 : dotPhase);
            typingDotsLabel.setText("CYBERA AI is typing" + dots);
        });
    }

    private void sendCurrentInput() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        inputField.setText("");
        sendPrompt(text);
    }

    public void sendPrompt(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            return;
        }
        inputField.setEnabled(false);
        sendButton.setEnabled(false);

        // Show user bubble immediately and start typing indicator
        appendBubble(new ChatMessage(ChatMessage.Sender.USER, prompt));
        showTypingIndicator(true);

        SwingWorker<CommandProcessor.CommandOutcome, Void> worker = new SwingWorker<>() {
            @Override
            protected CommandProcessor.CommandOutcome doInBackground() {
                // Brief natural delay in local mode so typing animation feels smooth without blocking EDT
                try {
                    Thread.sleep(180);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                return assistantEngine.handleUserMessage(prompt);
            }

            @Override
            protected void done() {
                showTypingIndicator(false);
                inputField.setEnabled(true);
                sendButton.setEnabled(true);
                inputField.requestFocusInWindow();

                try {
                    CommandProcessor.CommandOutcome outcome = get();
                    refreshData();

                    if (speakToggle.isSelected() && !outcome.shouldExit()) {
                        voiceService.speakAsync(outcome.responseText(), null, null, null);
                    }
                    if (outcome.navigationTarget() != null) {
                        navigator.accept(outcome.navigationTarget());
                    }
                    if (outcome.shouldExit() && exitCallback != null) {
                        exitCallback.run();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ChatPanel.this,
                            "Failed to process command: " + ex.getMessage(),
                            "CYBERA AI Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void showTypingIndicator(boolean show) {
        if (show) {
            messagesContainer.add(typingBubble);
            typingTimer.start();
        } else {
            typingTimer.stop();
            messagesContainer.remove(typingBubble);
        }
        messagesContainer.revalidate();
        messagesContainer.repaint();
        scrollToBottom();
    }

    @Override
    public void refreshData() {
        statusLabel.setText("● " + assistantEngine.getStatusLabel());
        speakToggle.setSelected(settingsRepository.get().isVoiceAutoSpeak());

        messagesContainer.removeAll();
        List<ChatMessage> history = chatRepository.findAll();
        if (history.isEmpty()) {
            ChatMessage welcome = assistantEngine.createWelcomeMessage();
            chatRepository.add(welcome);
            history = List.of(welcome);
        }
        for (ChatMessage msg : history) {
            appendBubble(msg);
        }
        messagesContainer.revalidate();
        messagesContainer.repaint();
        scrollToBottom();
    }

    private void appendBubble(ChatMessage msg) {
        boolean isUser = msg.getSender() == ChatMessage.Sender.USER;

        JPanel row = new JPanel(new FlowLayout(isUser ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 4));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        Color bgColor = isUser ? new Color(0x28, 0x39, 0x6B) : Theme.CARD_ALT;
        Color borderColor = isUser ? Theme.PRIMARY : Theme.BORDER;

        RoundedPanel bubble = new RoundedPanel(16, bgColor, borderColor);
        bubble.setLayout(new BorderLayout(0, 6));
        bubble.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JPanel meta = new JPanel(new BorderLayout(16, 0));
        meta.setOpaque(false);

        JLabel senderLbl = new JLabel(isUser ? settingsRepository.get().getUserName() : "CYBERA AI");
        senderLbl.setFont(Theme.FONT_SMALL);
        senderLbl.setForeground(isUser ? Theme.PRIMARY_HOVER : Theme.ACCENT);

        JLabel timeLbl = new JLabel(DateTimeUtil.formatTimeForDisplay(msg.getTimestamp()));
        timeLbl.setFont(Theme.FONT_SMALL);
        timeLbl.setForeground(Theme.TEXT_SECONDARY);

        meta.add(senderLbl, BorderLayout.WEST);
        meta.add(timeLbl, BorderLayout.EAST);

        JTextArea body = new JTextArea(msg.getContent());
        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setOpaque(false);
        body.setFont(Theme.FONT_BODY);
        body.setForeground(Theme.TEXT);
        body.setBorder(null);
        body.setColumns(46);

        bubble.add(meta, BorderLayout.NORTH);
        bubble.add(body, BorderLayout.CENTER);

        row.add(bubble);
        messagesContainer.add(row);
        messagesContainer.add(Box.createVerticalStrut(4));
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }
}
