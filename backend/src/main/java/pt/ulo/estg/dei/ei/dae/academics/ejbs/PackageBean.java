package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.*;
import pt.ulo.estg.dei.ei.dae.academics.dtos.PackageCreateDTO;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

@Stateless
public class PackageBean {
    @PersistenceContext
    private EntityManager entityManager;
    @EJB
    private AccessBean accessBean;

    public static void validate(PackageCreateDTO dto) {
        if (dto == null || dto.getNumber() < 1 || dto.getWarehouseId() < 1 || dto.getPackagingType() == null
                || dto.getProducts() == null || dto.getProducts().isEmpty()
                || dto.getSensors() == null || dto.getSensors().isEmpty()) {
            throw new IllegalArgumentException("A volume needs a number, warehouse, packaging, products and sensors");
        }
        var codes = new HashSet<String>();
        for (var product : dto.getProducts()) {
            if (product == null || product.getCode() == null || product.getCode().isBlank()
                    || product.getName() == null || product.getName().isBlank()
                    || product.getType() == null || product.getQuantity() < 1) {
                throw new IllegalArgumentException("Invalid product line");
            }
            if (!codes.add(product.getCode())) {
                throw new IllegalArgumentException("Product codes must be unique within a volume");
            }
        }
        var ids = new HashSet<String>();
        for (var sensor : dto.getSensors()) {
            if (sensor == null || sensor.getId() == null || sensor.getId().isBlank() || sensor.getType() == null) {
                throw new IllegalArgumentException("Invalid sensor registration");
            }
            if (!ids.add(sensor.getId())) {
                throw new IllegalArgumentException("Sensor IDs must not be repeated in a volume");
            }
            if (sensor.getProductCode() != null && !codes.contains(sensor.getProductCode())) {
                throw new IllegalArgumentException("A sensor's productCode must identify a product in this volume");
            }
        }
    }

    public void checkAvailableSensors(PackageCreateDTO dto) throws MyEntityExistsException {
        validate(dto);
        for (var sensor : dto.getSensors()) {
            if (entityManager.createQuery("select count(s) from Sensor s where s.identifier = :id", Long.class)
                    .setParameter("id", sensor.getId()).getSingleResult() > 0) {
                throw new MyEntityExistsException("Sensor " + sensor.getId() + " is already registered");
            }
        }
    }

    public ShippingPackage createInOrder(CustomerOrder order, PackageCreateDTO dto) {
        var shippingPackage = new ShippingPackage(dto.getNumber(), dto.getWarehouseId(), dto.getPackagingType());
        order.addPackage(shippingPackage);
        var products = new HashMap<String, Product>();
        for (var input : dto.getProducts()) {
            var product = new Product(input.getCode(), input.getName(), input.getType(), input.getQuantity());
            product.setId(input.getId());
            shippingPackage.addProduct(product);
            products.put(product.getCode(), product);
        }
        for (var input : dto.getSensors()) {
            shippingPackage.addSensor(new Sensor(input.getId(), input.getType(), products.get(input.getProductCode())));
        }
        entityManager.persist(shippingPackage);
        return shippingPackage;
    }

    public ShippingPackage create(long orderId, PackageCreateDTO dto)
            throws MyEntityNotFoundException, MyEntityExistsException, MyBusinessRuleViolationException {
        validate(dto);
        var order = lockOrder(orderId);
        if (order.getStatus() == DeliveryStatus.DELIVERED) {
            throw new MyBusinessRuleViolationException("A delivered order cannot receive additional volumes");
        }
        if (!entityManager.createQuery("SELECT p.id FROM ShippingPackage p WHERE p.order.id = :orderId "
                + "AND p.number = :number", Long.class)
                .setParameter("orderId", orderId).setParameter("number", dto.getNumber()).getResultList().isEmpty()) {
            throw new MyEntityExistsException("Volume " + dto.getNumber() + " is already registered in this order");
        }
        checkAvailableSensors(dto);
        try {
            var shippingPackage = createInOrder(order, dto);
            entityManager.flush();
            return shippingPackage;
        } catch (PersistenceException e) {
            if (isUniqueViolation(e)) {
                throw new MyEntityExistsException("A volume or sensor in this request was registered concurrently");
            }
            throw e;
        }
    }

    public CustomerOrder lockOrder(long orderId) throws MyEntityNotFoundException {
        var order = entityManager.find(CustomerOrder.class, orderId, LockModeType.PESSIMISTIC_WRITE);
        if (order == null) {
            throw new MyEntityNotFoundException("Order " + orderId + " not found");
        }
        // The same root lock is taken by delivery, adding volumes and accepting messages.
        // Refresh after acquiring it: a concurrent transaction may have just delivered the order.
        entityManager.refresh(order, LockModeType.PESSIMISTIC_WRITE);
        return order;
    }

    public ShippingPackage find(long orderId, long number) throws MyEntityNotFoundException {
        var result = entityManager.createQuery("SELECT p FROM ShippingPackage p "
                        + "WHERE p.order.id = :orderId AND p.number = :number", ShippingPackage.class)
                .setParameter("orderId", orderId).setParameter("number", number).getResultList();
        if (result.isEmpty()) {
            throw new MyEntityNotFoundException("Volume not found in this order");
        }
        return result.getFirst();
    }

    public ShippingPackage findWithDetails(long orderId, long number, String username)
            throws MyEntityNotFoundException {
        checkFilter(username, orderId, number);
        var shippingPackage = find(orderId, number);
        initialize(shippingPackage);
        return shippingPackage;
    }

    public List<ShippingPackage> findAll(long orderId, String username) throws MyEntityNotFoundException {
        checkFilter(username, orderId, null);
        var result = entityManager.createQuery("SELECT p FROM ShippingPackage p WHERE p.order.id = :orderId "
                + "ORDER BY p.number", ShippingPackage.class).setParameter("orderId", orderId).getResultList();
        result.forEach(this::initialize);
        return result;
    }

    public void checkFilter(String username, Long orderId, Long number) throws MyEntityNotFoundException {
        if (number != null && orderId == null) {
            throw new IllegalArgumentException("packageNumber requires orderId");
        }
        if (orderId != null) {
            accessBean.checkOrder(entityManager.find(CustomerOrder.class, orderId), username);
            if (number != null) {
                find(orderId, number);
            }
        }
    }

    public ShippingPackage deliver(long orderId, long number) throws MyEntityNotFoundException {
        var order = lockOrder(orderId);
        var shippingPackage = find(orderId, number);
        shippingPackage.deliver();
        order.completeIfAllPackagesDelivered();
        entityManager.flush();
        initialize(shippingPackage);
        return shippingPackage;
    }

    public void initialize(ShippingPackage shippingPackage) {
        shippingPackage.getOrder().getCustomer().getName();
        shippingPackage.getProducts().size();
        shippingPackage.getSensors().size();
        for (var sensor : shippingPackage.getSensors()) {
            if (sensor.getProduct() != null) {
                sensor.getProduct().getCode();
            }
        }
    }

    public static boolean isUniqueViolation(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
