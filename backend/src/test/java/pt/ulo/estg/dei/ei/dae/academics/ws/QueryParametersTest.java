package pt.ulo.estg.dei.ei.dae.academics.ws;

import org.junit.jupiter.api.Test;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class QueryParametersTest {
    @Test
    void idsAreStrictPositiveIntegers() {
        assertEquals(23456, QueryParameters.id("23456", "orderId"));
        for (String value : new String[]{"0", "-1", "abc", "1.5", ""}) {
            assertThrows(IllegalArgumentException.class, () -> QueryParameters.id(value, "orderId"));
        }
        assertNull(QueryParameters.optionalId(null, "orderId"));
    }

    @Test
    void defaultsMatchOpenApi() {
        assertEquals(DeliveryStatus.IN_TRANSIT, QueryParameters.status(null));
        assertTrue(QueryParameters.active(null)); assertNull(QueryParameters.type(null));
    }

    @Test
    void unknownFiltersAreNotSilentlyIgnored() {
        assertThrows(IllegalArgumentException.class, () -> QueryParameters.status("ALL"));
        assertThrows(IllegalArgumentException.class, () -> QueryParameters.type("HUMIDITY"));
        assertThrows(IllegalArgumentException.class, () -> QueryParameters.active("yes"));
        assertThrows(IllegalArgumentException.class, () -> QueryParameters.sensorId("bad/id"));
    }

    @Test
    void timeOffsetsAreConvertedToUtcAndMissingOffsetsAreRejected() {
        assertEquals(Instant.parse("2026-11-01T10:00:00Z"), QueryParameters.time("2026-11-01T11:00:00+01:00", "from"));
        assertThrows(IllegalArgumentException.class, () -> QueryParameters.time("2026-11-01T10:00:00", "from"));
    }

    @Test
    void deliveryCannotBeReversed() {
        assertDoesNotThrow(() -> QueryParameters.delivered("DELIVERED"));
        assertThrows(IllegalArgumentException.class, () -> QueryParameters.delivered("IN_TRANSIT"));
    }
}
