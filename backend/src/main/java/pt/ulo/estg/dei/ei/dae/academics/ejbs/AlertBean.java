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
public class AlertBean extends MonitorSupport {
    @EJB private ReadingBean readings;

    static final String IMPACT = "Package sustained a strong impact";
    public List<Reading> impacts(String user, Long orderId, Long number) throws Exception {
        return readings.findImpacts(user, orderId, number, null, null);
    }
    public List<AlertViews.Summary> alerts(String user) throws Exception {
        return impacts(user, null, null).stream().map(r -> {
            var p = r.getSensor().getShippingPackage();
            return new AlertViews.Summary(r.getId(), "IMPACT", IMPACT, p.getOrder().getId(), p.getId(), stamp(r), r.getNumericValue(), "G");
        }).toList();
    }
    public List<AlertViews.Mine> myAlerts(String user) throws Exception {
        return impacts(user, null, null).stream().map(r -> {
            var p = r.getSensor().getShippingPackage();
            return new AlertViews.Mine(r.getId(), "IMPACT", IMPACT, p.getOrder().getId(), p.getId(), stamp(r));
        }).toList();
    }
    public AlertViews.Detail alert(long id, String user) throws Exception {
        var r = find(Reading.class, id);
        var s = r.getSensor();
        var p = s.getShippingPackage();
        access.checkOrder(p.getOrder(), user);
        if (s.getType() != SensorType.ACCELERATION) throw new NotFoundException("Alert not found");
        var v = s.getProduct();
        return new AlertViews.Detail(id, "IMPACT", IMPACT, stamp(r), r.getNumericValue(), "G", s.getSensorNumber(),
                ref(p), new AlertViews.OrderRef(p.getOrder().getId()), v == null ? null : new AlertViews.ProductRef(v.getId(), v.getName()));
    }
}
