package com.nova.ui;

import com.nova.assistant.AssistantEngine;
import com.nova.config.AppConfig;
import com.nova.models.ChatMessage;
import com.nova.models.Note;
import com.nova.models.Task;
import com.nova.services.SystemInfoService;
import com.nova.storage.ChatRepository;
import com.nova.storage.NoteRepository;
import com.nova.storage.SettingsRepository;
import com.nova.storage.TaskRepository;
import com.nova.utilities.DateTimeUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Consumer;

/**
 * Main overview dashboard displaying assistant status, live clock, quick actions,
 * recent conversations, today's tasks, quick notes, and live system telemetry.
 */
public class DashboardPanel extends JPanel implements RefreshablePanel {

    private final SettingsRepository settingsRepository;
    private final ChatRepository chatRepository;
    private final TaskRepository taskRepository;
    private final NoteRepository noteRepository;
    private final SystemInfoService systemInfoService;
    private final AssistantEngine assistantEngine;
    private final Consumer<String> navigator;

    private JLabel welcomeLabel;
    private JLabel dateTimeLabel;
    private JLabel statusPillLabel;

    private JPanel recentChatList;
    private JPanel tasksList;
    private JPanel notesList;
    private JTextField quickNoteField;

    private JLabel sysOsLabel;
    private JLabel sysJavaLabel;
    private JLabel sysCpuUptimeLabel;
    private JLabel sysMemoryLabel;
    private JProgressBar memoryBar;

    public DashboardPanel(SettingsRepository settingsRepository,
                          ChatRepository chatRepository,
                          TaskRepository taskRepository,
                          NoteRepository noteRepository,
                          SystemInfoService systemInfoService,
                          AssistantEngine assistantEngine,
                          Consumer<String> navigator) {
        this.settingsRepository = settingsRepository;
        this.chatRepository = chatRepository;
        this.taskRepository = taskRepository;
        this.noteRepository = noteRepository;
        this.systemInfoService = systemInfoService;
        this.assistantEngine = assistantEngine;
        this.navigator = navigator;

        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        add(buildHeaderCard(), BorderLayout.NORTH);
        add(buildMainGrid(), BorderLayout.CENTER);

        Timer clockTimer = new Timer(1000, e -> updateClockAndSystem());
        clockTimer.start();

        refreshData();
    }

    private JPanel buildHeaderCard() {
        RoundedPanel header = new RoundedPanel(new BorderLayout(16, 8));
        header.setBorder(Theme.cardPadding(20));

        JPanel left = new JPanel(new BorderLayout(14, 4));
        left.setOpaque(false);

        JLabel logo = new JLabel(IconFactory.createLogoIcon(48));
        left.add(logo, BorderLayout.WEST);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        welcomeLabel = new JLabel("Welcome to " + AppConfig.APP_NAME);
        welcomeLabel.setFont(Theme.FONT_TITLE);
        welcomeLabel.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(AppConfig.APP_NAME + " (" + AppConfig.APP_CODENAME + ") — " + AppConfig.APP_TAGLINE);
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(Theme.TEXT_SECONDARY);

        titles.add(welcomeLabel);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);
        left.add(titles, BorderLayout.CENTER);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        dateTimeLabel = new JLabel();
        dateTimeLabel.setFont(Theme.FONT_BODY_BOLD);
        dateTimeLabel.setForeground(Theme.TEXT);
        dateTimeLabel.setAlignmentX(RIGHT_ALIGNMENT);

        statusPillLabel = new JLabel("● Online");
        statusPillLabel.setFont(Theme.FONT_SMALL);
        statusPillLabel.setForeground(Theme.SUCCESS);
        statusPillLabel.setAlignmentX(RIGHT_ALIGNMENT);

        right.add(dateTimeLabel);
        right.add(Box.createVerticalStrut(6));
        right.add(statusPillLabel);

        header.add(left, BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);

        // Quick Command Strip
        JPanel quickBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        quickBar.setOpaque(false);
        quickBar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        quickBar.add(quickButton("Ask AI Chat", "CHAT"));
        quickBar.add(quickButton("Voice Assistant", "VOICE"));
        quickBar.add(quickButton("Calculator", "CALCULATOR"));
        quickBar.add(quickButton("New Task", "TASKS"));
        quickBar.add(quickButton("Reminders", "REMINDERS"));
        quickBar.add(quickButton("Weather", "WEATHER"));
        quickBar.add(quickButton("Password Gen", "PASSWORD"));

        header.add(quickBar, BorderLayout.SOUTH);
        return header;
    }

    private JButton quickButton(String label, String targetKey) {
        JButton btn = Theme.secondaryButton(label);
        btn.addActionListener(e -> navigator.accept(targetKey));
        return btn;
    }

    private JPanel buildMainGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setOpaque(false);

        grid.add(buildRecentChatsCard());
        grid.add(buildTodaysTasksCard());
        grid.add(buildQuickNotesCard());
        grid.add(buildSystemStatusCard());

        return grid;
    }

    private JPanel buildRecentChatsCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(Theme.cardPadding(18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.cardTitle("Recent Conversations"), BorderLayout.WEST);
        JButton openBtn = Theme.secondaryButton("Open Chat →");
        openBtn.addActionListener(e -> navigator.accept("CHAT"));
        top.add(openBtn, BorderLayout.EAST);

        recentChatList = new JPanel();
        recentChatList.setOpaque(false);
        recentChatList.setLayout(new BoxLayout(recentChatList, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(recentChatList);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        card.add(top, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTodaysTasksCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(Theme.cardPadding(18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.cardTitle("Today's Tasks"), BorderLayout.WEST);
        JButton openBtn = Theme.secondaryButton("Manage Tasks →");
        openBtn.addActionListener(e -> navigator.accept("TASKS"));
        top.add(openBtn, BorderLayout.EAST);

        tasksList = new JPanel();
        tasksList.setOpaque(false);
        tasksList.setLayout(new BoxLayout(tasksList, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(tasksList);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        card.add(top, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildQuickNotesCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(Theme.cardPadding(18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.cardTitle("Quick Notes"), BorderLayout.WEST);
        JButton openBtn = Theme.secondaryButton("All Notes →");
        openBtn.addActionListener(e -> navigator.accept("NOTES"));
        top.add(openBtn, BorderLayout.EAST);

        notesList = new JPanel();
        notesList.setOpaque(false);
        notesList.setLayout(new BoxLayout(notesList, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(notesList);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        JPanel quickInputRow = new JPanel(new BorderLayout(8, 0));
        quickInputRow.setOpaque(false);
        quickNoteField = Theme.styledField("Capture a quick note and press Enter...");
        JButton saveQuickBtn = Theme.primaryButton("Save");
        Runnable saveAction = () -> {
            String text = quickNoteField.getText().trim();
            if (text.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter note text before saving.", "Quick Note", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String title = text.length() > 36 ? text.substring(0, 36) + "..." : text;
            noteRepository.save(new Note(title, text, "Quick"));
            quickNoteField.setText("");
            refreshData();
        };
        saveQuickBtn.addActionListener(e -> saveAction.run());
        quickNoteField.addActionListener(e -> saveAction.run());

        quickInputRow.add(quickNoteField, BorderLayout.CENTER);
        quickInputRow.add(saveQuickBtn, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(quickInputRow, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildSystemStatusCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(Theme.cardPadding(18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.cardTitle("System Status"), BorderLayout.WEST);
        JButton detailsBtn = Theme.secondaryButton("System Info →");
        detailsBtn.addActionListener(e -> navigator.accept("ABOUT"));
        top.add(detailsBtn, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        sysOsLabel = infoLine("OS: —");
        sysJavaLabel = infoLine("Java: —");
        sysCpuUptimeLabel = infoLine("CPU / Uptime: —");
        sysMemoryLabel = infoLine("Memory: —");

        memoryBar = new JProgressBar(0, 100);
        memoryBar.setStringPainted(true);
        memoryBar.setForeground(Theme.PRIMARY);
        memoryBar.setBackground(Theme.CARD_ALT);
        memoryBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        memoryBar.setAlignmentX(LEFT_ALIGNMENT);

        body.add(sysOsLabel);
        body.add(Box.createVerticalStrut(8));
        body.add(sysJavaLabel);
        body.add(Box.createVerticalStrut(8));
        body.add(sysCpuUptimeLabel);
        body.add(Box.createVerticalStrut(10));
        body.add(sysMemoryLabel);
        body.add(Box.createVerticalStrut(6));
        body.add(memoryBar);

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JLabel infoLine(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_BODY);
        l.setForeground(Theme.TEXT);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    @Override
    public void refreshData() {
        String user = settingsRepository.get().getUserName();
        welcomeLabel.setText(DateTimeUtil.greetingForTimeOfDay() + ", " + user);
        statusPillLabel.setText("● " + assistantEngine.getStatusLabel());

        // Recent chats
        recentChatList.removeAll();
        List<ChatMessage> recent = chatRepository.findRecent(4);
        if (recent.isEmpty()) {
            recentChatList.add(Theme.mutedLabel("No conversations yet. Start chatting with CYBERA AI!"));
        } else {
            for (ChatMessage msg : recent) {
                String prefix = msg.getSender() == ChatMessage.Sender.USER ? "You: " : "CYBERA: ";
                String snippet = msg.getContent().replace('\n', ' ');
                if (snippet.length() > 75) {
                    snippet = snippet.substring(0, 75) + "...";
                }
                recentChatList.add(rowBadge(prefix + snippet,
                        msg.getSender() == ChatMessage.Sender.USER ? Theme.PRIMARY : Theme.TEXT_SECONDARY));
                recentChatList.add(Box.createVerticalStrut(6));
            }
        }

        // Pending tasks
        tasksList.removeAll();
        List<Task> pending = taskRepository.findPending();
        if (pending.isEmpty()) {
            tasksList.add(Theme.mutedLabel("All tasks completed! Add a new task to stay organized."));
        } else {
            int limit = Math.min(5, pending.size());
            for (int i = 0; i < limit; i++) {
                Task t = pending.get(i);
                Color badgeColor = switch (t.getPriority()) {
                    case HIGH -> Theme.DANGER;
                    case MEDIUM -> Theme.WARNING;
                    case LOW -> Theme.SUCCESS;
                };
                String due = t.getDueDate().isBlank() ? "" : " • Due " + t.getDueDate();
                tasksList.add(rowBadge("[" + t.getPriority() + "] " + t.getTitle() + due, badgeColor));
                tasksList.add(Box.createVerticalStrut(6));
            }
        }

        // Quick notes
        notesList.removeAll();
        List<Note> notes = noteRepository.findAll();
        if (notes.isEmpty()) {
            notesList.add(Theme.mutedLabel("No notes saved yet."));
        } else {
            int limit = Math.min(4, notes.size());
            for (int i = 0; i < limit; i++) {
                Note n = notes.get(i);
                notesList.add(rowBadge((n.isPinned() ? "★ " : "• ") + n.getTitle() + " (" + n.getCategory() + ")", Theme.ACCENT));
                notesList.add(Box.createVerticalStrut(6));
            }
        }

        updateClockAndSystem();
        revalidate();
        repaint();
    }

    private JPanel rowBadge(String text, Color accent) {
        RoundedPanel row = new RoundedPanel(10, Theme.CARD_ALT, Theme.BORDER);
        row.setLayout(new BorderLayout(8, 0));
        row.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        row.setAlignmentX(LEFT_ALIGNMENT);

        JLabel dot = new JLabel("●");
        dot.setForeground(accent);
        dot.setFont(Theme.FONT_SMALL);

        JLabel lbl = new JLabel(text);
        lbl.setForeground(Theme.TEXT);
        lbl.setFont(Theme.FONT_BODY);

        row.add(dot, BorderLayout.WEST);
        row.add(lbl, BorderLayout.CENTER);
        return row;
    }

    private void updateClockAndSystem() {
        dateTimeLabel.setText(LocalDate.now().format(DateTimeUtil.DISPLAY_DATE)
                + "  •  " + LocalTime.now().format(DateTimeUtil.DISPLAY_TIME));

        SystemInfoService.SystemSnapshot snap = systemInfoService.getSnapshot();
        sysOsLabel.setText("OS: " + snap.osName() + " (" + snap.osVersion() + ")");
        sysJavaLabel.setText("Java Runtime: " + snap.javaVersion() + " (" + snap.osArch() + ")");
        sysCpuUptimeLabel.setText("Processors: " + snap.processors() + " cores  •  Uptime: " + snap.uptimeFormatted());
        sysMemoryLabel.setText(String.format("JVM Memory: %d MB used / %d MB max (%d MB available)",
                snap.usedMemoryMb(), snap.maxMemoryMb(), snap.availableMemoryMb()));
        int pct = snap.maxMemoryMb() > 0 ? (int) Math.min(100, (snap.usedMemoryMb() * 100) / snap.maxMemoryMb()) : 0;
        memoryBar.setValue(pct);
        memoryBar.setString(pct + "% memory allocated");
    }
}
