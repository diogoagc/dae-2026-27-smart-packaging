package pt.ulo.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "package_products", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"package_id", "code"})
})
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank
    @Size(max = 64)
    @Column(nullable = false, length = 64)
    private String code;
    @NotBlank
    @Size(max = 160)
    @Column(nullable = false, length = 160)
    private String name;
    @NotNull
    @Enumerated(EnumType.STRING)
    private ProductType type;
    @Positive
    private int quantity;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "package_id")
    private ShippingPackage shippingPackage;

    public Product() {
    }

    public Product(String code, String name, ProductType type, int quantity) {
        this.code = code;
        this.name = name;
        this.type = type;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ProductType getType() {
        return type;
    }

    public void setType(ProductType type) {
        this.type = type;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public ShippingPackage getShippingPackage() {
        return shippingPackage;
    }

    public void setShippingPackage(ShippingPackage shippingPackage) {
        this.shippingPackage = shippingPackage;
    }
}
