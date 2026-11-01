package pt.ulo.estg.dei.ei.dae.academics.dtos;

import org.junit.jupiter.api.Test;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DtoMappingTest {
    private ShippingPackage volume() {
        var order = new CustomerOrder(23456, new Customer(10001, "Maria Silva"));
        var volume = new ShippingPackage(2, 2, PackagingType.STANDARD_BOX); order.addPackage(volume);
        volume.addProduct(new Product("TV", "Television", ProductType.ELECTRONICS, 1));
        volume.addProduct(new Product("CABLE", "Cable", ProductType.ELECTRONICS, 2));
        return volume;
    }

    private Reading reading(ShippingPackage volume, Product product) {
        var sensor = new Sensor("ACC-1", SensorType.ACCELERATION, product); volume.addSensor(sensor);
        var reading = new Reading(sensor, Instant.parse("2026-11-01T10:00:00Z"), 5.0, null, null);
        reading.setId(501L); return reading;
    }

    @Test
    void productImpactOnlyIncludesItsProduct() {
        var volume = volume(); var dto = ImpactDTO.from(reading(volume, volume.getProducts().getFirst()));
        assertEquals(1, dto.getProducts().size()); assertEquals("TV", dto.getProducts().getFirst().getCode());
        assertEquals(23456, dto.getOrderId()); assertEquals(2, dto.getPackageNumber());
        assertEquals(10001, dto.getCustomer().getId()); assertEquals("g", dto.getUnit());
    }

    @Test
    void volumeImpactIncludesEveryContainedProduct() {
        var dto = ImpactDTO.from(reading(volume(), null)); assertEquals(2, dto.getProducts().size());
    }

    @Test
    void activeSensorWithoutReadingsIsRepresentedExplicitly() {
        var volume = volume(); var sensor = new Sensor("TEMP-NEW", SensorType.TEMPERATURE, null); volume.addSensor(sensor);
        var dto = LatestReadingDTO.from(sensor, null);
        assertEquals("TEMP-NEW", dto.getSensorId()); assertNull(dto.getReading()); assertNull(dto.getProductCode());
    }

    @Test
    void gpsAndNumericReadingsUseDifferentValueShapes() {
        var volume = volume(); var sensor = new Sensor("GPS-1", SensorType.GPS, null); volume.addSensor(sensor);
        var gps = new Reading(sensor, Instant.parse("2026-11-01T10:00:00Z"), null, 39.744, -8.807); gps.setId(502L);
        var dto = ReadingDTO.from(gps);
        assertInstanceOf(PositionDTO.class, dto.getValue()); assertEquals("degrees", dto.getUnit());
        assertEquals("2026-11-01T10:00:00Z", dto.getTimestamp());
        assertInstanceOf(Double.class, ReadingDTO.from(reading(volume, null)).getValue());
    }

    @Test
    void orderVolumeNumbersAreSortedAndLocalToTheirOrder() {
        var order = volume().getOrder(); order.addPackage(new ShippingPackage(1, 1, PackagingType.ISOTHERMAL_BOX));
        assertEquals(List.of(1L, 2L), OrderDTO.from(order).getPackageNumbers());
    }
}
