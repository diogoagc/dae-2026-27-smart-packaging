package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.*;
import pt.ulo.estg.dei.ei.dae.academics.dtos.OrderCreateDTO;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.*;
import java.util.HashSet;
import java.util.List;

@Stateless
public class OrderBean {
    @PersistenceContext
    private EntityManager entityManager;
    @EJB
    private PackageBean packageBean;
    @EJB
    private AccessBean accessBean;

    public CustomerOrder create(OrderCreateDTO dto)
            throws MyEntityExistsException, MyBusinessRuleViolationException {
        if (dto == null || dto.getId() < 1 || dto.getCustomer() == null || dto.getCustomer().getId() < 1
                || dto.getCustomer().getName() == null || dto.getCustomer().getName().isBlank()
                || dto.getPackages() == null || dto.getPackages().isEmpty()) {
            throw new IllegalArgumentException("An order needs an ID, customer and at least one monitored volume");
        }
        if (entityManager.find(CustomerOrder.class, dto.getId()) != null) {
            throw new MyEntityExistsException("Order " + dto.getId() + " already exists");
        }
        var numbers = new HashSet<Long>();
        var sensorIds = new HashSet<String>();
        for (var input : dto.getPackages()) {
            packageBean.checkAvailableSensors(input);
            if (!numbers.add(input.getNumber())) {
                throw new IllegalArgumentException("Volume numbers must be unique within an order");
            }
            for (var sensor : input.getSensors()) {
                if (!sensorIds.add(sensor.getId())) {
                    throw new IllegalArgumentException("The same sensor cannot appear in multiple volumes");
                }
            }
        }
        var customer = entityManager.find(Customer.class, dto.getCustomer().getId());
        if (customer != null && !customer.getName().equals(dto.getCustomer().getName())) {
            throw new MyBusinessRuleViolationException("This customer ID is already associated with another name");
        }
        try {
            if (customer == null) {
                customer = new Customer(dto.getCustomer().getId(), dto.getCustomer().getName());
                entityManager.persist(customer);
            }
            var order = new CustomerOrder(dto.getId(), customer);
            entityManager.persist(order);
            for (var input : dto.getPackages()) {
                packageBean.createInOrder(order, input);
            }
            entityManager.flush();
            return order;
        } catch (PersistenceException e) {
            if (PackageBean.isUniqueViolation(e)) {
                throw new MyEntityExistsException("An order, customer or sensor in this request was registered concurrently");
            }
            throw e;
        }
    }

    public List<CustomerOrder> findAll(String username, DeliveryStatus status) {
        Long customerId = accessBean.customerIdFor(username);
        var query = entityManager.createNamedQuery(customerId == null ? "getAllOrders" : "getCustomerOrders",
                CustomerOrder.class).setParameter("status", status);
        if (customerId != null) {
            query.setParameter("customerId", customerId);
        }
        var orders = query.getResultList();
        for (var order : orders) {
            order.getPackages().size();
        }
        return orders;
    }

    public CustomerOrder find(long id, String username) throws MyEntityNotFoundException {
        var order = entityManager.find(CustomerOrder.class, id);
        accessBean.checkOrder(order, username);
        order.getCustomer().getName();
        order.getPackages().size();
        return order;
    }

    public boolean exists(long id) {
        return entityManager.find(CustomerOrder.class, id) != null;
    }

    public CustomerOrder deliver(long id) throws MyEntityNotFoundException {
        var order = packageBean.lockOrder(id);
        order.deliver();
        entityManager.flush();
        order.getCustomer().getName();
        return order;
    }
}
