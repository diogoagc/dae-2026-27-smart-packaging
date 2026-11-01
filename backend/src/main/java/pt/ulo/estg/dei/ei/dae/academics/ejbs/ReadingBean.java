package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Stateless
public class ReadingBean {
    @PersistenceContext
    private EntityManager entityManager;
    @EJB
    private SensorBean sensorBean;
    @EJB
    private PackageBean packageBean;
    @EJB
    private AccessBean accessBean;

    public static void validateValue(SensorType type, Object value) {
        if (type == SensorType.GPS) {
            if (!(value instanceof Map<?, ?> position) || position.size() != 2
                    || !(position.get("latitude") instanceof Number latitude)
                    || !(position.get("longitude") instanceof Number longitude)
                    || !Double.isFinite(latitude.doubleValue()) || !Double.isFinite(longitude.doubleValue())
                    || latitude.doubleValue() < -90 || latitude.doubleValue() > 90
                    || longitude.doubleValue() < -180 || longitude.doubleValue() > 180) {
                throw new IllegalArgumentException("GPS needs valid numeric latitude and longitude");
            }
            return;
        }
        if (!(value instanceof Number number) || !Double.isFinite(number.doubleValue())) {
            throw new IllegalArgumentException("This sensor needs a finite numeric value");
        }
        if (type == SensorType.ATMOSPHERIC_PRESSURE && number.doubleValue() <= 0) {
            throw new IllegalArgumentException("Atmospheric pressure must be positive");
        }
        if (type == SensorType.ACCELERATION && number.doubleValue() < 0) {
            throw new IllegalArgumentException("Acceleration must not be negative");
        }
    }

    public Reading receive(String sensorId, Object value) throws MyEntityNotFoundException {
        var sensor = sensorBean.find(sensorId);
        packageBean.lockOrder(sensor.getShippingPackage().getOrder().getId());
        // Re-read after waiting for the order lock; the earlier entity may now be stale.
        entityManager.refresh(sensor);
        if (!sensor.isActive()) {
            return null;
        }
        validateValue(sensor.getType(), value);
        Double numericValue = null;
        Double latitude = null;
        Double longitude = null;
        if (sensor.getType() == SensorType.GPS) {
            var position = (Map<?, ?>) value;
            latitude = ((Number) position.get("latitude")).doubleValue();
            longitude = ((Number) position.get("longitude")).doubleValue();
        } else {
            numericValue = ((Number) value).doubleValue();
        }
        // Receipt time belongs to the backend, never to a client-provided clock.
        // Match PostgreSQL timestamp precision so exact history bounds round-trip.
        var reading = new Reading(sensor, Instant.now().truncatedTo(ChronoUnit.MICROS), numericValue, latitude, longitude);
        entityManager.persist(reading);
        entityManager.flush();
        sensorBean.initialize(sensor);
        return reading;
    }

    public List<Reading> findHistory(String sensorId, String username, Instant from, Instant to)
            throws MyEntityNotFoundException {
        sensorBean.find(sensorId, username);
        checkRange(from, to);
        var jpql = new StringBuilder("SELECT r FROM Reading r WHERE r.sensor.id = :sensorId");
        if (from != null) jpql.append(" AND r.timestamp >= :from");
        if (to != null) jpql.append(" AND r.timestamp <= :to");
        jpql.append(" ORDER BY r.timestamp, r.id");
        var query = entityManager.createQuery(jpql.toString(), Reading.class).setParameter("sensorId", sensorId);
        if (from != null) query.setParameter("from", from);
        if (to != null) query.setParameter("to", to);
        var readings = query.getResultList();
        readings.forEach(r -> sensorBean.initialize(r.getSensor()));
        return readings;
    }

    public Map<Sensor, Reading> findLatest(String username, SensorType type, Long orderId, Long number)
            throws MyEntityNotFoundException {
        var result = new LinkedHashMap<Sensor, Reading>();
        for (var sensor : sensorBean.findAll(username, type, true, orderId, number)) {
            var readings = entityManager.createQuery("SELECT r FROM Reading r WHERE r.sensor.id = :sensorId "
                            + "ORDER BY r.timestamp DESC, r.id DESC", Reading.class)
                    .setParameter("sensorId", sensor.getId()).setMaxResults(1).getResultList();
            result.put(sensor, readings.isEmpty() ? null : readings.getFirst());
        }
        return result;
    }

    public List<Reading> findImpacts(String username, Long orderId, Long number, Instant from, Instant to)
            throws MyEntityNotFoundException {
        packageBean.checkFilter(username, orderId, number);
        checkRange(from, to);
        Long customerId = accessBean.customerIdFor(username);
        var jpql = new StringBuilder("SELECT r FROM Reading r JOIN FETCH r.sensor s "
                + "JOIN FETCH s.shippingPackage p JOIN FETCH p.order o JOIN FETCH o.customer "
                + "WHERE s.type = :type");
        var parameters = new LinkedHashMap<String, Object>();
        parameters.put("type", SensorType.ACCELERATION);
        if (customerId != null) {
            jpql.append(" AND o.customer.id = :customerId");
            parameters.put("customerId", customerId);
        }
        if (orderId != null) {
            jpql.append(" AND o.id = :orderId");
            parameters.put("orderId", orderId);
        }
        if (number != null) {
            jpql.append(" AND p.number = :number");
            parameters.put("number", number);
        }
        if (from != null) {
            jpql.append(" AND r.timestamp >= :from");
            parameters.put("from", from);
        }
        if (to != null) {
            jpql.append(" AND r.timestamp <= :to");
            parameters.put("to", to);
        }
        jpql.append(" ORDER BY r.timestamp DESC, r.id DESC");
        var query = entityManager.createQuery(jpql.toString(), Reading.class);
        parameters.forEach(query::setParameter);
        var readings = query.getResultList();
        for (var reading : readings) {
            sensorBean.initialize(reading.getSensor());
            // A volume-level impact affects every product; a product sensor affects only that product.
            reading.getSensor().getShippingPackage().getProducts().size();
        }
        return readings;
    }

    public static void checkRange(Instant from, Instant to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("from must not be later than to");
        }
    }
}
