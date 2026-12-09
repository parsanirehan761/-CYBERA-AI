package com.nova.ui;

import com.nova.config.AppConfig;
import com.nova.services.SystemInfoService;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * About & System Information panel detailing CYBERA AI architecture and live JVM/OS metrics.
 */
public class AboutPanel extends JPanel implements RefreshablePanel {

    private final SystemInfoService systemInfoService;

    private JLabel osVal;
    private JLabel osVerVal;
    private JLabel javaVal;
    private JLabel availMemVal;
    private JLabel maxMemVal;
    private JLabel cpuVal;
    private JLabel uptimeVal;

    public AboutPanel(SystemInfoService systemInfoService) {
        this.systemInfoService = systemInfoService;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        add(buildHero(), BorderLayout.NORTH);
        add(buildSystemCard(), BorderLayout.CENTER);

        refreshData();
    }

    private JPanel buildHero() {
        RoundedPanel hero = new RoundedPanel(new BorderLayout(18, 10));
        hero.setBorder(Theme.cardPadding(22));

        JLabel logo = new JLabel(IconFactory.createLogoIcon(64));
        hero.add(logo, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel title = Theme.sectionTitle(AppConfig.APP_NAME + " (" + AppConfig.APP_CODENAME + ") v" + AppConfig.APP_VERSION);
        JLabel sub = Theme.mutedLabel(AppConfig.APP_TAGLINE + " — Built with Java 17, Swing, FlatLaf, Gson & SOLID OOP Architecture");

        JTextArea desc = new JTextArea(
                "CYBERA AI is a complete desktop smart assistant featuring local command processing, "
                        + "persistent JSON storage for notes/tasks/reminders/chats, asynchronous voice I/O, "
                        + "an expression calculator, SecureRandom password generator, unit converter, "
                        + "and optional OpenWeatherMap & external AI API integration.");
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setOpaque(false);
        desc.setFont(Theme.FONT_BODY);
        desc.setForeground(Theme.TEXT);

        info.add(title);
        info.add(Box.createVerticalStrut(4));
        info.add(sub);
        info.add(Box.createVerticalStrut(10));
        info.add(desc);

        hero.add(info, BorderLayout.CENTER);
        return hero;
    }

    private JPanel buildSystemCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14));
        card.setBorder(Theme.cardPadding(22));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.cardTitle("Live System Information"), BorderLayout.WEST);

        JButton refreshBtn = Theme.secondaryButton("Refresh Metrics");
        refreshBtn.addActionListener(e -> refreshData());
        top.add(refreshBtn, BorderLayout.EAST);

        JPanel grid = new JPanel(new GridLayout(4, 2, 14, 14));
        grid.setOpaque(false);

        osVal = metricValue();
        osVerVal = metricValue();
        javaVal = metricValue();
        availMemVal = metricValue();
        maxMemVal = metricValue();
        cpuVal = metricValue();
        uptimeVal = metricValue();

        grid.add(infoTile("Operating System", osVal));
        grid.add(infoTile("OS Version & Arch", osVerVal));
        grid.add(infoTile("Java Version", javaVal));
        grid.add(infoTile("Processor Count", cpuVal));
        grid.add(infoTile("Available JVM Memory", availMemVal));
        grid.add(infoTile("Maximum JVM Memory", maxMemVal));
        grid.add(infoTile("Application Uptime", uptimeVal));
        grid.add(infoTile("Storage Location", new JLabel(AppConfig.getDataDirectory().toString())));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottom.setOpaque(false);
        bottom.add(Theme.mutedLabel("All core features run locally offline without paid APIs."));

        card.add(top, BorderLayout.NORTH);
        card.add(grid, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private JLabel metricValue() {
        JLabel l = new JLabel("—");
        l.setFont(Theme.FONT_SUBTITLE);
        l.setForeground(Theme.TEXT);
        return l;
    }

    private JPanel infoTile(String title, JLabel valLabel) {
        RoundedPanel tile = new RoundedPanel(12, Theme.CARD_ALT, Theme.BORDER);
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBorder(Theme.cardPadding(14));
        valLabel.setForeground(Theme.TEXT);
        valLabel.setFont(Theme.FONT_BODY_BOLD);
        tile.add(Theme.mutedLabel(title));
        tile.add(Box.createVerticalStrut(6));
        tile.add(valLabel);
        return tile;
    }

    @Override
    public void refreshData() {
        SystemInfoService.SystemSnapshot snap = systemInfoService.getSnapshot();
        osVal.setText(snap.osName());
        osVerVal.setText(snap.osVersion() + " (" + snap.osArch() + ")");
        javaVal.setText(snap.javaVersion());
        cpuVal.setText(snap.processors() + " logical cores");
        availMemVal.setText(snap.availableMemoryMb() + " MB (used: " + snap.usedMemoryMb() + " MB)");
        maxMemVal.setText(snap.maxMemoryMb() + " MB");
        uptimeVal.setText(snap.uptimeFormatted());
    }
}
