package com.nova.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.nova.config.AppConfig;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/**
 * Centralized UI theme colors, typography, and FlatLaf configuration.
 */
public final class Theme {

    public static final Color BG = Color.decode(AppConfig.COLOR_BG_HEX);
    public static final Color SIDEBAR = Color.decode(AppConfig.COLOR_SIDEBAR_HEX);
    public static final Color CARD = Color.decode(AppConfig.COLOR_CARD_HEX);
    public static final Color CARD_ALT = Color.decode(AppConfig.COLOR_CARD_ALT_HEX);
    public static final Color BORDER = new Color(0x2B, 0x33, 0x4A);
    public static final Color PRIMARY = Color.decode(AppConfig.COLOR_PRIMARY_HEX);
    public static final Color PRIMARY_HOVER = new Color(0x82, 0x9E, 0xFF);
    public static final Color ACCENT = Color.decode(AppConfig.COLOR_ACCENT_HEX);
    public static final Color SUCCESS = Color.decode(AppConfig.COLOR_SUCCESS_HEX);
    public static final Color WARNING = Color.decode(AppConfig.COLOR_WARNING_HEX);
    public static final Color DANGER = Color.decode(AppConfig.COLOR_DANGER_HEX);
    public static final Color TEXT = Color.decode(AppConfig.COLOR_TEXT_HEX);
    public static final Color TEXT_SECONDARY = Color.decode(AppConfig.COLOR_TEXT_SECONDARY_HEX);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 14);

    private Theme() {
    }

    public static void installLookAndFeel() {
        FlatDarkLaf.setup();
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("TextField.background", CARD_ALT);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("TextArea.background", CARD_ALT);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("TextArea.caretForeground", TEXT);
        UIManager.put("ComboBox.background", CARD_ALT);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("List.background", CARD);
        UIManager.put("List.foreground", TEXT);
        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("TableHeader.background", CARD_ALT);
        UIManager.put("TableHeader.foreground", TEXT_SECONDARY);
        UIManager.put("ScrollBar.thumb", new Color(0x36, 0x41, 0x5C));
        UIManager.put("ScrollBar.track", BG);
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("defaultFont", FONT_BODY);
    }

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(CARD_ALT);
        btn.setForeground(TEXT);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(new Color(0x4A, 0x22, 0x29));
        btn.setForeground(DANGER);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DANGER, 1),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        return btn;
    }

    public static JTextField styledField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
        field.setBackground(CARD_ALT);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.putClientProperty("JTextField.placeholderText", placeholder);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return field;
    }

    public static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel cardTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SUBTITLE);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    public static Border cardPadding(int pad) {
        return BorderFactory.createEmptyBorder(pad, pad, pad, pad);
    }
}
