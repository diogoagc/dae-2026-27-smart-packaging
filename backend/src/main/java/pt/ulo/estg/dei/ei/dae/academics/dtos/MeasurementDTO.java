package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class MeasurementDTO implements Serializable {
    private long id;
    private String timestamp;
    private Object value;
    private String unit;

    public MeasurementDTO() {
    }

    public MeasurementDTO(long id, String timestamp, Object value, String unit) {
        this.id = id;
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

    public static Object valueOf(Reading reading) {
        if (reading.getSensor().getType() == SensorType.GPS) {
            return new PositionDTO(reading.getLatitude(), reading.getLongitude());
        }
        return reading.getNumericValue();
    }

    public static MeasurementDTO from(Reading reading) {
        if (reading == null) {
            return null;
        }
        return new MeasurementDTO(reading.getId(), reading.getTimestamp().toString(),
                valueOf(reading), reading.getSensor().getType().getUnit());
    }
}
