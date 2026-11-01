package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class SensorDTO implements Serializable {
    private String id;
    private SensorType type;
    private boolean active;
    private long orderId;
    private long packageNumber;
    private String productCode;

    public SensorDTO() {
    }

    public SensorDTO(String id, SensorType type, boolean active, long orderId, long packageNumber, String productCode) {
        this.id = id;
        this.type = type;
        this.active = active;
        this.orderId = orderId;
        this.packageNumber = packageNumber;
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

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public long getPackageNumber() {
        return packageNumber;
    }

    public void setPackageNumber(long packageNumber) {
        this.packageNumber = packageNumber;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public static SensorDTO from(Sensor entity) {

        return new SensorDTO(entity.getId(), entity.getType(), entity.isActive(),
                entity.getShippingPackage().getOrder().getId(), entity.getShippingPackage().getNumber(),
                entity.getProduct() == null ? null : entity.getProduct().getCode());
    }

    public static List<SensorDTO> from(List<Sensor> entities) {
        return entities.stream().map(SensorDTO::from).collect(Collectors.toList());
    }
}
