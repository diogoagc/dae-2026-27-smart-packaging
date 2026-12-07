package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.*;
import jakarta.persistence.*;
import jakarta.ws.rs.*;
import java.time.LocalDateTime;
import java.util.List;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import static pt.ulo.estg.dei.ei.dae.academics.ejbs.HistoryBean.*;

@Stateless
public class LogisticsBean {
    @PersistenceContext private EntityManager em;
    @EJB private OrderBean orders;
    @EJB private PackageBean parcels;
    @EJB private HistoryBean history;
    @EJB private AccessBean accessBean;
    @EJB private UserBean userBean;

    private PackageCreateDTO convert(Requests.Parcel input) {
        var products = input.products.stream().map(p -> {
            if (em.find(Product.class, p.id) != null) throw new WebApplicationException("Product ID already exists", 409);
            var dto = new ProductDTO(Long.toString(p.id), p.name, ProductType.OTHER, p.quantity);
            dto.setId(p.id);
            return dto;
        }).toList();
        var sensors = input.sensors.stream().map(s -> new SensorRegistrationDTO(s.identifier,
                "PRESSURE".equals(s.type) ? SensorType.ATMOSPHERIC_PRESSURE : SensorType.valueOf(s.type),
                products.size() == 1 ? products.getFirst().getCode() : null)).toList();
        return new PackageCreateDTO(input.number, 1, PackagingType.valueOf(input.packagingType), products, sensors);
    }
    public LogisticsViews.Registered register(Requests.Order input) throws Exception {
        checkProductIds(input.packages);
        var dto = new OrderCreateDTO(input.id, new CustomerDTO(input.customer.id, input.customer.name),
                input.packages.stream().map(this::convert).toList());
        var order = orders.create(dto);
        var at = now();
        history.record("ORDER", order.getId(), "READY_FOR_SHIPMENT", at, "Order ready for shipment");
        for (var p : order.getPackages()) created(p, at);
        return new LogisticsViews.Registered(order.getId(), order.getStatus().name(), order.getPackages().size(), "Order registered successfully");
    }
    private void created(ShippingPackage p, LocalDateTime at) {
        history.record("PACKAGE", p.getId(), "CREATED", at, "Package associated with the order");
    }
    public LogisticsViews.Added add(long id, Requests.Packages input) throws Exception {
        checkProductIds(input.packages);
        parcels.lockOrder(id);
        var added = new java.util.ArrayList<LogisticsViews.AddedPackage>();
        for (var parcel : input.packages) {
            var p = parcels.create(id, convert(parcel));
            created(p, now());
            added.add(new LogisticsViews.AddedPackage(p.getId(), p.getNumber(), p.getStatus().name(), p.getSensors().size()));
        }
        return new LogisticsViews.Added(id, added, "Packages added successfully");
    }
    public LogisticsViews.Status dispatch(long id, Requests.Status input) throws Exception {
        var order = parcels.lockOrder(id);
        if (!"IN_TRANSIT".equals(input.status)) throw new BadRequestException("Expected IN_TRANSIT");
        if (order.getStatus() == DeliveryStatus.DELIVERED) throw new WebApplicationException("Order already delivered", 409);
        var at = now();
        if (order.getStatus() == DeliveryStatus.READY_FOR_SHIPMENT) {
            order.dispatch(at);
            history.record("ORDER", id, "IN_TRANSIT", at, "Order dispatched");
        }
        for (var p : order.getPackages()) {
            if (p.getStatus() == DeliveryStatus.READY_FOR_SHIPMENT) {
                p.dispatch(at);
                history.record("PACKAGE", p.getId(), "DISPATCHED", at, "Package dispatched for transport");
            }
        }
        return new LogisticsViews.Status(id, order.getStatus().name(), "Order status updated");
    }
    private void close(ShippingPackage p, LocalDateTime at) {
        if (p.getStatus() == DeliveryStatus.DELIVERED) return;
        p.deliver();
        p.setDeliveryDate(at);
        history.record("PACKAGE", p.getId(), "DELIVERED", at, "Package delivered");
    }
    private void closeOrder(CustomerOrder order, LocalDateTime at) {
        if (order.completeIfAllPackagesDelivered()) {
            history.record("ORDER", order.getId(), "DELIVERED", at, "Order delivered");
        }
    }
    public LogisticsViews.PackageDelivery deliverPackage(long id, Requests.Delivery input) throws Exception {
        var owners = em.createQuery("select p.order.id from ShippingPackage p where p.id=:id", Long.class)
                .setParameter("id", id).getResultList();
        if (owners.isEmpty()) throw new NotFoundException("Package not found");
        var order = parcels.lockOrder(owners.getFirst());
        var p = em.find(ShippingPackage.class, id);
        if (p.getStatus() == DeliveryStatus.READY_FOR_SHIPMENT) throw new WebApplicationException("Dispatch the package first", 409);
        close(p, input.deliveryDate);
        closeOrder(order, input.deliveryDate);
        var sensors = p.getSensors().stream().map(s -> new LogisticsViews.Sensor(s.getSensorNumber(), "INACTIVE")).toList();
        return new LogisticsViews.PackageDelivery(id, p.getStatus().name(), date(p.getDeliveryDate()), sensors, "Package delivered and sensors deactivated");
    }
    public LogisticsViews.Delivery deliverOrder(long id) throws Exception {
        var order = parcels.lockOrder(id);
        if (order.getStatus() == DeliveryStatus.READY_FOR_SHIPMENT) throw new WebApplicationException("Dispatch the order first", 409);
        var at = now();
        long count = order.getPackages().stream().flatMap(p -> p.getSensors().stream()).filter(Sensor::isActive).count();
        for (var p : order.getPackages()) close(p, at);
        closeOrder(order, at);
        return new LogisticsViews.Delivery(id, order.getStatus().name(), count, "Order delivered successfully");
    }

    private void checkProductIds(List<Requests.Parcel> packages) {
        var ids = new java.util.HashSet<Long>();
        for (var p : packages) {
            for (var product : p.products) {
                if (!ids.add(product.id)) throw new BadRequestException("Product ID repeated within the request");
            }
        }
    }
    public LogisticsViews.Registered registerForCustomer(
            Requests.CustomerOrder input, String username) throws Exception {

        Long customerId = accessBean.customerIdFor(username);
        Customer customer = em.find(Customer.class, customerId);

        String customerName = customer == null
                ? userBean.find(username).getName()
                : customer.getName();

        em.createNativeQuery(
                "LOCK TABLE orders IN SHARE ROW EXCLUSIVE MODE"
        ).executeUpdate();

        Number nextId = (Number) em.createNativeQuery(
                "SELECT COALESCE(MAX(id), 0) + 1 FROM orders"
        ).getSingleResult();

        Requests.Order request = new Requests.Order();
        request.id = nextId.longValue();
        request.packages = input.packages;

        request.customer = new Requests.Customer();
        request.customer.id = customerId;
        request.customer.name = customerName;

        return register(request);
    }
}
