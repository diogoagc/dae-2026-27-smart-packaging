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
public class PackageQueryBean extends MonitorSupport {
    @EJB private HistoryBean history;
    @EJB private AlertBean alerts;

    public List<OrderViews.History> packageHistory(long id, String user) throws Exception {
        parcel(id, user);
        return history.list("PACKAGE", id);
    }
    public PackageViews.Detail packageDetail(long id, String user) throws Exception {
        var p = parcel(id, user);
        return new PackageViews.Detail(id, p.getNumber(), p.getOrder().getId(), p.getStatus().name(), packaging(p),
                p.getProducts().stream().map(v -> new PackageViews.ProductLine(v.getId(), v.getName(), v.getQuantity())).toList(),
                p.getSensors().stream().map(MonitorSupport::brief).toList());
    }
    public PackageViews.Status packageStatus(long id, String user) throws Exception {
        var p = parcel(id, user);
        return new PackageViews.Status(id, p.getNumber(), p.getStatus().name(), date(p.getShipmentDate()), date(p.getDeliveryDate()));
    }
    public List<SensorViews.Brief> packageSensors(long id, String user) throws Exception {
        return parcel(id, user).getSensors().stream().map(MonitorSupport::brief).toList();
    }
    public List<SensorViews.Latest> packageReadings(long id, String user) throws Exception {
        return em.createQuery("select r from Reading r where r.sensor.shippingPackage=:p order by r.timestamp,r.id", Reading.class)
                .setParameter("p", parcel(id, user)).getResultList().stream().map(MonitorSupport::latestView).toList();
    }
    public PackageViews.Location location(long id, String user) throws Exception {
        var r = em.createQuery("select r from Reading r where r.sensor.shippingPackage=:p and r.sensor.type=:gps order by r.timestamp desc,r.id desc", Reading.class)
                .setParameter("p", parcel(id, user)).setParameter("gps", SensorType.GPS).setMaxResults(1)
                .getResultStream().findFirst().orElseThrow(() -> new NotFoundException("No GPS readings yet"));
        return new PackageViews.Location(id, r.getLatitude(), r.getLongitude(), stamp(r));
    }
    public List<AlertViews.Event> events(long id, String user) throws Exception {
        var p = parcel(id, user);
        return alerts.impacts(user, p.getOrder().getId(), p.getNumber()).stream().map(r ->
                new AlertViews.Event(r.getId(), "IMPACT", AlertBean.IMPACT, stamp(r), r.getNumericValue(), "G")).toList();
    }
}
