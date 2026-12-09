package com.nova.ui;

import com.nova.models.ChatMessage;
import com.nova.storage.ChatRepository;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Searchable Chat History archive displaying timestamps, senders, intent tags, and full messages.
 */
public class ChatHistoryPanel extends JPanel implements RefreshablePanel {

    private final ChatRepository chatRepository;
    private final Consumer<String> navigator;

    private JTextField searchField;
    private JLabel countLabel;
    private HistoryTableModel tableModel;
    private JTable table;

    public ChatHistoryPanel(ChatRepository chatRepository, Consumer<String> navigator) {
        this.chatRepository = chatRepository;
        this.navigator = navigator;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);

        refreshData();
    }

    private JPanel buildHeader() {
        RoundedPanel header = new RoundedPanel(new BorderLayout(12, 8));
        header.setBorder(Theme.cardPadding(16));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(Theme.sectionTitle("Chat History"));
        left.add(Box.createVerticalStrut(4));
        countLabel = Theme.mutedLabel("0 messages stored");
        left.add(countLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton openChatBtn = Theme.primaryButton("Go to AI Chat");
        openChatBtn.addActionListener(e -> navigator.accept("CHAT"));

        JButton clearBtn = Theme.dangerButton("Clear History");
        clearBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Permanently delete all chat history?", "Clear Chat History", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                chatRepository.clear();
                refreshData();
            }
        });

        right.add(openChatBtn);
        right.add(clearBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildTableCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(Theme.cardPadding(16));

        searchField = Theme.styledField("Search conversation history...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { reload(); }
            @Override
            public void removeUpdate(DocumentEvent e) { reload(); }
            @Override
            public void changedUpdate(DocumentEvent e) { reload(); }
        });

        tableModel = new HistoryTableModel();
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(34);
        table.setFont(Theme.FONT_BODY);
        table.setShowGrid(false);
        table.getColumnModel().getColumn(0).setMaxWidth(160);
        table.getColumnModel().getColumn(1).setMaxWidth(110);
        table.getColumnModel().getColumn(2).setMaxWidth(140);

        JButton inspectBtn = Theme.secondaryButton("View Selected Message");
        inspectBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a row to view the full message.", "Chat History", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            ChatMessage msg = tableModel.getAt(row);
            JOptionPane.showMessageDialog(this,
                    msg.getSender() + " (" + DateTimeUtil.formatIsoForDisplay(msg.getTimestamp()) + "):\n\n" + msg.getContent(),
                    "Message Details", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(inspectBtn);

        card.add(searchField, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void reload() {
        List<ChatMessage> results = chatRepository.search(searchField.getText());
        tableModel.setMessages(results);
        countLabel.setText(results.size() + " message(s) shown (" + chatRepository.count() + " total saved)");
    }

    @Override
    public void refreshData() {
        reload();
    }

    private static class HistoryTableModel extends AbstractTableModel {
        private final String[] columns = {"Timestamp", "Sender", "Intent", "Message"};
        private List<ChatMessage> items = new ArrayList<>();

        void setMessages(List<ChatMessage> list) {
            this.items = new ArrayList<>(list);
            fireTableDataChanged();
        }

        ChatMessage getAt(int row) {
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
            ChatMessage m = items.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> DateTimeUtil.formatIsoForDisplay(m.getTimestamp());
                case 1 -> m.getSender().name();
                case 2 -> m.getIntentTag() != null ? m.getIntentTag() : "—";
                case 3 -> m.getContent().replace('\n', ' ');
                default -> "";
            };
        }
    }
}
