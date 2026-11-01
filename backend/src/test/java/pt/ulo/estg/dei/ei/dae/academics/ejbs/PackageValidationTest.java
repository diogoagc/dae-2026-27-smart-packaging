package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import org.junit.jupiter.api.Test;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PackageValidationTest {
    private PackageCreateDTO valid() {
        return new PackageCreateDTO(1, 2, PackagingType.STANDARD_BOX,
                new ArrayList<>(List.of(new ProductDTO("TV", "Television", ProductType.ELECTRONICS, 1))),
                new ArrayList<>(List.of(new SensorRegistrationDTO("GPS-1", SensorType.GPS, "TV"))));
    }

    @Test
    void validProductMountedSensor() { assertDoesNotThrow(() -> PackageBean.validate(valid())); }

    @Test
    void volumeMountedSensorsCanCoverMultipleProducts() {
        var input = valid(); input.getSensors().getFirst().setProductCode(null);
        input.getProducts().add(new ProductDTO("CABLE", "Cable", ProductType.ELECTRONICS, 2));
        assertDoesNotThrow(() -> PackageBean.validate(input));
    }

    @Test
    void attachedProductMustExist() {
        var input = valid(); input.getSensors().getFirst().setProductCode("OTHER");
        assertThrows(IllegalArgumentException.class, () -> PackageBean.validate(input));
    }

    @Test
    void duplicateProductCodesAreRejected() {
        var input = valid(); input.getProducts().add(input.getProducts().getFirst());
        assertThrows(IllegalArgumentException.class, () -> PackageBean.validate(input));
    }

    @Test
    void duplicateSensorsAreRejected() {
        var input = valid(); input.getSensors().add(input.getSensors().getFirst());
        assertThrows(IllegalArgumentException.class, () -> PackageBean.validate(input));
    }

    @Test
    void aMonitoredVolumeNeedsProductsAndSensors() {
        var input = valid(); input.getSensors().clear();
        assertThrows(IllegalArgumentException.class, () -> PackageBean.validate(input));
        var other = valid(); other.getProducts().clear();
        assertThrows(IllegalArgumentException.class, () -> PackageBean.validate(other));
    }
}
