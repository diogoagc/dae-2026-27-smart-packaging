package pt.ulo.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@NamedQueries({
        @NamedQuery(name = "getAllOrders",
                query = "SELECT o FROM CustomerOrder o JOIN FETCH o.customer WHERE o.status = :status ORDER BY o.id"),
        @NamedQuery(name = "getCustomerOrders",
                query = "SELECT o FROM CustomerOrder o JOIN FETCH o.customer WHERE o.status = :status "
                        + "AND o.customer.id = :customerId ORDER BY o.id")
})
public class CustomerOrder {
    @Id
    @Positive
    private long id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;
    @NotNull
    @Enumerated(EnumType.STRING)
    private DeliveryStatus status = DeliveryStatus.IN_TRANSIT;
    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    @OrderBy("number ASC")
    private List<ShippingPackage> packages = new ArrayList<>();
    @Version
    private long version;

    public CustomerOrder() {
    }

    public CustomerOrder(long id, Customer customer) {
        this.id = id;
        this.customer = customer;
    }

    public void addPackage(ShippingPackage shippingPackage) {
        packages.add(shippingPackage);
        shippingPackage.setOrder(this);
    }

    public void deliver() {
        status = DeliveryStatus.DELIVERED;
        for (var shippingPackage : packages) {
            shippingPackage.deliver();
        }
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public List<ShippingPackage> getPackages() {
        return packages;
    }

    public void setPackages(List<ShippingPackage> packages) {
        this.packages = packages;
    }
}
