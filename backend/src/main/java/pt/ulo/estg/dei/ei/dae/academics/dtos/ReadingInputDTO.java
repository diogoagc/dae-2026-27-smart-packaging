package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;

public class ReadingInputDTO implements Serializable {
    private String sensorId;
    private Object value;

    public ReadingInputDTO() {
    }

    public ReadingInputDTO(String sensorId, Object value) {
        this.sensorId = sensorId;
        this.value = value;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }


}
