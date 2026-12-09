package com.nova.ui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/**
 * Crisp Graphics2D vector icons for navigation, logo, and weather conditions.
 */
public final class IconFactory {

    public enum NavIconType {
        DASHBOARD, CHAT, VOICE, CALCULATOR, NOTES, TASKS,
        REMINDERS, WEATHER, PASSWORD, CONVERTER, HISTORY, SETTINGS, ABOUT
    }

    private IconFactory() {
    }

    public static Icon createLogoIcon(int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);

                GradientPaint gp = new GradientPaint(0, 0, Theme.PRIMARY, size, size, Theme.ACCENT);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, size, size, size / 3, size / 3);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(Math.max(1.8f, size / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int m = size / 4;
                int b = size - m;
                // Stylized 'N' / AI spark emblem
                g2.drawLine(m, b, m, m);
                g2.drawLine(m, m, b, b);
                g2.drawLine(b, b, b, m);
                g2.fill(new Ellipse2D.Double(size / 2.0 - 2.5, m / 2.0, 5, 5));
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    public static Icon createNavIcon(NavIconType type, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                int p = 3;
                int s = size - 6;
                switch (type) {
                    case DASHBOARD -> {
                        int half = s / 2 - 1;
                        g2.drawRoundRect(p, p, half, half, 3, 3);
                        g2.drawRoundRect(p + half + 2, p, half, half, 3, 3);
                        g2.drawRoundRect(p, p + half + 2, half, half, 3, 3);
                        g2.drawRoundRect(p + half + 2, p + half + 2, half, half, 3, 3);
                    }
                    case CHAT -> {
                        g2.drawRoundRect(p, p + 1, s, s - 3, 5, 5);
                        g2.drawLine(p + 3, p + s / 2, p + s - 4, p + s / 2);
                    }
                    case VOICE -> {
                        g2.drawRoundRect(size / 2 - 3, p, 6, s - 5, 5, 5);
                        g2.drawArc(size / 2 - 6, p + 2, 12, s - 4, 180, 180);
                        g2.drawLine(size / 2, p + s - 2, size / 2, size - 2);
                    }
                    case CALCULATOR -> {
                        g2.drawRoundRect(p + 1, p, s - 2, s, 4, 4);
                        g2.drawLine(p + 3, p + 4, p + s - 3, p + 4);
                        g2.drawLine(p + 4, p + 8, p + 5, p + 8);
                        g2.drawLine(p + 8, p + 8, p + 9, p + 8);
                        g2.drawLine(p + 4, p + 11, p + 5, p + 11);
                        g2.drawLine(p + 8, p + 11, p + 9, p + 11);
                    }
                    case NOTES -> {
                        g2.drawRoundRect(p + 1, p, s - 2, s, 3, 3);
                        g2.drawLine(p + 4, p + 4, p + s - 4, p + 4);
                        g2.drawLine(p + 4, p + 8, p + s - 4, p + 8);
                        g2.drawLine(p + 4, p + 12, p + s - 6, p + 12);
                    }
                    case TASKS -> {
                        g2.drawRoundRect(p, p, s, s, 4, 4);
                        g2.drawLine(p + 3, p + s / 2, p + s / 2 - 1, p + s - 4);
                        g2.drawLine(p + s / 2 - 1, p + s - 4, p + s - 3, p + 4);
                    }
                    case REMINDERS -> {
                        g2.drawArc(p + 2, p + 1, s - 4, s - 3, 0, 180);
                        g2.drawLine(p + 2, p + s / 2 + 1, p + 2, p + s - 3);
                        g2.drawLine(p + s - 2, p + s / 2 + 1, p + s - 2, p + s - 3);
                        g2.drawLine(p, p + s - 3, p + s, p + s - 3);
                    }
                    case WEATHER -> {
                        g2.drawOval(p + 1, p + 2, 6, 6);
                        g2.drawRoundRect(p + 3, p + 6, s - 4, 6, 5, 5);
                    }
                    case PASSWORD -> {
                        g2.drawRoundRect(p + 1, p + 5, s - 2, s - 5, 3, 3);
                        g2.drawArc(p + 3, p, s - 6, 9, 0, 180);
                    }
                    case CONVERTER -> {
                        g2.drawLine(p + 1, p + 4, p + s - 1, p + 4);
                        g2.drawLine(p + s - 4, p + 1, p + s - 1, p + 4);
                        g2.drawLine(p + 1, p + s - 4, p + s - 1, p + s - 4);
                        g2.drawLine(p + 1, p + s - 4, p + 4, p + s - 1);
                    }
                    case HISTORY -> {
                        g2.drawOval(p, p, s, s);
                        g2.drawLine(size / 2, p + 3, size / 2, size / 2);
                        g2.drawLine(size / 2, size / 2, size / 2 + 3, size / 2 + 2);
                    }
                    case SETTINGS -> {
                        g2.drawOval(p + 3, p + 3, s - 6, s - 6);
                        g2.drawOval(p, p, s, s);
                    }
                    case ABOUT -> {
                        g2.drawOval(p, p, s, s);
                        g2.drawLine(size / 2, p + 4, size / 2, p + 4);
                        g2.drawLine(size / 2, p + 7, size / 2, p + s - 3);
                    }
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    public static Icon createWeatherIcon(String condition, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);

                String cond = condition == null ? "" : condition.toLowerCase();
                if (cond.contains("rain") || cond.contains("drizzle")) {
                    g2.setColor(Theme.TEXT_SECONDARY);
                    g2.fillRoundRect(size / 6, size / 4, size * 2 / 3, size / 3, 18, 18);
                    g2.setColor(Theme.PRIMARY);
                    g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    for (int i = 0; i < 3; i++) {
                        int dx = size / 3 + i * (size / 6);
                        g2.drawLine(dx, size * 2 / 3, dx - 3, size - 8);
                    }
                } else if (cond.contains("cloud")) {
                    g2.setColor(Theme.WARNING);
                    g2.fillOval(size / 5, size / 6, size / 3, size / 3);
                    g2.setColor(new Color(0xC5, 0xD0, 0xE6));
                    g2.fillRoundRect(size / 5, size / 3, size * 3 / 5, size / 3, 20, 20);
                } else {
                    g2.setColor(Theme.WARNING);
                    int r = size / 2;
                    g2.fillOval(size / 4, size / 4, r, r);
                    g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    for (int a = 0; a < 360; a += 45) {
                        double rad = Math.toRadians(a);
                        int x1 = (int) (size / 2.0 + Math.cos(rad) * (size * 0.33));
                        int y1 = (int) (size / 2.0 + Math.sin(rad) * (size * 0.33));
                        int x2 = (int) (size / 2.0 + Math.cos(rad) * (size * 0.44));
                        int y2 = (int) (size / 2.0 + Math.sin(rad) * (size * 0.44));
                        g2.drawLine(x1, y1, x2, y2);
                    }
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
}
