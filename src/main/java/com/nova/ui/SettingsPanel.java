package com.nova.ui;

import com.nova.config.AppConfig;
import com.nova.models.UserSettings;
import com.nova.storage.SettingsRepository;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Settings panel managing user profile, preferences, optional external AI configuration,
 * and local data directory inspection.
 */
public class SettingsPanel extends JPanel implements RefreshablePanel {

    private final SettingsRepository settingsRepository;
    private final Runnable onSettingsSaved;

    private JTextField userNameField;
    private JTextField defaultCityField;
    private JComboBox<String> unitCombo;
    private JCheckBox voiceAutoSpeakBox;
    private JCheckBox soundNotificationsBox;
    private JCheckBox externalAiBox;
    private JTextField aiEndpointField;
    private JTextField aiModelField;
    private JLabel apiKeyStatusLabel;
    private JLabel weatherKeyStatusLabel;

    public SettingsPanel(SettingsRepository settingsRepository, Runnable onSettingsSaved) {
        this.settingsRepository = settingsRepository;
        this.onSettingsSaved = onSettingsSaved;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);

        refreshData();
    }

    private JPanel buildHeader() {
        RoundedPanel header = new RoundedPanel(new BorderLayout());
        header.setBorder(Theme.cardPadding(16));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.sectionTitle("Settings & Preferences"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Theme.mutedLabel("Customize CYBERA AI behavior and optional external API integrations"));
        header.add(titles, BorderLayout.WEST);
        return header;
    }

    private JPanel buildForm() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 16));
        card.setBorder(Theme.cardPadding(24));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        userNameField = Theme.styledField("Your name");
        defaultCityField = Theme.styledField("Default city");
        unitCombo = new JComboBox<>(new String[]{"metric (°C)", "imperial (°F)"});
        voiceAutoSpeakBox = new JCheckBox("Auto-speak assistant chat replies");
        voiceAutoSpeakBox.setOpaque(false);
        voiceAutoSpeakBox.setForeground(Theme.TEXT);

        soundNotificationsBox = new JCheckBox("Play sound alerts for due reminders");
        soundNotificationsBox.setOpaque(false);
        soundNotificationsBox.setForeground(Theme.TEXT);

        externalAiBox = new JCheckBox("Enable optional External AI Provider for unknown prompts");
        externalAiBox.setOpaque(false);
        externalAiBox.setForeground(Theme.TEXT);

        aiEndpointField = Theme.styledField("https://api.openai.com/v1/chat/completions");
        aiModelField = Theme.styledField("gpt-4o-mini");

        apiKeyStatusLabel = Theme.mutedLabel("");
        weatherKeyStatusLabel = Theme.mutedLabel("");
        JLabel dataDirLabel = Theme.mutedLabel(AppConfig.getDataDirectory().toAbsolutePath().toString());

        int row = 0;
        addRow(grid, gbc, row++, "Display Name:", userNameField);
        addRow(grid, gbc, row++, "Default Weather City:", defaultCityField);
        addRow(grid, gbc, row++, "Temperature Units:", unitCombo);
        addRow(grid, gbc, row++, "Voice Preferences:", voiceAutoSpeakBox);
        addRow(grid, gbc, row++, "Notifications:", soundNotificationsBox);
        addRow(grid, gbc, row++, "External AI Mode:", externalAiBox);
        addRow(grid, gbc, row++, "AI API Endpoint:", aiEndpointField);
        addRow(grid, gbc, row++, "AI Model Name:", aiModelField);
        addRow(grid, gbc, row++, "CYBERA_AI_API_KEY:", apiKeyStatusLabel);
        addRow(grid, gbc, row++, "OPENWEATHER_API_KEY:", weatherKeyStatusLabel);
        addRow(grid, gbc, row, "Local Storage Path:", dataDirLabel);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton saveBtn = Theme.primaryButton("Save Settings");
        saveBtn.setPreferredSize(new Dimension(150, 40));
        saveBtn.addActionListener(e -> saveSettings());
        footer.add(saveBtn);

        card.add(grid, BorderLayout.NORTH);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.25;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(Theme.FONT_BODY_BOLD);
        lbl.setForeground(Theme.TEXT);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        panel.add(comp, gbc);
    }

    private void saveSettings() {
        UserSettings s = settingsRepository.get();
        s.setUserName(userNameField.getText());
        s.setDefaultCity(defaultCityField.getText());
        s.setTemperatureUnit(unitCombo.getSelectedIndex() == 1 ? "imperial" : "metric");
        s.setVoiceAutoSpeak(voiceAutoSpeakBox.isSelected());
        s.setSoundNotifications(soundNotificationsBox.isSelected());
        s.setExternalAiEnabled(externalAiBox.isSelected());
        s.setAiEndpoint(aiEndpointField.getText());
        s.setAiModel(aiModelField.getText());

        settingsRepository.save(s);
        if (onSettingsSaved != null) {
            onSettingsSaved.run();
        }
        JOptionPane.showMessageDialog(this, "Settings saved successfully.", "Settings", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void refreshData() {
        UserSettings s = settingsRepository.get();
        userNameField.setText(s.getUserName());
        defaultCityField.setText(s.getDefaultCity());
        unitCombo.setSelectedIndex("imperial".equals(s.getTemperatureUnit()) ? 1 : 0);
        voiceAutoSpeakBox.setSelected(s.isVoiceAutoSpeak());
        soundNotificationsBox.setSelected(s.isSoundNotifications());
        externalAiBox.setSelected(s.isExternalAiEnabled());
        aiEndpointField.setText(s.getAiEndpoint().isBlank() ? AppConfig.getAiEndpoint() : s.getAiEndpoint());
        aiModelField.setText(s.getAiModel());

        boolean hasAiKey = AppConfig.getAiApiKey() != null;
        apiKeyStatusLabel.setText(hasAiKey
                ? "Configured via environment/.env"
                : "Not set (set CYBERA_AI_API_KEY in env or .env; local engine works without it)");
        apiKeyStatusLabel.setForeground(hasAiKey ? Theme.SUCCESS : Theme.TEXT_SECONDARY);

        boolean hasWeatherKey = AppConfig.getWeatherApiKey() != null;
        weatherKeyStatusLabel.setText(hasWeatherKey
                ? "Configured via environment/.env"
                : "Not set (set OPENWEATHER_API_KEY in env or .env)");
        weatherKeyStatusLabel.setForeground(hasWeatherKey ? Theme.SUCCESS : Theme.TEXT_SECONDARY);
    }
}
