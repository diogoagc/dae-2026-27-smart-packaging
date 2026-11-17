package pt.ulo.estg.dei.ei.dae.academics.entities;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeliveryTest {
    private ShippingPackage volume(long number, String sensorId) {
        var volume = new ShippingPackage(number, 1, PackagingType.STANDARD_BOX);
        volume.addSensor(new Sensor(sensorId, SensorType.TEMPERATURE, null));
        return volume;
    }

    @Test
    void newVolumesAndSensorsAreActive() {
        var volume = volume(1, "TEMP-1");
        assertEquals(DeliveryStatus.READY_FOR_SHIPMENT, volume.getStatus());
        assertTrue(volume.getSensors().getFirst().isActive());
    }

    @Test
    void individualDeliveryDoesNotCloseOrderOrOtherVolumes() {
        var order = new CustomerOrder(1, new Customer(10001, "Maria Silva"));
        var first = volume(1, "TEMP-1");
        var second = volume(2, "TEMP-2");
        order.addPackage(first); order.addPackage(second);
        var dispatched = java.time.LocalDateTime.now();
        order.dispatch(dispatched); first.dispatch(dispatched); second.dispatch(dispatched);
        first.deliver();
        assertEquals(DeliveryStatus.DELIVERED, first.getStatus());
        assertFalse(first.getSensors().getFirst().isActive());
        assertEquals(DeliveryStatus.IN_TRANSIT, second.getStatus());
        assertTrue(second.getSensors().getFirst().isActive());
        assertEquals(DeliveryStatus.IN_TRANSIT, order.getStatus());
    }


    @Test
    void onlyTheLastPackageDeliveryClosesTheOrderAndOnlyOnce() {
        var order = new CustomerOrder(1, new Customer(1, "Maria Silva"));
        var first = volume(1, "TEMP-A");
        var second = volume(2, "TEMP-B");
        order.addPackage(first);
        order.addPackage(second);
        order.dispatch(java.time.LocalDateTime.of(2026, 11, 4, 10, 30));
        first.deliver();
        assertFalse(order.completeIfAllPackagesDelivered());
        assertEquals(DeliveryStatus.IN_TRANSIT, order.getStatus());
        second.deliver();
        assertTrue(order.completeIfAllPackagesDelivered());
        assertEquals(DeliveryStatus.DELIVERED, order.getStatus());
        assertFalse(order.completeIfAllPackagesDelivered());
    }

    @Test
    void wholeOrderDeliveryDeactivatesEverySensorAndIsIdempotent() {
        var order = new CustomerOrder(1, new Customer(10001, "Maria Silva"));
        order.addPackage(volume(1, "TEMP-1")); order.addPackage(volume(2, "TEMP-2"));
        order.deliver(); order.deliver();
        assertEquals(DeliveryStatus.DELIVERED, order.getStatus());
        for (var volume : order.getPackages()) {
            assertEquals(DeliveryStatus.DELIVERED, volume.getStatus());
            assertFalse(volume.getSensors().getFirst().isActive());
        }
    }
}
