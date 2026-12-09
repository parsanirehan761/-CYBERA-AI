package com.nova.ui;

import com.nova.models.Task;
import com.nova.storage.TaskRepository;
import com.nova.utilities.DateTimeUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Task Manager featuring add/edit/delete, completion toggling, pending & completed filtering,
 * priority levels, due date validation, search, and completion statistics.
 */
public class TasksPanel extends JPanel implements RefreshablePanel {

    private final TaskRepository taskRepository;

    private JLabel statsLabel;
    private JProgressBar completionBar;
    private JTextField searchField;
    private JComboBox<String> statusFilter;
    private JComboBox<String> priorityFilter;

    private JTextField titleField;
    private JTextField descField;
    private JComboBox<Task.Priority> priorityBox;
    private JTextField dueDateField;

    private TaskTableModel tableModel;
    private JTable taskTable;
    private Task editingTask;

    public TasksPanel(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFormCard(), BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel buildHeader() {
        RoundedPanel header = new RoundedPanel(new BorderLayout(16, 8));
        header.setBorder(Theme.cardPadding(16));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(Theme.sectionTitle("Task Manager"));
        left.add(Box.createVerticalStrut(4));
        statsLabel = Theme.mutedLabel("0 pending • 0 completed");
        left.add(statsLabel);

        JPanel right = new JPanel(new BorderLayout(0, 4));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(260, 44));
        completionBar = new JProgressBar(0, 100);
        completionBar.setStringPainted(true);
        completionBar.setForeground(Theme.SUCCESS);
        completionBar.setBackground(Theme.CARD_ALT);
        right.add(Theme.mutedLabel("Completion Progress"), BorderLayout.NORTH);
        right.add(completionBar, BorderLayout.CENTER);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(Theme.cardPadding(16));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        searchField = Theme.styledField("Search tasks by title or description...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { reloadTable(); }
            @Override
            public void removeUpdate(DocumentEvent e) { reloadTable(); }
            @Override
            public void changedUpdate(DocumentEvent e) { reloadTable(); }
        });

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        statusFilter = new JComboBox<>(new String[]{"All", "Pending", "Completed"});
        statusFilter.addActionListener(e -> reloadTable());
        priorityFilter = new JComboBox<>(new String[]{"All", "HIGH", "MEDIUM", "LOW"});
        priorityFilter.addActionListener(e -> reloadTable());

        JButton toggleBtn = Theme.primaryButton("Toggle Complete");
        toggleBtn.addActionListener(e -> toggleSelectedTask());

        JButton editBtn = Theme.secondaryButton("Edit");
        editBtn.addActionListener(e -> loadSelectedForEdit());

        JButton deleteBtn = Theme.dangerButton("Delete");
        deleteBtn.addActionListener(e -> deleteSelectedTask());

        filters.add(Theme.mutedLabel("View:"));
        filters.add(statusFilter);
        filters.add(Theme.mutedLabel("Priority:"));
        filters.add(priorityFilter);
        filters.add(toggleBtn);
        filters.add(editBtn);
        filters.add(deleteBtn);

        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(filters, BorderLayout.EAST);

        tableModel = new TaskTableModel();
        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setRowHeight(34);
        taskTable.setFont(Theme.FONT_BODY);
        taskTable.setShowGrid(false);
        taskTable.getColumnModel().getColumn(0).setMaxWidth(95);
        taskTable.getColumnModel().getColumn(2).setMaxWidth(100);
        taskTable.getColumnModel().getColumn(3).setMaxWidth(120);

        card.add(toolbar, BorderLayout.NORTH);
        card.add(new JScrollPane(taskTable), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFormCard() {
        RoundedPanel form = new RoundedPanel(new BorderLayout(10, 10));
        form.setBorder(Theme.cardPadding(16));

        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        fields.setOpaque(false);

        titleField = Theme.styledField("Task title...");
        titleField.setPreferredSize(new Dimension(210, 38));

        descField = Theme.styledField("Description (optional)...");
        descField.setPreferredSize(new Dimension(220, 38));

        priorityBox = new JComboBox<>(Task.Priority.values());
        priorityBox.setSelectedItem(Task.Priority.MEDIUM);

        dueDateField = Theme.styledField("yyyy-MM-dd");
        dueDateField.setPreferredSize(new Dimension(115, 38));
        dueDateField.setText(LocalDate.now().format(DateTimeUtil.SHORT_DATE));

        JButton saveBtn = Theme.primaryButton("Save Task");
        saveBtn.addActionListener(e -> saveTask());

        JButton resetBtn = Theme.secondaryButton("Clear Form");
        resetBtn.addActionListener(e -> clearForm());

        fields.add(Theme.mutedLabel("Title:"));
        fields.add(titleField);
        fields.add(Theme.mutedLabel("Details:"));
        fields.add(descField);
        fields.add(Theme.mutedLabel("Priority:"));
        fields.add(priorityBox);
        fields.add(Theme.mutedLabel("Due:"));
        fields.add(dueDateField);
        fields.add(saveBtn);
        fields.add(resetBtn);

        form.add(Theme.cardTitle("Add / Edit Task"), BorderLayout.NORTH);
        form.add(fields, BorderLayout.CENTER);
        return form;
    }

    private void saveTask() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Task title is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String due = dueDateField.getText().trim();
        if (!due.isEmpty() && DateTimeUtil.parseShortDate(due) == null) {
            JOptionPane.showMessageDialog(this, "Invalid due date format. Use yyyy-MM-dd (e.g., 2026-12-31).",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Task target = editingTask != null ? editingTask : new Task();
        target.setTitle(title);
        target.setDescription(descField.getText().trim());
        target.setPriority((Task.Priority) priorityBox.getSelectedItem());
        target.setDueDate(due);

        taskRepository.save(target);
        clearForm();
        refreshData();
    }

    private void loadSelectedForEdit() {
        int row = taskTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a task row to edit.", "Edit Task", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        editingTask = tableModel.getAt(row);
        titleField.setText(editingTask.getTitle());
        descField.setText(editingTask.getDescription());
        priorityBox.setSelectedItem(editingTask.getPriority());
        dueDateField.setText(editingTask.getDueDate());
    }

    private void toggleSelectedTask() {
        int row = taskTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a task to toggle.", "Tasks", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Task t = tableModel.getAt(row);
        taskRepository.toggleCompleted(t.getId());
        refreshData();
    }

    private void deleteSelectedTask() {
        int row = taskTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a task to delete.", "Tasks", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Task t = tableModel.getAt(row);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete task \"" + t.getTitle() + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            taskRepository.delete(t.getId());
            if (editingTask != null && editingTask.getId().equals(t.getId())) {
                clearForm();
            }
            refreshData();
        }
    }

    private void clearForm() {
        editingTask = null;
        titleField.setText("");
        descField.setText("");
        priorityBox.setSelectedItem(Task.Priority.MEDIUM);
        dueDateField.setText(LocalDate.now().format(DateTimeUtil.SHORT_DATE));
    }

    private void reloadTable() {
        String status = statusFilter.getSelectedItem() != null ? statusFilter.getSelectedItem().toString() : "All";
        Boolean completedFilter = switch (status) {
            case "Pending" -> Boolean.FALSE;
            case "Completed" -> Boolean.TRUE;
            default -> null;
        };
        String prio = priorityFilter.getSelectedItem() != null ? priorityFilter.getSelectedItem().toString() : "All";
        List<Task> filtered = taskRepository.search(searchField.getText(), prio, completedFilter);
        tableModel.setTasks(filtered);
    }

    @Override
    public void refreshData() {
        long pending = taskRepository.pendingCount();
        long completed = taskRepository.completedCount();
        int total = taskRepository.totalCount();
        int pct = taskRepository.completionPercentage();

        statsLabel.setText(String.format("%d total • %d pending • %d completed", total, pending, completed));
        completionBar.setValue(pct);
        completionBar.setString(pct + "% completed");
        reloadTable();
    }

    private static class TaskTableModel extends AbstractTableModel {
        private final String[] columns = {"Status", "Title", "Priority", "Due Date", "Details"};
        private List<Task> items = new ArrayList<>();

        void setTasks(List<Task> tasks) {
            this.items = new ArrayList<>(tasks);
            fireTableDataChanged();
        }

        Task getAt(int row) {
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
            Task t = items.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> t.isCompleted() ? "✓ Done" : "○ Pending";
                case 1 -> t.getTitle();
                case 2 -> t.getPriority().name();
                case 3 -> t.getDueDate().isBlank() ? "—" : t.getDueDate();
                case 4 -> t.getDescription();
                default -> "";
            };
        }
    }
}
