package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class PackageDTO implements Serializable {
    private long orderId;
    private long number;
    private long warehouseId;
    private PackagingType packagingType;
    private DeliveryStatus status;
    private List<ProductDTO> products;
    private List<PackageSensorDTO> sensors;

    public PackageDTO() {
    }

    public PackageDTO(long orderId, long number, long warehouseId, PackagingType packagingType, DeliveryStatus status, List<ProductDTO> products, List<PackageSensorDTO> sensors) {
        this.orderId = orderId;
        this.number = number;
        this.warehouseId = warehouseId;
        this.packagingType = packagingType;
        this.status = status;
        this.products = products;
        this.sensors = sensors;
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

    public long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(long warehouseId) {
        this.warehouseId = warehouseId;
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

    public List<ProductDTO> getProducts() {
        return products;
    }

    public void setProducts(List<ProductDTO> products) {
        this.products = products;
    }

    public List<PackageSensorDTO> getSensors() {
        return sensors;
    }

    public void setSensors(List<PackageSensorDTO> sensors) {
        this.sensors = sensors;
    }

    public static PackageDTO from(ShippingPackage entity) {

        return new PackageDTO(entity.getOrder().getId(), entity.getNumber(), entity.getWarehouseId(),
                entity.getPackagingType(), entity.getStatus(),
                ProductDTO.from(entity.getProducts()), PackageSensorDTO.from(entity.getSensors()));
    }

    public static List<PackageDTO> from(List<ShippingPackage> entities) {
        return entities.stream().map(PackageDTO::from).collect(Collectors.toList());
    }
}
