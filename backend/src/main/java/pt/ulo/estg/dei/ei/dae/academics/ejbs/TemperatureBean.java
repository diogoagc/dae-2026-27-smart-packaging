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
public class TemperatureBean extends MonitorSupport {

    private List<Reading> temperatures(Long customer) {
        String filter = customer == null ? " and s.active=true" : " and s.shippingPackage.order.customer.id=:customer";
        var q = em.createQuery("select r from Reading r join r.sensor s where s.type=:type" + filter
                + " and not exists (select later.id from Reading later where later.sensor=s and (later.timestamp>r.timestamp"
                + " or (later.timestamp=r.timestamp and later.id>r.id))) order by s.sensorNumber", Reading.class);
        q.setParameter("type", SensorType.TEMPERATURE);
        if (customer != null) q.setParameter("customer", customer);
        return q.getResultList();
    }
    public List<SensorViews.Temperature> temperatures() {
        return temperatures(null).stream().map(r -> {
            var s = r.getSensor();
            var p = s.getShippingPackage();
            return new SensorViews.Temperature(s.getSensorNumber(), s.getId(), p.getOrder().getId(), p.getId(), value(r), unit(s), stamp(r));
        }).toList();
    }
    public List<SensorViews.Mine> myTemperatures(String user) {
        return temperatures(access.customerIdFor(user)).stream().map(r -> {
            var s = r.getSensor();
            var p = s.getShippingPackage();
            return new SensorViews.Mine(s.getSensorNumber(), p.getOrder().getId(), p.getId(), value(r), unit(s), stamp(r));
        }).toList();
    }
}
