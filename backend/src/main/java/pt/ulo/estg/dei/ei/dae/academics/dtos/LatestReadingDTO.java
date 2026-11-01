package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class LatestReadingDTO implements Serializable {
    private String sensorId;
    private SensorType type;
    private long orderId;
    private long packageNumber;
    private String productCode;
    private MeasurementDTO reading;

    public LatestReadingDTO() {
    }

    public LatestReadingDTO(String sensorId, SensorType type, long orderId, long packageNumber, String productCode, MeasurementDTO reading) {
        this.sensorId = sensorId;
        this.type = type;
        this.orderId = orderId;
        this.packageNumber = packageNumber;
        this.productCode = productCode;
        this.reading = reading;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public SensorType getType() {
        return type;
    }

    public void setType(SensorType type) {
        this.type = type;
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

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public MeasurementDTO getReading() {
        return reading;
    }

    public void setReading(MeasurementDTO reading) {
        this.reading = reading;
    }

    public static LatestReadingDTO from(Sensor sensor, Reading reading) {
        return new LatestReadingDTO(sensor.getId(), sensor.getType(),
                sensor.getShippingPackage().getOrder().getId(), sensor.getShippingPackage().getNumber(),
                sensor.getProduct() == null ? null : sensor.getProduct().getCode(), MeasurementDTO.from(reading));
    }
}
