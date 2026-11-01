package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;

public class IgnoredReadingDTO implements Serializable {
    private String sensorId;
    private boolean accepted;
    private String reason;

    public IgnoredReadingDTO() {
    }

    public IgnoredReadingDTO(String sensorId, boolean accepted, String reason) {
        this.sensorId = sensorId;
        this.accepted = accepted;
        this.reason = reason;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public void setAccepted(boolean accepted) {
        this.accepted = accepted;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }


}
