package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class OrderDTO implements Serializable {
    private long id;
    private CustomerDTO customer;
    private DeliveryStatus status;
    private List<Long> packageNumbers;

    public OrderDTO() {
    }

    public OrderDTO(long id, CustomerDTO customer, DeliveryStatus status, List<Long> packageNumbers) {
        this.id = id;
        this.customer = customer;
        this.status = status;
        this.packageNumbers = packageNumbers;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public CustomerDTO getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerDTO customer) {
        this.customer = customer;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public List<Long> getPackageNumbers() {
        return packageNumbers;
    }

    public void setPackageNumbers(List<Long> packageNumbers) {
        this.packageNumbers = packageNumbers;
    }

    public static OrderDTO from(CustomerOrder entity) {

        return new OrderDTO(entity.getId(), CustomerDTO.from(entity.getCustomer()), entity.getStatus(),
                entity.getPackages().stream().map(ShippingPackage::getNumber).sorted().collect(Collectors.toList()));
    }

    public static List<OrderDTO> from(List<CustomerOrder> entities) {
        return entities.stream().map(OrderDTO::from).collect(Collectors.toList());
    }
}
