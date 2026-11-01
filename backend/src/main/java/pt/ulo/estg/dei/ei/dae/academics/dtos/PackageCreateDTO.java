package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class PackageCreateDTO implements Serializable {
    private long number;
    private long warehouseId;
    private PackagingType packagingType;
    private List<ProductDTO> products;
    private List<SensorRegistrationDTO> sensors;

    public PackageCreateDTO() {
    }

    public PackageCreateDTO(long number, long warehouseId, PackagingType packagingType, List<ProductDTO> products, List<SensorRegistrationDTO> sensors) {
        this.number = number;
        this.warehouseId = warehouseId;
        this.packagingType = packagingType;
        this.products = products;
        this.sensors = sensors;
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

    public List<ProductDTO> getProducts() {
        return products;
    }

    public void setProducts(List<ProductDTO> products) {
        this.products = products;
    }

    public List<SensorRegistrationDTO> getSensors() {
        return sensors;
    }

    public void setSensors(List<SensorRegistrationDTO> sensors) {
        this.sensors = sensors;
    }


}
