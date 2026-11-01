package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class PackageSensorDTO implements Serializable {
    private String id;
    private SensorType type;
    private boolean active;
    private String productCode;

    public PackageSensorDTO() {
    }

    public PackageSensorDTO(String id, SensorType type, boolean active, String productCode) {
        this.id = id;
        this.type = type;
        this.active = active;
        this.productCode = productCode;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public SensorType getType() {
        return type;
    }

    public void setType(SensorType type) {
        this.type = type;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public static PackageSensorDTO from(Sensor entity) {

        return new PackageSensorDTO(entity.getId(), entity.getType(), entity.isActive(),
                entity.getProduct() == null ? null : entity.getProduct().getCode());
    }

    public static List<PackageSensorDTO> from(List<Sensor> entities) {
        return entities.stream().map(PackageSensorDTO::from).collect(Collectors.toList());
    }
}
