package pt.ulo.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "sensors")
public class Sensor {
    @Id
    @NotBlank
    @Size(max = 64)
    @Column(length = 64)
    private String id;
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
        this.id = id;
        this.type = type;
        this.product = product;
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
}
