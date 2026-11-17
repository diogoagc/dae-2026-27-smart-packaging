package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.util.List;

public final class SensorViews {
    private SensorViews() {}

    public static final class Brief {
        public final long id;
        public final String identifier;
        public final String type;
        public final String status;

        public Brief(long id, String identifier, String type, String status) {
            this.id = id;
            this.identifier = identifier;
            this.type = type;
            this.status = status;
        }
    }

    public static final class Summary {
        public final long id;
        public final String identifier;
        public final String type;
        public final String status;
        public final long packageId;
        public final long orderId;

        public Summary(long id, String identifier, String type, String status, long packageId, long orderId) {
            this.id = id;
            this.identifier = identifier;
            this.type = type;
            this.status = status;
            this.packageId = packageId;
            this.orderId = orderId;
        }
    }

    public static final class Detail {
        public final long id;
        public final String identifier;
        public final String type;
        public final String status;
        @jakarta.json.bind.annotation.JsonbProperty("package")
        public final PackageViews.Ref shippingPackage;
        public final long orderId;
        public final String activationDate;
        public final Last latestReading;

        public Detail(long id, String identifier, String type, String status, PackageViews.Ref shippingPackage, long orderId, String activationDate, Last latestReading) {
            this.id = id;
            this.identifier = identifier;
            this.type = type;
            this.status = status;
            this.shippingPackage = shippingPackage;
            this.orderId = orderId;
            this.activationDate = activationDate;
            this.latestReading = latestReading;
        }
    }

    public static final class Last {
        public final Object value;
        public final String date;

        public Last(Object value, String date) {
            this.value = value;
            this.date = date;
        }
    }

    public static final class Reading {
        public final long id;
        public final Object value;
        @jakarta.json.bind.annotation.JsonbProperty(nillable = false)
        public final String unit;
        public final String timestamp;

        public Reading(long id, Object value, String unit, String timestamp) {
            this.id = id;
            this.value = value;
            this.unit = unit;
            this.timestamp = timestamp;
        }
    }

    public static final class Latest {
        public final long sensorId;
        public final String type;
        public final Object value;
        @jakarta.json.bind.annotation.JsonbProperty(nillable = false)
        public final String unit;
        public final String timestamp;

        public Latest(long sensorId, String type, Object value, String unit, String timestamp) {
            this.sensorId = sensorId;
            this.type = type;
            this.value = value;
            this.unit = unit;
            this.timestamp = timestamp;
        }
    }

    public static final class Acceleration {
        public final long id;
        public final long sensorId;
        public final Object value;
        @jakarta.json.bind.annotation.JsonbProperty(nillable = false)
        public final String unit;
        public final String timestamp;

        public Acceleration(long id, long sensorId, Object value, String unit, String timestamp) {
            this.id = id;
            this.sensorId = sensorId;
            this.value = value;
            this.unit = unit;
            this.timestamp = timestamp;
        }
    }

    public static final class Temperature {
        public final long sensorId;
        public final String identifier;
        public final long orderId;
        public final long packageId;
        public final Object value;
        @jakarta.json.bind.annotation.JsonbProperty(nillable = false)
        public final String unit;
        public final String timestamp;

        public Temperature(long sensorId, String identifier, long orderId, long packageId, Object value, String unit, String timestamp) {
            this.sensorId = sensorId;
            this.identifier = identifier;
            this.orderId = orderId;
            this.packageId = packageId;
            this.value = value;
            this.unit = unit;
            this.timestamp = timestamp;
        }
    }

    public static final class Mine {
        public final long sensorId;
        public final long orderId;
        public final long packageId;
        public final Object value;
        @jakarta.json.bind.annotation.JsonbProperty(nillable = false)
        public final String unit;
        public final String timestamp;

        public Mine(long sensorId, long orderId, long packageId, Object value, String unit, String timestamp) {
            this.sensorId = sensorId;
            this.orderId = orderId;
            this.packageId = packageId;
            this.value = value;
            this.unit = unit;
            this.timestamp = timestamp;
        }
    }

    public static final class Received {
        public final long id;
        public final long sensorId;
        public final String type;
        public final Object value;
        public final String timestamp;
        public final String message;

        public Received(long id, long sensorId, String type, Object value, String timestamp, String message) {
            this.id = id;
            this.sensorId = sensorId;
            this.type = type;
            this.value = value;
            this.timestamp = timestamp;
            this.message = message;
        }
    }
}
