package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.util.List;

public final class LogisticsViews {
    private LogisticsViews() {}

    public static final class Registered {
        public final long id;
        public final String status;
        public final int packageCount;
        public final String message;

        public Registered(long id, String status, int packageCount, String message) {
            this.id = id;
            this.status = status;
            this.packageCount = packageCount;
            this.message = message;
        }
    }

    public static final class AddedPackage {
        public final long id;
        public final long number;
        public final String status;
        public final int sensorCount;

        public AddedPackage(long id, long number, String status, int sensorCount) {
            this.id = id;
            this.number = number;
            this.status = status;
            this.sensorCount = sensorCount;
        }
    }

    public static final class Added {
        public final long orderId;
        public final List<AddedPackage> packages;
        public final String message;

        public Added(long orderId, List<AddedPackage> packages, String message) {
            this.orderId = orderId;
            this.packages = packages;
            this.message = message;
        }
    }

    public static final class Status {
        public final long id;
        public final String status;
        public final String message;

        public Status(long id, String status, String message) {
            this.id = id;
            this.status = status;
            this.message = message;
        }
    }

    public static final class Sensor {
        public final long id;
        public final String status;

        public Sensor(long id, String status) {
            this.id = id;
            this.status = status;
        }
    }

    public static final class PackageDelivery {
        public final long packageId;
        public final String status;
        public final String deliveryDate;
        public final List<Sensor> sensors;
        public final String message;

        public PackageDelivery(long packageId, String status, String deliveryDate, List<Sensor> sensors, String message) {
            this.packageId = packageId;
            this.status = status;
            this.deliveryDate = deliveryDate;
            this.sensors = sensors;
            this.message = message;
        }
    }

    public static final class Delivery {
        public final long id;
        public final String status;
        public final long deactivatedSensorCount;
        public final String message;

        public Delivery(long id, String status, long deactivatedSensorCount, String message) {
            this.id = id;
            this.status = status;
            this.deactivatedSensorCount = deactivatedSensorCount;
            this.message = message;
        }
    }
}
