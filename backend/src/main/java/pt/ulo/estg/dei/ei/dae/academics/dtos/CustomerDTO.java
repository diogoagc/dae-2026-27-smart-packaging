package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class CustomerDTO implements Serializable {
    private long id;
    private String name;

    public CustomerDTO() {
    }

    public CustomerDTO(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static CustomerDTO from(Customer entity) {

        return new CustomerDTO(entity.getId(), entity.getName());
    }

    public static List<CustomerDTO> from(List<Customer> entities) {
        return entities.stream().map(CustomerDTO::from).collect(Collectors.toList());
    }
}
