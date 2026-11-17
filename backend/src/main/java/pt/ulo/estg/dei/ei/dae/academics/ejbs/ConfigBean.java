package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.*;
import jakarta.persistence.*;
import java.util.List;
import java.util.Map;
import pt.ulo.estg.dei.ei.dae.academics.dtos.Requests;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import static pt.ulo.estg.dei.ei.dae.academics.ejbs.HistoryBean.now;

@Singleton
@Startup
public class ConfigBean {
    @EJB private AccountBean accounts;
    @EJB private LogisticsBean logistics;
    @EJB private ReadingBean readings;
    @PersistenceContext private EntityManager em;

    private long user(String username, String name, String role) {
        var u = new Requests.User();
        u.username = username;
        u.password = "demo123";
        u.name = name;
        u.email = username + "@example.com";
        u.role = role;
        return accounts.create(u).id;
    }
    private Requests.Sensor sensor(String identifier, String type) {
        var s = new Requests.Sensor();
        s.identifier = identifier;
        s.type = type;
        return s;
    }
    private Requests.Parcel parcel(long number, String packaging, long id, String name, int quantity, Requests.Sensor... sensors) {
        var product = new Requests.Product();
        product.id = id;
        product.name = name;
        product.quantity = quantity;
        var p = new Requests.Parcel();
        p.number = number;
        p.packagingType = packaging;
        p.products = List.of(product);
        p.sensors = List.of(sensors);
        return p;
    }
    private void order(long id, long customerId, String name, Requests.Parcel... packages) throws Exception {
        var input = new Requests.Order();
        input.id = id;
        input.customer = new Requests.Customer();
        input.customer.id = customerId;
        input.customer.name = name;
        input.packages = List.of(packages);
        logistics.register(input);
        var dispatch = new Requests.Status();
        dispatch.status = "IN_TRANSIT";
        logistics.dispatch(id, dispatch);
    }
    @PostConstruct
    public void populateDB() {
        if (em.createQuery("select count(u) from User u", Long.class).getSingleResult() > 0) return;
        try {
            long maria = user("maria", "Maria Silva", "CUSTOMER");
            long joao = user("joao", "Joao Santos", "CUSTOMER");
            user("manager", "Operations manager", "MANAGER");
            user("admin", "Administrator", "ADMIN");
            var accessories = parcel(4, "ORIGINAL", 13, "HDMI cable", 2,
                    sensor("TEMP-NEW", "TEMPERATURE"), sensor("ACC-VOLUME", "ACCELERATION"));
            var guide = new Requests.Product();
            guide.id = 16;
            guide.name = "Printed setup guide";
            guide.quantity = 1;
            accessories.products = List.of(accessories.products.getFirst(), guide);
            order(23456, maria, "Maria Silva",
                    parcel(1, "ISOTHERMAL", 10, "Strawberry ice cream", 24, sensor("TEMP-001", "TEMPERATURE")),
                    parcel(2, "ORIGINAL", 11, "Television ABC", 1, sensor("GPS-001", "GPS"), sensor("ACC-001", "ACCELERATION")),
                    parcel(3, "ORIGINAL", 12, "Television BCE", 1, sensor("GPS-002", "GPS"), sensor("ACC-002", "ACCELERATION"), sensor("PRES-001", "PRESSURE")),
                    accessories);
            order(23457, joao, "Joao Santos",
                    parcel(1, "ORIGINAL", 14, "Wireless router", 1, sensor("TEMP-002", "TEMPERATURE"), sensor("GPS-003", "GPS"),
                            sensor("PRES-002", "PRESSURE"), sensor("ACC-003", "ACCELERATION")));
            order(23458, maria, "Maria Silva",
                    parcel(1, "ISOTHERMAL", 15, "Natural yogurt", 6, sensor("TEMP-OLD", "TEMPERATURE"), sensor("ACC-OLD", "ACCELERATION")));
            readings.receive("TEMP-001", -18.5);
            readings.receive("TEMP-001", -17.8);
            readings.receive("GPS-001", Map.of("latitude", 39.744, "longitude", -8.807));
            readings.receive("ACC-001", 5.0);
            readings.receive("PRES-001", 1013.2);
            readings.receive("ACC-002", 3.2);
            readings.receive("GPS-002", Map.of("latitude", 39.743, "longitude", -8.806));
            readings.receive("ACC-VOLUME", 3.7);
            readings.receive("GPS-003", Map.of("latitude", 38.722, "longitude", -9.139));
            readings.receive("PRES-002", 1012.8);
            readings.receive("ACC-003", 2.8);
            readings.receive("ACC-OLD", 3.4);
            readings.receive("TEMP-002", 21.4);
            readings.receive("TEMP-OLD", 4.2);
            var delivered = new Requests.Delivery();
            delivered.deliveryDate = now();
            var id = em.createQuery("select p.id from ShippingPackage p where p.order.id=23456 and p.number=3", Long.class).getSingleResult();
            logistics.deliverPackage(id, delivered);
            logistics.deliverOrder(23458);
        } catch (Exception e) {
            throw new IllegalStateException("Could not initialize the monitoring scenario", e);
        }
    }
}
