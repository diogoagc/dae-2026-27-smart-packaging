package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import org.junit.jupiter.api.Test;
import pt.ulo.estg.dei.ei.dae.academics.entities.SensorType;
import java.time.Instant;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ReadingValidationTest {
    @Test
    void temperatureAcceptsNegativeAndPositiveNumbers() {
        assertDoesNotThrow(() -> ReadingBean.validateValue(SensorType.TEMPERATURE, -18.5));
        assertDoesNotThrow(() -> ReadingBean.validateValue(SensorType.TEMPERATURE, 21));
    }

    @Test
    void pressureMustBePositive() {
        assertDoesNotThrow(() -> ReadingBean.validateValue(SensorType.ATMOSPHERIC_PRESSURE, 1013.2));
        assertThrows(IllegalArgumentException.class, () -> ReadingBean.validateValue(SensorType.ATMOSPHERIC_PRESSURE, 0));
        assertThrows(IllegalArgumentException.class, () -> ReadingBean.validateValue(SensorType.ATMOSPHERIC_PRESSURE, -1));
    }

    @Test
    void backendDoesNotInventAUniversalImpactThreshold() {
        assertDoesNotThrow(() -> ReadingBean.validateValue(SensorType.ACCELERATION, 1.2));
        assertDoesNotThrow(() -> ReadingBean.validateValue(SensorType.ACCELERATION, 0));
        assertThrows(IllegalArgumentException.class, () -> ReadingBean.validateValue(SensorType.ACCELERATION, -1));
    }

    @Test
    void numericSensorsRejectNonFiniteOrNonNumericValues() {
        for (Object value : new Object[]{Double.NaN, Double.POSITIVE_INFINITY, "5", Map.of("latitude", 1, "longitude", 2)}) {
            assertThrows(IllegalArgumentException.class, () -> ReadingBean.validateValue(SensorType.TEMPERATURE, value));
        }
        assertThrows(IllegalArgumentException.class, () -> ReadingBean.validateValue(SensorType.TEMPERATURE, null));
    }

    @Test
    void gpsAcceptsBoundsAndRejectsOtherShapes() {
        assertDoesNotThrow(() -> ReadingBean.validateValue(SensorType.GPS, Map.of("latitude", 90, "longitude", -180)));
        assertThrows(IllegalArgumentException.class, () -> ReadingBean.validateValue(SensorType.GPS, 4));
        assertThrows(IllegalArgumentException.class, () -> ReadingBean.validateValue(SensorType.GPS, Map.of("latitude", 91, "longitude", 0)));
        assertThrows(IllegalArgumentException.class, () -> ReadingBean.validateValue(SensorType.GPS, Map.of("latitude", 0)));
        assertThrows(IllegalArgumentException.class, () -> ReadingBean.validateValue(SensorType.GPS, Map.of("latitude", 0, "longitude", 0, "altitude", 3)));
    }

    @Test
    void historyBoundsAreInclusiveAndOrdered() {
        var first = Instant.parse("2026-11-01T10:00:00Z");
        var second = first.plusSeconds(1);
        assertDoesNotThrow(() -> ReadingBean.checkRange(first, first));
        assertDoesNotThrow(() -> ReadingBean.checkRange(first, second));
        assertDoesNotThrow(() -> ReadingBean.checkRange(null, second));
        assertThrows(IllegalArgumentException.class, () -> ReadingBean.checkRange(second, first));
    }
}
