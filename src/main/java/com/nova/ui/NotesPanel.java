package com.nova.ui;

import com.nova.models.Note;
import com.nova.storage.NoteRepository;
import com.nova.utilities.DateTimeUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Full-featured Notes Manager with search, category organization, pinning,
 * creation/modification timestamps, and local JSON persistence.
 */
public class NotesPanel extends JPanel implements RefreshablePanel {

    private final NoteRepository noteRepository;

    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private DefaultListModel<Note> listModel;
    private JList<Note> notesList;

    private JTextField titleField;
    private JComboBox<String> categoryEditor;
    private JCheckBox pinnedBox;
    private JTextArea contentArea;
    private JLabel createdLabel;
    private JLabel modifiedLabel;

    private Note currentNote;

    public NotesPanel(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildSidebarList(), BorderLayout.WEST);
        add(buildEditor(), BorderLayout.CENTER);

        refreshData();
    }

    private JPanel buildHeader() {
        RoundedPanel header = new RoundedPanel(new BorderLayout(12, 4));
        header.setBorder(Theme.cardPadding(16));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.sectionTitle("Notes Manager"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Theme.mutedLabel("Create, search, organize by category, and persist notes locally"));

        JButton newBtn = Theme.primaryButton("+ New Note");
        newBtn.addActionListener(e -> startNewNote());

        header.add(titles, BorderLayout.WEST);
        header.add(newBtn, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSidebarList() {
        RoundedPanel side = new RoundedPanel(new BorderLayout(0, 10));
        side.setBorder(Theme.cardPadding(14));
        side.setPreferredSize(new Dimension(300, 0));

        JPanel filters = new JPanel();
        filters.setOpaque(false);
        filters.setLayout(new BoxLayout(filters, BoxLayout.Y_AXIS));

        searchField = Theme.styledField("Search notes...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { reloadList(); }
            @Override
            public void removeUpdate(DocumentEvent e) { reloadList(); }
            @Override
            public void changedUpdate(DocumentEvent e) { reloadList(); }
        });

        categoryFilter = new JComboBox<>(new String[]{"All"});
        categoryFilter.setFont(Theme.FONT_BODY);
        categoryFilter.addActionListener(e -> reloadList());

        filters.add(searchField);
        filters.add(Box.createVerticalStrut(8));
        filters.add(categoryFilter);

        listModel = new DefaultListModel<>();
        notesList = new JList<>(listModel);
        notesList.setBackground(Theme.CARD_ALT);
        notesList.setForeground(Theme.TEXT);
        notesList.setFont(Theme.FONT_BODY);
        notesList.setFixedCellHeight(52);
        notesList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Note n) {
                    String pin = n.isPinned() ? "★ " : "";
                    setText("<html><b>" + escapeHtml(pin + n.getTitle()) + "</b><br>"
                            + "<span style='color:#9BA4B5;font-size:10px;'>"
                            + escapeHtml(n.getCategory()) + " • "
                            + escapeHtml(DateTimeUtil.formatIsoForDisplay(n.getUpdatedAt()))
                            + "</span></html>");
                    setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                }
                if (isSelected) {
                    setBackground(new ColorWithAlpha().selected());
                    setForeground(Theme.TEXT);
                } else {
                    setBackground(Theme.CARD_ALT);
                    setForeground(Theme.TEXT);
                }
                return this;
            }
        });
        notesList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Note selected = notesList.getSelectedValue();
                if (selected != null) {
                    loadNoteIntoEditor(selected);
                }
            }
        });

        side.add(filters, BorderLayout.NORTH);
        side.add(new JScrollPane(notesList), BorderLayout.CENTER);
        return side;
    }

    private JPanel buildEditor() {
        RoundedPanel editor = new RoundedPanel(new BorderLayout(0, 12));
        editor.setBorder(Theme.cardPadding(18));

        JPanel topFields = new JPanel();
        topFields.setOpaque(false);
        topFields.setLayout(new BoxLayout(topFields, BoxLayout.Y_AXIS));

        titleField = Theme.styledField("Note title...");
        titleField.setFont(Theme.FONT_SUBTITLE);

        JPanel metaRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        metaRow.setOpaque(false);

        JLabel catLbl = Theme.mutedLabel("Category:");
        categoryEditor = new JComboBox<>(new String[]{"General", "Work", "Personal", "Ideas", "Study", "Quick"});
        categoryEditor.setEditable(true);
        categoryEditor.setFont(Theme.FONT_BODY);

        pinnedBox = new JCheckBox("Pin Note");
        pinnedBox.setOpaque(false);
        pinnedBox.setForeground(Theme.WARNING);
        pinnedBox.setFont(Theme.FONT_BODY);

        createdLabel = Theme.mutedLabel("Created: —");
        modifiedLabel = Theme.mutedLabel("Modified: —");

        metaRow.add(catLbl);
        metaRow.add(categoryEditor);
        metaRow.add(pinnedBox);
        metaRow.add(createdLabel);
        metaRow.add(modifiedLabel);

        topFields.add(titleField);
        topFields.add(Box.createVerticalStrut(8));
        topFields.add(metaRow);

        contentArea = new JTextArea();
        contentArea.setFont(Theme.FONT_BODY);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBackground(Theme.CARD_ALT);
        contentArea.setForeground(Theme.TEXT);
        contentArea.setCaretColor(Theme.TEXT);
        contentArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton deleteBtn = Theme.dangerButton("Delete Note");
        deleteBtn.addActionListener(e -> deleteSelectedNote());
        JButton saveBtn = Theme.primaryButton("Save Note");
        saveBtn.addActionListener(e -> saveCurrentNote());
        actions.add(deleteBtn);
        actions.add(saveBtn);

        editor.add(topFields, BorderLayout.NORTH);
        editor.add(new JScrollPane(contentArea), BorderLayout.CENTER);
        editor.add(actions, BorderLayout.SOUTH);
        return editor;
    }

    private void startNewNote() {
        currentNote = null;
        notesList.clearSelection();
        titleField.setText("");
        contentArea.setText("");
        categoryEditor.setSelectedItem("General");
        pinnedBox.setSelected(false);
        createdLabel.setText("Created: New");
        modifiedLabel.setText("Modified: Unsaved");
        titleField.requestFocusInWindow();
    }

    private void loadNoteIntoEditor(Note note) {
        currentNote = note;
        titleField.setText(note.getTitle());
        contentArea.setText(note.getContent());
        categoryEditor.setSelectedItem(note.getCategory());
        pinnedBox.setSelected(note.isPinned());
        createdLabel.setText("Created: " + DateTimeUtil.formatIsoForDisplay(note.getCreatedAt()));
        modifiedLabel.setText("Modified: " + DateTimeUtil.formatIsoForDisplay(note.getUpdatedAt()));
    }

    private void saveCurrentNote() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();
        Object catObj = categoryEditor.getSelectedItem();
        String category = catObj != null ? catObj.toString().trim() : "General";
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a note title.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Note toSave = currentNote != null ? currentNote : new Note();
        toSave.setTitle(title);
        toSave.setContent(content);
        toSave.setCategory(category.isEmpty() ? "General" : category);
        toSave.setPinned(pinnedBox.isSelected());

        noteRepository.save(toSave);
        currentNote = toSave;
        refreshCategories();
        reloadList();
        notesList.setSelectedValue(toSave, true);
        loadNoteIntoEditor(toSave);
        JOptionPane.showMessageDialog(this, "Note saved successfully.", "Notes", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedNote() {
        if (currentNote == null) {
            JOptionPane.showMessageDialog(this, "Select a note to delete first.", "Delete Note", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete note \"" + currentNote.getTitle() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            noteRepository.delete(currentNote.getId());
            startNewNote();
            refreshCategories();
            reloadList();
        }
    }

    private void refreshCategories() {
        Object selected = categoryFilter.getSelectedItem();
        categoryFilter.removeAllItems();
        for (String cat : noteRepository.getCategories()) {
            categoryFilter.addItem(cat);
        }
        if (selected != null) {
            categoryFilter.setSelectedItem(selected);
        }
    }

    private void reloadList() {
        String query = searchField != null ? searchField.getText() : "";
        Object catObj = categoryFilter.getSelectedItem();
        String cat = catObj != null ? catObj.toString() : "All";
        List<Note> items = noteRepository.search(query, cat);

        listModel.clear();
        for (Note n : items) {
            listModel.addElement(n);
        }
    }

    @Override
    public void refreshData() {
        refreshCategories();
        reloadList();
        if (currentNote == null && !listModel.isEmpty()) {
            notesList.setSelectedIndex(0);
        }
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static class ColorWithAlpha {
        java.awt.Color selected() {
            return new java.awt.Color(0x2D, 0x3D, 0x6B);
        }
    }
}
