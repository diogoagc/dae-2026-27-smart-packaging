package pt.ulo.estg.dei.ei.dae.academics.ws;

import pt.ulo.estg.dei.ei.dae.academics.entities.DeliveryStatus;
import pt.ulo.estg.dei.ei.dae.academics.entities.SensorType;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

public class QueryParameters {
    private QueryParameters() {
    }

    public static long id(String value, String name) {
        try {
            long id = Long.parseLong(value);
            if (id > 0) return id;
        } catch (NumberFormatException ignored) {
        }
        throw new IllegalArgumentException(name + " must be a positive integer");
    }

    public static Long optionalId(String value, String name) {
        return value == null ? null : id(value, name);
    }

    public static String sensorId(String value) {
        if (value == null || value.length() > 64 || !value.matches("[A-Za-z0-9][A-Za-z0-9._-]*")) {
            throw new IllegalArgumentException("Invalid sensor ID");
        }
        return value;
    }

    public static DeliveryStatus status(String value) {
        try {
            return value == null ? DeliveryStatus.IN_TRANSIT : DeliveryStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("status must be IN_TRANSIT or DELIVERED");
        }
    }

    public static SensorType type(String value) {
        try {
            return value == null ? null : SensorType.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported sensor type");
        }
    }

    public static boolean active(String value) {
        if (value == null || "true".equals(value)) return true;
        if ("false".equals(value)) return false;
        throw new IllegalArgumentException("active must be true or false");
    }

    public static Instant time(String value, String name) {
        if (value == null) return null;
        try {
            return OffsetDateTime.parse(value).toInstant();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(name + " must be an ISO 8601 date-time with a timezone");
        }
    }

    public static void delivered(String status) {
        if (!"DELIVERED".equals(status)) throw new IllegalArgumentException("Only DELIVERED is supported");
    }
}
