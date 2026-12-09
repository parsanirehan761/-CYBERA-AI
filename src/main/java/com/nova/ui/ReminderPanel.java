package com.nova.ui;

import com.nova.models.Reminder;
import com.nova.storage.ReminderRepository;
import com.nova.utilities.DateTimeUtil;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Reminder Manager supporting creation, scheduling date-time validation,
 * quick time presets, completion marking, deletion, and JSON persistence.
 */
public class ReminderPanel extends JPanel implements RefreshablePanel {

    private final ReminderRepository reminderRepository;

    private JTextField titleField;
    private JTextField messageField;
    private JTextField dateTimeField;
    private ReminderTableModel tableModel;
    private JTable table;

    public ReminderPanel(ReminderRepository reminderRepository) {
        this.reminderRepository = reminderRepository;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);
        add(buildCreateCard(), BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel buildHeader() {
        RoundedPanel header = new RoundedPanel(new BorderLayout());
        header.setBorder(Theme.cardPadding(16));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(Theme.sectionTitle("Reminders & Alerts"));
        left.add(Box.createVerticalStrut(4));
        left.add(Theme.mutedLabel("Background ScheduledExecutorService checks due reminders every 5 seconds"));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton completeBtn = Theme.primaryButton("Mark Completed");
        completeBtn.addActionListener(e -> markSelectedCompleted());
        JButton deleteBtn = Theme.dangerButton("Delete");
        deleteBtn.addActionListener(e -> deleteSelected());

        actions.add(completeBtn);
        actions.add(deleteBtn);

        header.add(left, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel buildTableCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(Theme.cardPadding(16));

        tableModel = new ReminderTableModel();
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(34);
        table.setFont(Theme.FONT_BODY);
        table.setShowGrid(false);

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildCreateCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10));
        card.setBorder(Theme.cardPadding(16));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row.setOpaque(false);

        titleField = Theme.styledField("Reminder title...");
        titleField.setPreferredSize(new Dimension(180, 38));

        messageField = Theme.styledField("Optional message...");
        messageField.setPreferredSize(new Dimension(200, 38));

        dateTimeField = Theme.styledField("yyyy-MM-dd HH:mm");
        dateTimeField.setPreferredSize(new Dimension(150, 38));
        dateTimeField.setText(LocalDateTime.now().plusMinutes(15).format(DateTimeUtil.INPUT_DATE_TIME));

        JButton plus1m = Theme.secondaryButton("+1 min");
        plus1m.addActionListener(e -> setPresetMinutes(1));
        JButton plus15m = Theme.secondaryButton("+15 min");
        plus15m.addActionListener(e -> setPresetMinutes(15));
        JButton plus1h = Theme.secondaryButton("+1 hr");
        plus1h.addActionListener(e -> setPresetMinutes(60));

        JButton addBtn = Theme.primaryButton("Create Reminder");
        addBtn.addActionListener(e -> createReminder());

        row.add(Theme.mutedLabel("Title:"));
        row.add(titleField);
        row.add(Theme.mutedLabel("Note:"));
        row.add(messageField);
        row.add(Theme.mutedLabel("When:"));
        row.add(dateTimeField);
        row.add(plus1m);
        row.add(plus15m);
        row.add(plus1h);
        row.add(addBtn);

        card.add(Theme.cardTitle("Schedule New Reminder"), BorderLayout.NORTH);
        card.add(row, BorderLayout.CENTER);
        return card;
    }

    private void setPresetMinutes(int minutes) {
        dateTimeField.setText(LocalDateTime.now().plusMinutes(minutes).format(DateTimeUtil.INPUT_DATE_TIME));
    }

    private void createReminder() {
        String title = titleField.getText().trim();
        String when = dateTimeField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Reminder title cannot be empty.", "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalDateTime target = DateTimeUtil.parseInputDateTime(when);
        if (target == null) {
            JOptionPane.showMessageDialog(this,
                    "Invalid date/time format. Use yyyy-MM-dd HH:mm (e.g. 2026-12-09 14:30).",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Reminder reminder = new Reminder(title, messageField.getText().trim(),
                target.format(DateTimeUtil.INPUT_DATE_TIME));
        reminderRepository.save(reminder);
        titleField.setText("");
        messageField.setText("");
        setPresetMinutes(15);
        refreshData();
    }

    private void markSelectedCompleted() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a reminder first.", "Reminders",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Reminder r = tableModel.getAt(row);
        reminderRepository.markCompleted(r.getId());
        refreshData();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a reminder first.", "Reminders",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Reminder r = tableModel.getAt(row);
        reminderRepository.delete(r.getId());
        refreshData();
    }

    @Override
    public void refreshData() {
        tableModel.setItems(reminderRepository.findAll());
    }

    private static class ReminderTableModel extends AbstractTableModel {
        private final String[] columns = { "Status", "Title", "Remind At", "Message" };
        private List<Reminder> items = new ArrayList<>();

        void setItems(List<Reminder> list) {
            this.items = new ArrayList<>(list);
            fireTableDataChanged();
        }

        Reminder getAt(int row) {
            return items.get(row);
        }

        @Override
        public int getRowCount() {
            return items.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Reminder r = items.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> r.isCompleted() ? "✓ Completed" : (r.isTriggered() ? "🔔 Triggered" : "⏰ Scheduled");
                case 1 -> r.getTitle();
                case 2 -> r.getRemindAt();
                case 3 -> r.getMessage();
                default -> "";
            };
        }
    }
}
