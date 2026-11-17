package pt.ulo.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shipping_packages", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"order_id", "package_number"})
})
public class ShippingPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private CustomerOrder order;
    @Positive
    @Column(name = "package_number", nullable = false)
    private long number;
    @Positive
    private long warehouseId;
    @NotNull
    @Enumerated(EnumType.STRING)
    private PackagingType packagingType;
    @NotNull
    @Enumerated(EnumType.STRING)
    private DeliveryStatus status = DeliveryStatus.READY_FOR_SHIPMENT;
    private java.time.LocalDateTime shipmentDate;
    public java.time.LocalDateTime getShipmentDate() { return shipmentDate; }
    public void dispatch(java.time.LocalDateTime date) {
        status = DeliveryStatus.IN_TRANSIT;
        shipmentDate = date;
    }
    @OneToMany(mappedBy = "shippingPackage", cascade = CascadeType.PERSIST)
    @OrderBy("code ASC")
    private List<Product> products = new ArrayList<>();
    @OneToMany(mappedBy = "shippingPackage", cascade = CascadeType.PERSIST)
    @OrderBy("identifier ASC")
    private List<Sensor> sensors = new ArrayList<>();
    @Version
    private long version;

    public ShippingPackage() {
    }

    public ShippingPackage(long number, long warehouseId, PackagingType packagingType) {
        this.number = number;
        this.warehouseId = warehouseId;
        this.packagingType = packagingType;
    }

    public void addProduct(Product product) {
        products.add(product);
        product.setShippingPackage(this);
    }

    public void addSensor(Sensor sensor) {
        sensors.add(sensor);
        sensor.setShippingPackage(this);
    }

    public void deliver() {
        status = DeliveryStatus.DELIVERED;
        for (var sensor : sensors) {
            sensor.setActive(false);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CustomerOrder getOrder() {
        return order;
    }

    public void setOrder(CustomerOrder order) {
        this.order = order;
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

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public List<Sensor> getSensors() {
        return sensors;
    }

    public void setSensors(List<Sensor> sensors) {
        this.sensors = sensors;
    }

    private java.time.LocalDateTime deliveryDate;
    public java.time.LocalDateTime getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(java.time.LocalDateTime date) { deliveryDate = date; }
}
