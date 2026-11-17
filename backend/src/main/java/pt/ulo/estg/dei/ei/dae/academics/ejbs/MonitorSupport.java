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

public abstract class MonitorSupport {
    @PersistenceContext protected EntityManager em;
    @EJB protected AccessBean access;
    protected <T> T find(Class<T> type, long id) {
        T entity = em.find(type, id);
        if (entity == null) throw new NotFoundException(type.getSimpleName() + " not found");
        return entity;
    }
    protected CustomerOrder order(long id, String user) throws Exception {
        var o = find(CustomerOrder.class, id);
        access.checkOrder(o, user);
        return o;
    }
    protected ShippingPackage parcel(long id, String user) throws Exception {
        var p = find(ShippingPackage.class, id);
        access.checkOrder(p.getOrder(), user);
        return p;
    }
    protected Sensor sensor(long id, String user) throws Exception {
        var s = find(Sensor.class, id);
        access.checkOrder(s.getShippingPackage().getOrder(), user);
        return s;
    }
    protected static OrderViews.Customer customer(CustomerOrder o) {
        return new OrderViews.Customer(o.getCustomer().getId(), o.getCustomer().getName());
    }
    protected static String packaging(ShippingPackage p) {
        return switch (p.getPackagingType()) {
            case ISOTHERMAL_BOX -> "ISOTHERMAL";
            case PRODUCT_PACKAGING -> "ORIGINAL";
            default -> p.getPackagingType().name();
        };
    }
    protected static PackageViews.Brief brief(ShippingPackage p) {
        return new PackageViews.Brief(p.getId(), p.getNumber(), p.getStatus().name(), packaging(p));
    }
    protected static SensorViews.Brief brief(Sensor s) {
        return new SensorViews.Brief(s.getSensorNumber(), s.getId(), type(s), state(s));
    }
    protected static PackageViews.Ref ref(ShippingPackage p) { return new PackageViews.Ref(p.getId(), p.getNumber()); }
    protected static String type(Sensor s) {
        return s.getType() == SensorType.ATMOSPHERIC_PRESSURE ? "PRESSURE" : s.getType().name();
    }
    protected static String state(Sensor s) { return s.isActive() ? "ACTIVE" : "INACTIVE"; }
    protected static Object value(Reading r) {
        return r.getNumericValue() != null ? r.getNumericValue() : Map.of("latitude", r.getLatitude(), "longitude", r.getLongitude());
    }
    protected static String stamp(Reading r) { return date(LocalDateTime.ofInstant(r.getTimestamp(), ZoneOffset.UTC)); }
    protected static String unit(Sensor s) {
        return switch (s.getType()) {
            case GPS -> null;
            case ATMOSPHERIC_PRESSURE -> "HPA";
            case ACCELERATION -> "G";
            case TEMPERATURE -> "CELSIUS";
        };
    }
    protected static SensorViews.Latest latestView(Reading r) {
        var s = r.getSensor();
        return new SensorViews.Latest(s.getSensorNumber(), type(s), value(r), unit(s), stamp(r));
    }
    protected Reading latest(Sensor s) {
        return em.createQuery("select r from Reading r where r.sensor=:s order by r.timestamp desc,r.id desc", Reading.class)
                .setParameter("s", s).setMaxResults(1).getResultStream().findFirst().orElse(null);
    }
}
