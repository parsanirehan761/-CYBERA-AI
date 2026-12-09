package com.nova.ui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * Reusable Swing panel with smooth anti-aliased rounded corners and optional border.
 */
public class RoundedPanel extends JPanel {

    private int arc = 18;
    private Color borderColor;

    public RoundedPanel() {
        setOpaque(false);
        setBackground(Theme.CARD);
        this.borderColor = Theme.BORDER;
    }

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBackground(Theme.CARD);
        this.borderColor = Theme.BORDER;
    }

    public RoundedPanel(int arc, Color background, Color borderColor) {
        this.arc = arc;
        this.borderColor = borderColor;
        setOpaque(false);
        setBackground(background);
    }

    public void setArc(int arc) {
        this.arc = arc;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
