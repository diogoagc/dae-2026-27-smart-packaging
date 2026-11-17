package pt.ulo.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "sensors")
public class Sensor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sensorNumber;
    private java.time.LocalDateTime activationDate = java.time.LocalDateTime.now(java.time.ZoneOffset.UTC);
    @NotBlank
    @Size(max = 64)
    @Column(length = 64, unique = true)
    private String identifier;
    @NotNull
    @Enumerated(EnumType.STRING)
    private SensorType type;
    private boolean active = true;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "package_id")
    private ShippingPackage shippingPackage;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;
    @Version
    private long version;

    public Sensor() {
    }

    public Sensor(String id, SensorType type, Product product) {
        this.identifier = id;
        this.type = type;
        this.product = product;
    }

    public String getId() {
        return identifier;
    }

    public void setId(String id) {
        this.identifier = id;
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

    public ShippingPackage getShippingPackage() {
        return shippingPackage;
    }

    public void setShippingPackage(ShippingPackage shippingPackage) {
        this.shippingPackage = shippingPackage;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Long getSensorNumber() { return sensorNumber; }
    public java.time.LocalDateTime getActivationDate() { return activationDate; }
}
