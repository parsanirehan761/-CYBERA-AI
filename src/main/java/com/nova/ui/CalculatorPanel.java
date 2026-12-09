package com.nova.ui;

import com.nova.utilities.Calculator;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Advanced calculator module supporting arithmetic, modulus, percentage,
 * power, square root, decimal operations, expression parsing, and validation.
 */
public class CalculatorPanel extends JPanel {

    private final JTextField expressionField;
    private final JLabel resultLabel;
    private final JLabel errorLabel;
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();

    public CalculatorPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        // Top header
        RoundedPanel header = new RoundedPanel(new BorderLayout());
        header.setBorder(Theme.cardPadding(16));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.sectionTitle("Smart Calculator"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Theme.mutedLabel("Supports +, -, *, /, %, ^, sqrt(), parentheses, and keyboard input"));
        header.add(titles, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Main Calculator Card
        RoundedPanel calcCard = new RoundedPanel(new BorderLayout(0, 14));
        calcCard.setBorder(Theme.cardPadding(20));

        JPanel displayPanel = new JPanel();
        displayPanel.setOpaque(false);
        displayPanel.setLayout(new BoxLayout(displayPanel, BoxLayout.Y_AXIS));

        expressionField = Theme.styledField("Type expression e.g. (250 * 45) + sqrt(144)");
        expressionField.setFont(new Font("Consolas", Font.PLAIN, 20));
        expressionField.setHorizontalAlignment(JTextField.RIGHT);
        expressionField.addActionListener(e -> evaluateCurrent());

        resultLabel = new JLabel("0");
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        resultLabel.setForeground(Theme.PRIMARY);
        resultLabel.setAlignmentX(RIGHT_ALIGNMENT);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(RIGHT_ALIGNMENT);

        displayPanel.add(expressionField);
        displayPanel.add(Box.createVerticalStrut(10));
        displayPanel.add(resultLabel);
        displayPanel.add(Box.createVerticalStrut(4));
        displayPanel.add(errorLabel);

        // Keypad grid (6 rows x 4 cols)
        JPanel keypad = new JPanel(new GridLayout(6, 4, 10, 10));
        keypad.setOpaque(false);

        String[] keys = {
                "C", "⌫", "(", ")",
                "√", "^", "%", "÷",
                "7", "8", "9", "×",
                "4", "5", "6", "−",
                "1", "2", "3", "+",
                "±", "0", ".", "="
        };

        for (String key : keys) {
            keypad.add(createKeyButton(key));
        }

        calcCard.add(displayPanel, BorderLayout.NORTH);
        calcCard.add(keypad, BorderLayout.CENTER);

        // History Card
        RoundedPanel historyCard = new RoundedPanel(new BorderLayout(0, 10));
        historyCard.setBorder(Theme.cardPadding(18));
        historyCard.setPreferredSize(new Dimension(280, 0));

        JPanel histTop = new JPanel(new BorderLayout());
        histTop.setOpaque(false);
        histTop.add(Theme.cardTitle("History"), BorderLayout.WEST);
        JButton clearHist = Theme.secondaryButton("Clear");
        clearHist.addActionListener(e -> historyModel.clear());
        histTop.add(clearHist, BorderLayout.EAST);

        JList<String> historyList = new JList<>(historyModel);
        historyList.setBackground(Theme.CARD_ALT);
        historyList.setForeground(Theme.TEXT);
        historyList.setFont(Theme.FONT_MONO);
        historyList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = historyList.getSelectedValue();
                if (selected != null && selected.contains("=")) {
                    expressionField.setText(selected.substring(0, selected.indexOf('=')).trim());
                }
            }
        });

        historyCard.add(histTop, BorderLayout.NORTH);
        historyCard.add(new JScrollPane(historyList), BorderLayout.CENTER);

        add(calcCard, BorderLayout.CENTER);
        add(historyCard, BorderLayout.EAST);
    }

    private JButton createKeyButton(String key) {
        JButton btn = new JButton(key);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 17));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        if ("=".equals(key)) {
            btn.setBackground(Theme.PRIMARY);
            btn.setForeground(Color.WHITE);
        } else if ("C".equals(key) || "⌫".equals(key)) {
            btn.setBackground(new Color(0x3E, 0x26, 0x32));
            btn.setForeground(Theme.DANGER);
        } else if ("÷×−+^%√()".contains(key)) {
            btn.setBackground(new Color(0x28, 0x31, 0x4A));
            btn.setForeground(Theme.PRIMARY_HOVER);
        } else {
            btn.setBackground(Theme.CARD_ALT);
            btn.setForeground(Theme.TEXT);
        }

        btn.addActionListener(e -> handleKeyPress(key));
        return btn;
    }

    private void handleKeyPress(String key) {
        errorLabel.setText(" ");
        String current = expressionField.getText();
        switch (key) {
            case "C" -> {
                expressionField.setText("");
                resultLabel.setText("0");
            }
            case "⌫" -> {
                if (!current.isEmpty()) {
                    expressionField.setText(current.substring(0, current.length() - 1));
                }
            }
            case "=" -> evaluateCurrent();
            case "√" -> expressionField.setText(current + "sqrt(");
            case "×" -> expressionField.setText(current + " * ");
            case "÷" -> expressionField.setText(current + " / ");
            case "−" -> expressionField.setText(current + " - ");
            case "+" -> expressionField.setText(current + " + ");
            case "%" -> expressionField.setText(current + " % ");
            case "^" -> expressionField.setText(current + "^");
            case "±" -> {
                if (current.startsWith("-")) {
                    expressionField.setText(current.substring(1));
                } else {
                    expressionField.setText("-" + current);
                }
            }
            default -> expressionField.setText(current + key);
        }
        expressionField.requestFocusInWindow();
    }

    private void evaluateCurrent() {
        String expr = expressionField.getText().trim();
        if (expr.isEmpty()) {
            errorLabel.setText("Enter an expression to calculate.");
            return;
        }
        try {
            double val = Calculator.evaluate(expr);
            String formatted = Calculator.formatResult(val);
            resultLabel.setText(formatted);
            errorLabel.setText(" ");
            historyModel.add(0, expr + " = " + formatted);
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }
}
