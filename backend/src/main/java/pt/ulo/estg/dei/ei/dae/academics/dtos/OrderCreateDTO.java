package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class OrderCreateDTO implements Serializable {
    private long id;
    private CustomerDTO customer;
    private List<PackageCreateDTO> packages;

    public OrderCreateDTO() {
    }

    public OrderCreateDTO(long id, CustomerDTO customer, List<PackageCreateDTO> packages) {
        this.id = id;
        this.customer = customer;
        this.packages = packages;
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

    public List<PackageCreateDTO> getPackages() {
        return packages;
    }

    public void setPackages(List<PackageCreateDTO> packages) {
        this.packages = packages;
    }


}
