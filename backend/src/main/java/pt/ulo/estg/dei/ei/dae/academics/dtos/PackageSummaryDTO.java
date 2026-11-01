package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class PackageSummaryDTO implements Serializable {
    private long orderId;
    private long number;
    private PackagingType packagingType;
    private DeliveryStatus status;
    private List<String> sensorIds;

    public PackageSummaryDTO() {
    }

    public PackageSummaryDTO(long orderId, long number, PackagingType packagingType, DeliveryStatus status, List<String> sensorIds) {
        this.orderId = orderId;
        this.number = number;
        this.packagingType = packagingType;
        this.status = status;
        this.sensorIds = sensorIds;
    }

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public long getNumber() {
        return number;
    }

    public void setNumber(long number) {
        this.number = number;
    }

    public PackagingType getPackagingType() {
        return packagingType;
    }

    public void setPackagingType(PackagingType packagingType) {
        this.packagingType = packagingType;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public List<String> getSensorIds() {
        return sensorIds;
    }

    public void setSensorIds(List<String> sensorIds) {
        this.sensorIds = sensorIds;
    }

    public static PackageSummaryDTO from(ShippingPackage entity) {

        return new PackageSummaryDTO(entity.getOrder().getId(), entity.getNumber(), entity.getPackagingType(), entity.getStatus(),
                entity.getSensors().stream().map(Sensor::getId).sorted().collect(Collectors.toList()));
    }

    public static List<PackageSummaryDTO> from(List<ShippingPackage> entities) {
        return entities.stream().map(PackageSummaryDTO::from).collect(Collectors.toList());
    }
}
