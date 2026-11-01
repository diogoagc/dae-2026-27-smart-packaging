package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class ReadingDTO implements Serializable {
    private long id;
    private String sensorId;
    private SensorType type;
    private long orderId;
    private long packageNumber;
    private String productCode;
    private String timestamp;
    private Object value;
    private String unit;

    public ReadingDTO() {
    }

    public ReadingDTO(long id, String sensorId, SensorType type, long orderId, long packageNumber, String productCode, String timestamp, Object value, String unit) {
        this.id = id;
        this.sensorId = sensorId;
        this.type = type;
        this.orderId = orderId;
        this.packageNumber = packageNumber;
        this.productCode = productCode;
        this.timestamp = timestamp;
        this.value = value;
        this.unit = unit;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public static ReadingDTO from(Reading entity) {
        var sensor = entity.getSensor();
        return new ReadingDTO(entity.getId(), sensor.getId(), sensor.getType(),
                sensor.getShippingPackage().getOrder().getId(), sensor.getShippingPackage().getNumber(),
                sensor.getProduct() == null ? null : sensor.getProduct().getCode(),
                entity.getTimestamp().toString(), MeasurementDTO.valueOf(entity), sensor.getType().getUnit());
    }

    public static List<ReadingDTO> from(List<Reading> entities) {
        return entities.stream().map(ReadingDTO::from).collect(Collectors.toList());
    }
}
