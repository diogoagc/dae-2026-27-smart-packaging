package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.*;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Singleton
@Startup
public class ConfigBean {
    private static final Logger logger = Logger.getLogger(ConfigBean.class.getName());
    @EJB
    private UserBean userBean;
    @EJB
    private OrderBean orderBean;
    @EJB
    private PackageBean packageBean;
    @EJB
    private ReadingBean readingBean;

    @PostConstruct
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public void populateDB() {
        try {
            userBean.create("manager", "demo123", "Operations manager", UserRole.MANAGER, null);
            userBean.create("logistics", "demo123", "Logistics simulator", UserRole.LOGISTICS, null);
            userBean.create("sensor", "demo123", "Sensor simulator", UserRole.SENSOR, null);
            userBean.create("maria", "demo123", "Maria Silva", UserRole.CUSTOMER, 10001L);
            userBean.create("joao", "demo123", "Joao Santos", UserRole.CUSTOMER, 10002L);
            if (orderBean.exists(23456)) {
                logger.info("Existing monitoring scenario found; seed data left unchanged");
                return;
            }

            var maria = new CustomerDTO(10001, "Maria Silva");
            var joao = new CustomerDTO(10002, "Joao Santos");
            orderBean.create(new OrderCreateDTO(23456, maria, List.of(
                    new PackageCreateDTO(1, 1, PackagingType.ISOTHERMAL_BOX,
                            List.of(new ProductDTO("XPTO", "Strawberry ice cream", ProductType.FOOD, 24)),
                            List.of(new SensorRegistrationDTO("TEMP-001", SensorType.TEMPERATURE, null))),
                    new PackageCreateDTO(2, 2, PackagingType.PRODUCT_PACKAGING,
                            List.of(new ProductDTO("TV-ABC", "Television ABC", ProductType.ELECTRONICS, 1)),
                            List.of(new SensorRegistrationDTO("GPS-001", SensorType.GPS, "TV-ABC"),
                                    new SensorRegistrationDTO("ACC-001", SensorType.ACCELERATION, "TV-ABC"))))));
            packageBean.create(23456, new PackageCreateDTO(3, 2, PackagingType.PRODUCT_PACKAGING,
                    List.of(new ProductDTO("TV-BCE", "Television BCE", ProductType.ELECTRONICS, 1)),
                    List.of(new SensorRegistrationDTO("GPS-002", SensorType.GPS, "TV-BCE"),
                            new SensorRegistrationDTO("ACC-002", SensorType.ACCELERATION, "TV-BCE"),
                            new SensorRegistrationDTO("PRES-001", SensorType.ATMOSPHERIC_PRESSURE, null))));
            packageBean.create(23456, new PackageCreateDTO(4, 3, PackagingType.STANDARD_BOX,
                    List.of(new ProductDTO("CABLE", "HDMI cable", ProductType.ELECTRONICS, 2),
                            new ProductDTO("GUIDE", "Printed setup guide", ProductType.OTHER, 1)),
                    List.of(new SensorRegistrationDTO("TEMP-NEW", SensorType.TEMPERATURE, null),
                            new SensorRegistrationDTO("ACC-VOLUME", SensorType.ACCELERATION, null))));

            readingBean.receive("TEMP-001", -18.5);
            readingBean.receive("TEMP-001", -17.8);
            readingBean.receive("GPS-001", Map.of("latitude", 39.744, "longitude", -8.807));
            readingBean.receive("ACC-001", 5.0);
            readingBean.receive("GPS-002", Map.of("latitude", 39.743, "longitude", -8.806));
            readingBean.receive("PRES-001", 1013.2);
            readingBean.receive("ACC-002", 3.2);
            readingBean.receive("ACC-VOLUME", 3.7);
            // TEMP-NEW intentionally has no readings: EP13 must return reading: null.
            packageBean.deliver(23456, 3);
            assertIgnored("ACC-002", 7.0);
            assertIgnored("PRES-001", 1011.0);

            orderBean.create(new OrderCreateDTO(23457, joao, List.of(
                    new PackageCreateDTO(1, 1, PackagingType.STANDARD_BOX,
                            List.of(new ProductDTO("ROUTER", "Wireless router", ProductType.ELECTRONICS, 1)),
                            List.of(new SensorRegistrationDTO("TEMP-002", SensorType.TEMPERATURE, null),
                                    new SensorRegistrationDTO("PRES-002", SensorType.ATMOSPHERIC_PRESSURE, null),
                                    new SensorRegistrationDTO("GPS-003", SensorType.GPS, null),
                                    new SensorRegistrationDTO("ACC-003", SensorType.ACCELERATION, "ROUTER"))))));
            readingBean.receive("TEMP-002", 21.4);
            readingBean.receive("PRES-002", 1012.8);
            readingBean.receive("GPS-003", Map.of("latitude", 38.722, "longitude", -9.139));
            readingBean.receive("ACC-003", 2.8);

            orderBean.create(new OrderCreateDTO(23458, maria, List.of(
                    new PackageCreateDTO(1, 1, PackagingType.ISOTHERMAL_BOX,
                            List.of(new ProductDTO("YOGURT", "Natural yogurt", ProductType.FOOD, 6)),
                            List.of(new SensorRegistrationDTO("TEMP-OLD", SensorType.TEMPERATURE, null),
                                    new SensorRegistrationDTO("ACC-OLD", SensorType.ACCELERATION, null))))));
            readingBean.receive("TEMP-OLD", 4.2);
            readingBean.receive("ACC-OLD", 3.4);
            orderBean.deliver(23458);
            assertIgnored("TEMP-OLD", 8.0);
            assertIgnored("ACC-OLD", 9.0);
            logger.info("Monitoring test scenario ready: 3 orders, 2 customers, all 4 sensor types, "
                    + "partial/full deliveries, retained impacts and an active sensor without readings");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Could not create the required startup test scenario", e);
            throw new IllegalStateException("Startup scenario failed", e);
        }
    }

    private void assertIgnored(String sensorId, Object value) throws Exception {
        int before = readingBean.findHistory(sensorId, "manager", null, null).size();
        if (readingBean.receive(sensorId, value) != null
                || readingBean.findHistory(sensorId, "manager", null, null).size() != before) {
            throw new IllegalStateException("A delivered sensor accepted a message: " + sensorId);
        }
    }
}
