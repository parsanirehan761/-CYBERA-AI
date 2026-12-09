package com.nova.ui;

import com.nova.utilities.PasswordGenerator;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSlider;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;

/**
 * Password Generator UI backed by java.security.SecureRandom.
 */
public class PasswordGeneratorPanel extends JPanel {

    private final JSlider lengthSlider;
    private final JLabel lengthValueLabel;
    private final JCheckBox upperBox;
    private final JCheckBox lowerBox;
    private final JCheckBox digitsBox;
    private final JCheckBox specialBox;
    private final JTextField outputField;
    private final JLabel strengthLabel;
    private final JProgressBar strengthBar;
    private final JLabel statusLabel;

    public PasswordGeneratorPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        RoundedPanel header = new RoundedPanel(new BorderLayout());
        header.setBorder(Theme.cardPadding(16));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.sectionTitle("Password Generator"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Theme.mutedLabel("Cryptographically secure password generation powered by SecureRandom"));
        header.add(titles, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 18));
        card.setBorder(Theme.cardPadding(24));

        // Output Row
        JPanel outputRow = new JPanel(new BorderLayout(10, 0));
        outputRow.setOpaque(false);

        outputField = Theme.styledField("Click Generate...");
        outputField.setEditable(false);
        outputField.setFont(new Font("Consolas", Font.BOLD, 20));

        JButton copyBtn = Theme.secondaryButton("Copy to Clipboard");
        copyBtn.addActionListener(e -> copyPassword());

        JButton genBtn = Theme.primaryButton("Generate Password");
        genBtn.addActionListener(e -> generatePassword());

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);
        btnGroup.add(copyBtn);
        btnGroup.add(genBtn);

        outputRow.add(outputField, BorderLayout.CENTER);
        outputRow.add(btnGroup, BorderLayout.EAST);

        // Controls
        JPanel controls = new JPanel();
        controls.setOpaque(false);
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));

        JPanel sliderRow = new JPanel(new BorderLayout(12, 0));
        sliderRow.setOpaque(false);
        lengthValueLabel = Theme.cardTitle("Length: 16");
        lengthSlider = new JSlider(6, 64, 16);
        lengthSlider.setOpaque(false);
        lengthSlider.setPaintTicks(true);
        lengthSlider.setMajorTickSpacing(10);
        lengthSlider.addChangeListener(e -> {
            lengthValueLabel.setText("Length: " + lengthSlider.getValue());
            if (!lengthSlider.getValueIsAdjusting()) {
                generatePassword();
            }
        });
        sliderRow.add(lengthValueLabel, BorderLayout.WEST);
        sliderRow.add(lengthSlider, BorderLayout.CENTER);

        JPanel checks = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 10));
        checks.setOpaque(false);
        upperBox = styledCheck("Uppercase (A-Z)", true);
        lowerBox = styledCheck("Lowercase (a-z)", true);
        digitsBox = styledCheck("Numbers (0-9)", true);
        specialBox = styledCheck("Special (!@#$...)", true);
        checks.add(upperBox);
        checks.add(lowerBox);
        checks.add(digitsBox);
        checks.add(specialBox);

        JPanel strengthRow = new JPanel(new BorderLayout(12, 6));
        strengthRow.setOpaque(false);
        strengthLabel = Theme.cardTitle("Strength: —");
        strengthBar = new JProgressBar(0, 100);
        strengthBar.setStringPainted(false);
        strengthBar.setBackground(Theme.CARD_ALT);
        strengthRow.add(strengthLabel, BorderLayout.WEST);
        strengthRow.add(strengthBar, BorderLayout.CENTER);

        statusLabel = Theme.mutedLabel("Ready.");

        controls.add(sliderRow);
        controls.add(Box.createVerticalStrut(12));
        controls.add(checks);
        controls.add(Box.createVerticalStrut(12));
        controls.add(strengthRow);
        controls.add(Box.createVerticalStrut(12));
        controls.add(statusLabel);

        card.add(outputRow, BorderLayout.NORTH);
        card.add(controls, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        generatePassword();
    }

    private JCheckBox styledCheck(String label, boolean selected) {
        JCheckBox cb = new JCheckBox(label, selected);
        cb.setOpaque(false);
        cb.setForeground(Theme.TEXT);
        cb.setFont(Theme.FONT_BODY);
        return cb;
    }

    private void generatePassword() {
        try {
            String pwd = PasswordGenerator.generate(
                    lengthSlider.getValue(),
                    upperBox.isSelected(),
                    lowerBox.isSelected(),
                    digitsBox.isSelected(),
                    specialBox.isSelected()
            );
            outputField.setText(pwd);
            String strength = PasswordGenerator.evaluateStrength(pwd);
            strengthLabel.setText("Strength: " + strength);
            switch (strength) {
                case "Very Strong" -> {
                    strengthBar.setValue(100);
                    strengthBar.setForeground(Theme.SUCCESS);
                }
                case "Strong" -> {
                    strengthBar.setValue(78);
                    strengthBar.setForeground(Theme.PRIMARY);
                }
                case "Moderate" -> {
                    strengthBar.setValue(52);
                    strengthBar.setForeground(Theme.WARNING);
                }
                default -> {
                    strengthBar.setValue(25);
                    strengthBar.setForeground(Theme.DANGER);
                }
            }
            statusLabel.setText("New password generated securely.");
            statusLabel.setForeground(Theme.TEXT_SECONDARY);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void copyPassword() {
        String pwd = outputField.getText();
        if (pwd == null || pwd.isBlank()) {
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(pwd), null);
        statusLabel.setText("Password copied to clipboard!");
        statusLabel.setForeground(Theme.SUCCESS);
    }
}
