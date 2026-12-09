package com.nova.ui;

import com.nova.services.WeatherService;
import com.nova.storage.SettingsRepository;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Weather Module integrating OpenWeatherMap via WeatherService on a background thread.
 * Shows clear setup instructions when no API key is configured.
 */
public class WeatherPanel extends JPanel implements RefreshablePanel {

    private final WeatherService weatherService;
    private final SettingsRepository settingsRepository;

    private JTextField cityField;
    private JButton searchButton;
    private JLabel weatherIconLabel;
    private JLabel cityTitleLabel;
    private JLabel temperatureLabel;
    private JLabel conditionLabel;
    private JLabel feelsLikeValue;
    private JLabel humidityValue;
    private JLabel windValue;
    private JLabel statusBanner;

    public WeatherPanel(WeatherService weatherService, SettingsRepository settingsRepository) {
        this.weatherService = weatherService;
        this.settingsRepository = settingsRepository;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        add(buildSearchBar(), BorderLayout.NORTH);
        add(buildWeatherDisplay(), BorderLayout.CENTER);

        refreshData();
    }

    private JPanel buildSearchBar() {
        RoundedPanel header = new RoundedPanel(new BorderLayout(12, 10));
        header.setBorder(Theme.cardPadding(18));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(Theme.sectionTitle("Weather Forecast"));
        left.add(Box.createVerticalStrut(4));
        left.add(Theme.mutedLabel("Live weather via OpenWeatherMap API (requires OPENWEATHER_API_KEY)"));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        searchRow.setOpaque(false);

        cityField = Theme.styledField("Enter city name...");
        cityField.setPreferredSize(new Dimension(220, 38));
        cityField.setText(settingsRepository.get().getDefaultCity());
        cityField.addActionListener(e -> searchWeather());

        searchButton = Theme.primaryButton("Check Weather");
        searchButton.addActionListener(e -> searchWeather());

        searchRow.add(cityField);
        searchRow.add(searchButton);

        header.add(left, BorderLayout.WEST);
        header.add(searchRow, BorderLayout.EAST);
        return header;
    }

    private JPanel buildWeatherDisplay() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 18));
        card.setBorder(Theme.cardPadding(24));

        JPanel hero = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 10));
        hero.setOpaque(false);

        weatherIconLabel = new JLabel(IconFactory.createWeatherIcon("Clear", 88));
        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));

        cityTitleLabel = new JLabel("—");
        cityTitleLabel.setFont(Theme.FONT_TITLE);
        cityTitleLabel.setForeground(Theme.TEXT);

        temperatureLabel = new JLabel("--°");
        temperatureLabel.setFont(new Font("Segoe UI", Font.BOLD, 44));
        temperatureLabel.setForeground(Theme.PRIMARY);

        conditionLabel = new JLabel("Ready to check weather");
        conditionLabel.setFont(Theme.FONT_SUBTITLE);
        conditionLabel.setForeground(Theme.TEXT_SECONDARY);

        heroText.add(cityTitleLabel);
        heroText.add(Box.createVerticalStrut(4));
        heroText.add(temperatureLabel);
        heroText.add(Box.createVerticalStrut(4));
        heroText.add(conditionLabel);

        hero.add(weatherIconLabel);
        hero.add(heroText);

        JPanel metrics = new JPanel(new GridLayout(1, 3, 14, 0));
        metrics.setOpaque(false);

        feelsLikeValue = createMetricValue("--");
        humidityValue = createMetricValue("--");
        windValue = createMetricValue("--");

        metrics.add(metricCard("Feels Like", feelsLikeValue));
        metrics.add(metricCard("Humidity", humidityValue));
        metrics.add(metricCard("Wind Speed", windValue));

        statusBanner = new JLabel(" ");
        statusBanner.setFont(Theme.FONT_BODY);
        statusBanner.setForeground(Theme.WARNING);

        card.add(hero, BorderLayout.NORTH);
        card.add(metrics, BorderLayout.CENTER);
        card.add(statusBanner, BorderLayout.SOUTH);
        return card;
    }

    private JLabel createMetricValue(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 22));
        l.setForeground(Theme.TEXT);
        return l;
    }

    private JPanel metricCard(String title, JLabel valueLabel) {
        RoundedPanel panel = new RoundedPanel(14, Theme.CARD_ALT, Theme.BORDER);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(Theme.cardPadding(16));
        panel.add(Theme.mutedLabel(title));
        panel.add(Box.createVerticalStrut(8));
        panel.add(valueLabel);
        return panel;
    }

    private void searchWeather() {
        String city = cityField.getText().trim();
        if (city.isEmpty()) {
            statusBanner.setText("Please enter a city name.");
            statusBanner.setForeground(Theme.WARNING);
            return;
        }
        searchButton.setEnabled(false);
        statusBanner.setText("Fetching weather for " + city + "...");
        statusBanner.setForeground(Theme.PRIMARY);

        SwingWorker<WeatherService.WeatherData, Void> worker = new SwingWorker<>() {
            @Override
            protected WeatherService.WeatherData doInBackground() {
                return weatherService.fetchWeather(city, settingsRepository.get().getTemperatureUnit());
            }

            @Override
            protected void done() {
                searchButton.setEnabled(true);
                try {
                    applyWeatherData(get());
                } catch (Exception e) {
                    statusBanner.setText("Error retrieving weather: " + e.getMessage());
                    statusBanner.setForeground(Theme.DANGER);
                }
            }
        };
        worker.execute();
    }

    private void applyWeatherData(WeatherService.WeatherData data) {
        if (data.apiKeyMissing()) {
            cityTitleLabel.setText("Weather API Setup Required");
            temperatureLabel.setText("N/A");
            conditionLabel.setText("No OPENWEATHER_API_KEY configured");
            feelsLikeValue.setText("--");
            humidityValue.setText("--");
            windValue.setText("--");
            weatherIconLabel.setIcon(IconFactory.createWeatherIcon("Cloud", 88));
            statusBanner.setText("<html>Setup: Create a free OpenWeatherMap API key and set <b>OPENWEATHER_API_KEY</b> in your OS environment or <code>.env</code> file, then restart or click Check Weather.</html>");
            statusBanner.setForeground(Theme.WARNING);
            return;
        }

        if (!data.success()) {
            statusBanner.setText(data.errorMessage());
            statusBanner.setForeground(Theme.DANGER);
            return;
        }

        String location = data.country().isEmpty() ? data.city() : data.city() + ", " + data.country();
        cityTitleLabel.setText(location);
        temperatureLabel.setText(String.format("%.1f%s", data.temperature(), data.unitSymbol()));
        conditionLabel.setText(data.condition() + " — " + data.description());
        feelsLikeValue.setText(String.format("%.1f%s", data.feelsLike(), data.unitSymbol()));
        humidityValue.setText(data.humidity() + "%");
        windValue.setText(String.format("%.1f %s", data.windSpeed(), data.windUnit()));
        weatherIconLabel.setIcon(IconFactory.createWeatherIcon(data.condition(), 88));
        statusBanner.setText("Weather updated successfully.");
        statusBanner.setForeground(Theme.SUCCESS);
    }

    @Override
    public void refreshData() {
        if (!weatherService.isConfigured()) {
            applyWeatherData(WeatherService.WeatherData.missingKey());
        } else {
            statusBanner.setText("Ready. Click 'Check Weather' to fetch live data.");
            statusBanner.setForeground(Theme.TEXT_SECONDARY);
        }
    }
}
