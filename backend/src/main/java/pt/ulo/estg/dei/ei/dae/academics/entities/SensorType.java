package pt.ulo.estg.dei.ei.dae.academics.entities;

public enum SensorType {
    TEMPERATURE("C"),
    ATMOSPHERIC_PRESSURE("hPa"),
    ACCELERATION("g"),
    GPS("degrees");

    private final String unit;

    SensorType(String unit) {
        this.unit = unit;
    }

    public String getUnit() {
        return unit;
    }
}
