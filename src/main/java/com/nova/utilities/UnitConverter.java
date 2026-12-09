package com.nova.utilities;

import java.text.DecimalFormat;

/**
 * Bidirectional unit converter supporting length, weight, and temperature units.
 */
public final class UnitConverter {

    public enum ConversionType {
        KM_TO_MILES("Kilometers → Miles", "km", "mi"),
        MILES_TO_KM("Miles → Kilometers", "mi", "km"),
        KG_TO_LBS("Kilograms → Pounds", "kg", "lbs"),
        LBS_TO_KG("Pounds → Kilograms", "lbs", "kg"),
        CELSIUS_TO_FAHRENHEIT("Celsius → Fahrenheit", "°C", "°F"),
        FAHRENHEIT_TO_CELSIUS("Fahrenheit → Celsius", "°F", "°C"),
        METERS_TO_FEET("Meters → Feet", "m", "ft"),
        FEET_TO_METERS("Feet → Meters", "ft", "m");

        private final String label;
        private final String fromUnit;
        private final String toUnit;

        ConversionType(String label, String fromUnit, String toUnit) {
            this.label = label;
            this.fromUnit = fromUnit;
            this.toUnit = toUnit;
        }

        public String getLabel() {
            return label;
        }

        public String getFromUnit() {
            return fromUnit;
        }

        public String getToUnit() {
            return toUnit;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final double KM_PER_MILE = 1.609344;
    private static final double LBS_PER_KG = 2.20462262185;
    private static final double FEET_PER_METER = 3.280839895;

    private UnitConverter() {
    }

    public static double convert(double value, ConversionType type) {
        if (type == null) {
            throw new IllegalArgumentException("Conversion type must not be null.");
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException("Input value must be a valid finite number.");
        }

        return switch (type) {
            case KM_TO_MILES -> value / KM_PER_MILE;
            case MILES_TO_KM -> value * KM_PER_MILE;
            case KG_TO_LBS -> value * LBS_PER_KG;
            case LBS_TO_KG -> value / LBS_PER_KG;
            case CELSIUS_TO_FAHRENHEIT -> (value * 9.0 / 5.0) + 32.0;
            case FAHRENHEIT_TO_CELSIUS -> (value - 32.0) * 5.0 / 9.0;
            case METERS_TO_FEET -> value * FEET_PER_METER;
            case FEET_TO_METERS -> value / FEET_PER_METER;
        };
    }

    public static String formatConversion(double input, ConversionType type) {
        double result = convert(input, type);
        DecimalFormat df = new DecimalFormat("#,##0.####");
        return String.format("%s %s = %s %s",
                df.format(input), type.getFromUnit(),
                df.format(result), type.getToUnit());
    }
}
