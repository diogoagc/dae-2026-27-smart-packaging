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
public class SensorQueryBean extends MonitorSupport {
    @EJB private ReadingBean readings;

    public List<SensorViews.Summary> sensors() {
        return em.createQuery("select s from Sensor s order by s.sensorNumber", Sensor.class).getResultList().stream().map(s -> {
            var p = s.getShippingPackage();
            return new SensorViews.Summary(s.getSensorNumber(), s.getId(), type(s), state(s), p.getId(), p.getOrder().getId());
        }).toList();
    }
    public List<SensorViews.Brief> active() {
        return em.createQuery("select s from Sensor s where s.active=true order by s.sensorNumber", Sensor.class)
                .getResultList().stream().map(MonitorSupport::brief).toList();
    }
    public SensorViews.Detail sensorDetail(long id, String user) throws Exception {
        var s = sensor(id, user);
        var p = s.getShippingPackage();
        var r = latest(s);
        return new SensorViews.Detail(id, s.getId(), type(s), state(s), ref(p), p.getOrder().getId(), date(s.getActivationDate()),
                r == null ? null : new SensorViews.Last(value(r), stamp(r)));
    }
    public SensorViews.Latest latestReading(long id, String user) throws Exception {
        var r = latest(sensor(id, user));
        if (r == null) throw new NotFoundException("No readings yet");
        return latestView(r);
    }
    public SensorViews.Received receive(long id, Requests.Reading body) throws Exception {
        var s = find(Sensor.class, id);
        if (!s.getId().equals(body.identifier)) throw new BadRequestException("Identifier does not match sensor ID");
        Object input = null;
        if (body.value instanceof JsonNumber n) input = n.doubleValue();
        if (body.value instanceof JsonObject p && p.size() == 2 && p.get("latitude") instanceof JsonNumber lat
                && p.get("longitude") instanceof JsonNumber lon)
            input = Map.of("latitude", lat.doubleValue(), "longitude", lon.doubleValue());
        var r = readings.receive(s.getId(), input);
        return r == null ? null : new SensorViews.Received(r.getId(), id, type(s), value(r), stamp(r), "Sensor reading received successfully");
    }
    private List<Reading> history(Sensor s) {
        return em.createQuery("select r from Reading r where r.sensor=:s order by r.timestamp,r.id", Reading.class)
                .setParameter("s", s).getResultList();
    }
    public List<SensorViews.Reading> readings(long id, String user) throws Exception {
        var s = sensor(id, user);
        return history(s).stream().map(r -> new SensorViews.Reading(r.getId(), value(r), unit(s), stamp(r))).toList();
    }
    public List<SensorViews.Acceleration> acceleration(long id, String user) throws Exception {
        var s = sensor(id, user);
        if (s.getType() != SensorType.ACCELERATION) return List.of();
        return history(s).stream().map(r -> new SensorViews.Acceleration(r.getId(), id, value(r), "G", stamp(r))).toList();
    }
}
