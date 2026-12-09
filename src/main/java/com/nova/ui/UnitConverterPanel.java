package com.nova.ui;

import com.nova.utilities.UnitConverter;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Unit Converter supporting distance, weight, and temperature conversions with validation.
 */
public class UnitConverterPanel extends JPanel {

    private final JTextField valueField;
    private final JComboBox<UnitConverter.ConversionType> typeCombo;
    private final JLabel resultLabel;
    private final JLabel errorLabel;

    public UnitConverterPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(Theme.cardPadding(24));

        RoundedPanel header = new RoundedPanel(new BorderLayout());
        header.setBorder(Theme.cardPadding(16));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.sectionTitle("Unit Converter"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Theme.mutedLabel("Fast bidirectional conversions for km/miles, kg/lbs, °C/°F, and meters/feet"));
        header.add(titles, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 20));
        card.setBorder(Theme.cardPadding(24));

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        inputRow.setOpaque(false);

        valueField = Theme.styledField("Enter number...");
        valueField.setPreferredSize(new Dimension(180, 40));
        valueField.setText("10");
        valueField.addActionListener(e -> convertNow());

        typeCombo = new JComboBox<>(UnitConverter.ConversionType.values());
        typeCombo.setFont(Theme.FONT_BODY);
        typeCombo.setPreferredSize(new Dimension(240, 40));
        typeCombo.addActionListener(e -> convertNow());

        JButton swapBtn = Theme.secondaryButton("⇄ Swap");
        swapBtn.addActionListener(e -> swapDirection());

        JButton convertBtn = Theme.primaryButton("Convert");
        convertBtn.addActionListener(e -> convertNow());

        inputRow.add(Theme.mutedLabel("Value:"));
        inputRow.add(valueField);
        inputRow.add(Theme.mutedLabel("Conversion:"));
        inputRow.add(typeCombo);
        inputRow.add(swapBtn);
        inputRow.add(convertBtn);

        RoundedPanel resultBox = new RoundedPanel(16, Theme.CARD_ALT, Theme.PRIMARY);
        resultBox.setLayout(new BoxLayout(resultBox, BoxLayout.Y_AXIS));
        resultBox.setBorder(Theme.cardPadding(24));

        resultLabel = new JLabel("10 km = 6.2137 mi");
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        resultLabel.setForeground(Theme.TEXT);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.FONT_BODY);
        errorLabel.setForeground(Theme.DANGER);

        resultBox.add(Theme.mutedLabel("Converted Result"));
        resultBox.add(Box.createVerticalStrut(8));
        resultBox.add(resultLabel);
        resultBox.add(Box.createVerticalStrut(8));
        resultBox.add(errorLabel);

        card.add(inputRow, BorderLayout.NORTH);
        card.add(resultBox, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        convertNow();
    }

    private void swapDirection() {
        UnitConverter.ConversionType current = (UnitConverter.ConversionType) typeCombo.getSelectedItem();
        if (current == null) {
            return;
        }
        UnitConverter.ConversionType opposite = switch (current) {
            case KM_TO_MILES -> UnitConverter.ConversionType.MILES_TO_KM;
            case MILES_TO_KM -> UnitConverter.ConversionType.KM_TO_MILES;
            case KG_TO_LBS -> UnitConverter.ConversionType.LBS_TO_KG;
            case LBS_TO_KG -> UnitConverter.ConversionType.KG_TO_LBS;
            case CELSIUS_TO_FAHRENHEIT -> UnitConverter.ConversionType.FAHRENHEIT_TO_CELSIUS;
            case FAHRENHEIT_TO_CELSIUS -> UnitConverter.ConversionType.CELSIUS_TO_FAHRENHEIT;
            case METERS_TO_FEET -> UnitConverter.ConversionType.FEET_TO_METERS;
            case FEET_TO_METERS -> UnitConverter.ConversionType.METERS_TO_FEET;
        };
        typeCombo.setSelectedItem(opposite);
        convertNow();
    }

    private void convertNow() {
        String raw = valueField.getText().trim();
        if (raw.isEmpty()) {
            errorLabel.setText("Please enter a numeric value.");
            return;
        }
        try {
            double val = Double.parseDouble(raw);
            UnitConverter.ConversionType type = (UnitConverter.ConversionType) typeCombo.getSelectedItem();
            resultLabel.setText(UnitConverter.formatConversion(val, type));
            errorLabel.setText(" ");
        } catch (NumberFormatException ex) {
            errorLabel.setText("Invalid number: \"" + raw + "\". Enter a valid decimal or integer.");
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }
}
