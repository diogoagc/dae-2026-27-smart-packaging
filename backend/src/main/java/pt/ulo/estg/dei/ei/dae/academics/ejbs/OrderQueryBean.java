package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.*;
import jakarta.persistence.*;
import jakarta.ws.rs.*;
import jakarta.json.*;
import java.time.*;
import java.util.*;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import static pt.ulo.estg.dei.ei.dae.academics.ejbs.HistoryBean.*;

@Stateless
public class OrderQueryBean extends MonitorSupport {
    @EJB private HistoryBean history;
    @EJB private UserBean users;
    @EJB private AlertBean alerts;

    public List<OrderViews.Summary> orders() {
        return em.createQuery("select o from CustomerOrder o join fetch o.customer order by o.id", CustomerOrder.class)
                .getResultList().stream().map(o -> new OrderViews.Summary(o.getId(), customer(o), o.getStatus().name(),
                        date(o.getShipmentDate()), o.getPackages().size(),
                        o.getPackages().stream().flatMap(p -> p.getSensors().stream()).filter(Sensor::isActive).count())).toList();
    }
    public List<OrderViews.Mine> mine(String user) {
        return em.createQuery("select o from CustomerOrder o where o.customer.id=:customer order by o.id", CustomerOrder.class)
                .setParameter("customer", access.customerIdFor(user)).getResultList().stream().map(o ->
                        new OrderViews.Mine(o.getId(), o.getStatus().name(), date(o.getShipmentDate()), o.getPackages().size(),
                                em.createQuery("select count(r) from Reading r where r.sensor.type=:type and r.sensor.shippingPackage.order=:order", Long.class)
                                        .setParameter("type", SensorType.ACCELERATION).setParameter("order", o).getSingleResult())).toList();
    }
    public OrderViews.Detail detail(long id, String user) throws Exception {
        var o = order(id, user);
        history.record("USER", users.find(user).getId(), "ORDER_VIEWED", now(), "Viewed order ID " + id);
        return new OrderViews.Detail(id, customer(o), o.getStatus().name(), date(o.getShipmentDate()), o.getPackages().size(),
                o.getPackages().stream().map(MonitorSupport::brief).toList());
    }
    public OrderViews.Status status(long id, String user) throws Exception {
        var o = order(id, user);
        return new OrderViews.Status(id, o.getStatus().name(), date(o.getShipmentDate()), o.getPackages().size());
    }
    public List<OrderViews.History> orderHistory(long id, String user) throws Exception {
        order(id, user);
        return history.list("ORDER", id);
    }
    public List<PackageViews.Summary> packages(long id, String user) throws Exception {
        return order(id, user).getPackages().stream().map(p -> new PackageViews.Summary(p.getId(), p.getNumber(),
                p.getStatus().name(), packaging(p), p.getSensors().size(), p.getProducts().size())).toList();
    }
    public List<PackageViews.OrderProduct> products(long id, String user) throws Exception {
        return order(id, user).getPackages().stream().flatMap(p -> p.getProducts().stream()
                .map(v -> new PackageViews.OrderProduct(v.getId(), v.getName(), v.getQuantity(), p.getId()))).toList();
    }
    public List<AlertViews.OrderAlert> orderAlerts(long id, String user) throws Exception {
        return alerts.impacts(user, id, null).stream().map(r -> new AlertViews.OrderAlert(r.getId(), "IMPACT", AlertBean.IMPACT,
                r.getSensor().getShippingPackage().getId(), stamp(r), r.getNumericValue(), "G")).toList();
    }
}
