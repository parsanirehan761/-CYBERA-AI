package com.nova.ui;

import com.nova.config.AppConfig;
import com.nova.models.Reminder;
import com.nova.storage.SettingsRepository;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Primary desktop application window with left sidebar navigation and CardLayout workspace.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentHost = new JPanel(cardLayout);
    private final Map<String, JPanel> registeredPanels = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final JPanel navListPanel = new JPanel();
    private final SettingsRepository settingsRepository;
    private String activeKey = "DASHBOARD";

    public MainFrame(SettingsRepository settingsRepository, Runnable onShutdown) {
        this.settingsRepository = settingsRepository;

        setTitle(AppConfig.APP_NAME + " — " + AppConfig.APP_TAGLINE);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 740));
        setSize(1320, 820);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (onShutdown != null) {
                    onShutdown.run();
                }
                dispose();
                System.exit(0);
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(buildSidebar(), BorderLayout.WEST);

        contentHost.setBackground(Theme.BG);
        root.add(contentHost, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        // Brand Header
        JPanel brand = new JPanel(new BorderLayout(12, 4));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(22, 18, 18, 18));

        JLabel logo = new JLabel(IconFactory.createLogoIcon(40));
        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel appTitle = new JLabel(AppConfig.APP_NAME);
        appTitle.setFont(Theme.FONT_SUBTITLE);
        appTitle.setForeground(Theme.TEXT);

        JLabel tagline = new JLabel(AppConfig.APP_CODENAME + " Assistant");
        tagline.setFont(Theme.FONT_SMALL);
        tagline.setForeground(Theme.TEXT_SECONDARY);

        textCol.add(appTitle);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(tagline);

        brand.add(logo, BorderLayout.WEST);
        brand.add(textCol, BorderLayout.CENTER);

        // Nav Buttons List
        navListPanel.setOpaque(false);
        navListPanel.setLayout(new BoxLayout(navListPanel, BoxLayout.Y_AXIS));
        navListPanel.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));

        JScrollPane navScroll = new JScrollPane(navListPanel);
        navScroll.setBorder(null);
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 18, 16, 18));
        JLabel ver = Theme.mutedLabel("v" + AppConfig.APP_VERSION + " • Local-First");
        footer.add(ver, BorderLayout.WEST);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navScroll, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    public void registerModule(String key, String label, IconFactory.NavIconType iconType, JPanel panel) {
        registeredPanels.put(key, panel);
        contentHost.add(panel, key);

        JButton btn = new JButton(label, IconFactory.createNavIcon(iconType, 18, Theme.TEXT_SECONDARY));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(12);
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setForeground(Theme.TEXT_SECONDARY);
        btn.setBackground(Theme.SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(215, 42));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.putClientProperty("iconType", iconType);

        btn.addActionListener(e -> navigateTo(key));
        navButtons.put(key, btn);

        navListPanel.add(btn);
        navListPanel.add(Box.createVerticalStrut(4));
    }

    public void navigateTo(String key) {
        if (!registeredPanels.containsKey(key)) {
            return;
        }
        activeKey = key;
        cardLayout.show(contentHost, key);

        JPanel panel = registeredPanels.get(key);
        if (panel instanceof RefreshablePanel refreshable) {
            refreshable.refreshData();
        }
        updateSidebarSelection();
    }

    public void refreshAllVisible() {
        JPanel current = registeredPanels.get(activeKey);
        if (current instanceof RefreshablePanel refreshable) {
            refreshable.refreshData();
        }
    }

    public void showReminderAlert(Reminder reminder) {
        if (settingsRepository.get().isSoundNotifications()) {
            Toolkit.getDefaultToolkit().beep();
        }
        String msg = reminder.getMessage().isBlank()
                ? "Scheduled for " + reminder.getRemindAt()
                : reminder.getMessage() + "\n\nScheduled for: " + reminder.getRemindAt();
        JOptionPane.showMessageDialog(
                this,
                msg,
                "Reminder Alert: " + reminder.getTitle(),
                JOptionPane.INFORMATION_MESSAGE
        );
        refreshAllVisible();
    }

    private void updateSidebarSelection() {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean selected = entry.getKey().equals(activeKey);
            JButton btn = entry.getValue();
            IconFactory.NavIconType type = (IconFactory.NavIconType) btn.getClientProperty("iconType");

            if (selected) {
                btn.setBackground(new Color(0x24, 0x2F, 0x4D));
                btn.setForeground(Theme.TEXT);
                btn.setIcon(IconFactory.createNavIcon(type, 18, Theme.PRIMARY));
            } else {
                btn.setBackground(Theme.SIDEBAR);
                btn.setForeground(Theme.TEXT_SECONDARY);
                btn.setIcon(IconFactory.createNavIcon(type, 18, Theme.TEXT_SECONDARY));
            }
        }
    }
}
