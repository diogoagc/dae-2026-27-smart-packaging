package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class ImpactDTO implements Serializable {
    private long readingId;
    private String sensorId;
    private long orderId;
    private long packageNumber;
    private CustomerDTO customer;
    private List<ProductDTO> products;
    private String timestamp;
    private double acceleration;
    private String unit;

    public ImpactDTO() {
    }

    public ImpactDTO(long readingId, String sensorId, long orderId, long packageNumber, CustomerDTO customer, List<ProductDTO> products, String timestamp, double acceleration, String unit) {
        this.readingId = readingId;
        this.sensorId = sensorId;
        this.orderId = orderId;
        this.packageNumber = packageNumber;
        this.customer = customer;
        this.products = products;
        this.timestamp = timestamp;
        this.acceleration = acceleration;
        this.unit = unit;
    }

    public long getReadingId() {
        return readingId;
    }

    public void setReadingId(long readingId) {
        this.readingId = readingId;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public long getPackageNumber() {
        return packageNumber;
    }

    public void setPackageNumber(long packageNumber) {
        this.packageNumber = packageNumber;
    }

    public CustomerDTO getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerDTO customer) {
        this.customer = customer;
    }

    public List<ProductDTO> getProducts() {
        return products;
    }

    public void setProducts(List<ProductDTO> products) {
        this.products = products;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public double getAcceleration() {
        return acceleration;
    }

    public void setAcceleration(double acceleration) {
        this.acceleration = acceleration;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public static ImpactDTO from(Reading reading) {
        var sensor = reading.getSensor();
        var shippingPackage = sensor.getShippingPackage();
        var products = sensor.getProduct() == null
                ? shippingPackage.getProducts() : List.of(sensor.getProduct());
        return new ImpactDTO(reading.getId(), sensor.getId(), shippingPackage.getOrder().getId(),
                shippingPackage.getNumber(), CustomerDTO.from(shippingPackage.getOrder().getCustomer()),
                ProductDTO.from(products), reading.getTimestamp().toString(), reading.getNumericValue(), "g");
    }

    public static List<ImpactDTO> from(List<Reading> readings) {
        return readings.stream().map(ImpactDTO::from).collect(Collectors.toList());
    }
}
