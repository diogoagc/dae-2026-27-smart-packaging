package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import java.util.LinkedHashMap;
import java.util.List;

@Stateless
public class SensorBean {
    @PersistenceContext
    private EntityManager entityManager;
    @EJB
    private AccessBean accessBean;
    @EJB
    private PackageBean packageBean;

    public Sensor find(String id) throws MyEntityNotFoundException {
        var sensor = entityManager.createQuery("select s from Sensor s where s.identifier = :id", Sensor.class)
                .setParameter("id", id).getResultStream().findFirst().orElse(null);
        if (sensor == null) {
            throw new MyEntityNotFoundException("Sensor " + id + " not found");
        }
        initialize(sensor);
        return sensor;
    }

    public Sensor find(String id, String username) throws MyEntityNotFoundException {
        var sensor = find(id);
        accessBean.checkOrder(sensor.getShippingPackage().getOrder(), username);
        return sensor;
    }

    public List<Sensor> findAll(String username, SensorType type, boolean active, Long orderId, Long number)
            throws MyEntityNotFoundException {
        packageBean.checkFilter(username, orderId, number);
        Long customerId = accessBean.customerIdFor(username);
        var jpql = new StringBuilder("SELECT s FROM Sensor s JOIN s.shippingPackage p "
                + "JOIN p.order o JOIN o.customer WHERE s.active = :active");
        var parameters = new LinkedHashMap<String, Object>();
        parameters.put("active", active);
        if (customerId != null) {
            jpql.append(" AND o.customer.id = :customerId");
            parameters.put("customerId", customerId);
        }
        if (type != null) {
            jpql.append(" AND s.type = :type");
            parameters.put("type", type);
        }
        if (orderId != null) {
            jpql.append(" AND o.id = :orderId");
            parameters.put("orderId", orderId);
        }
        if (number != null) {
            jpql.append(" AND p.number = :number");
            parameters.put("number", number);
        }
        jpql.append(" ORDER BY s.identifier");
        var query = entityManager.createQuery(jpql.toString(), Sensor.class);
        parameters.forEach(query::setParameter);
        var sensors = query.getResultList();
        sensors.forEach(this::initialize);
        return sensors;
    }

    public void initialize(Sensor sensor) {
        sensor.getShippingPackage().getOrder().getCustomer().getName();
        if (sensor.getProduct() != null) {
            sensor.getProduct().getCode();
        }
    }
}
