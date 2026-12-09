package com.nova.utilities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnitConverterTest {

    @Test
    void convertsAllSupportedUnitsAccurately() {
        assertEquals(6.2137119, UnitConverter.convert(10, UnitConverter.ConversionType.KM_TO_MILES), 1e-4);
        assertEquals(16.09344, UnitConverter.convert(10, UnitConverter.ConversionType.MILES_TO_KM), 1e-4);
        assertEquals(22.046226, UnitConverter.convert(10, UnitConverter.ConversionType.KG_TO_LBS), 1e-4);
        assertEquals(4.5359237, UnitConverter.convert(10, UnitConverter.ConversionType.LBS_TO_KG), 1e-4);
        assertEquals(212.0, UnitConverter.convert(100, UnitConverter.ConversionType.CELSIUS_TO_FAHRENHEIT), 1e-6);
        assertEquals(0.0, UnitConverter.convert(32, UnitConverter.ConversionType.FAHRENHEIT_TO_CELSIUS), 1e-6);
        assertEquals(32.808398, UnitConverter.convert(10, UnitConverter.ConversionType.METERS_TO_FEET), 1e-4);
        assertEquals(3.048, UnitConverter.convert(10, UnitConverter.ConversionType.FEET_TO_METERS), 1e-4);

        String formatted = UnitConverter.formatConversion(10, UnitConverter.ConversionType.KM_TO_MILES);
        assertTrue(formatted.contains("10 km = "));
        assertTrue(formatted.contains("mi"));
    }

    @Test
    void rejectsNullOrNonFiniteInput() {
        assertThrows(IllegalArgumentException.class,
                () -> UnitConverter.convert(10, null));
        assertThrows(IllegalArgumentException.class,
                () -> UnitConverter.convert(Double.NaN, UnitConverter.ConversionType.KM_TO_MILES));
    }
}
