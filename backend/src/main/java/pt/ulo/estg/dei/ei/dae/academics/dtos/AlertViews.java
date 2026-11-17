package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.util.List;

public final class AlertViews {
    private AlertViews() {}

    public static final class OrderRef {
        public final long id;

        public OrderRef(long id) {
            this.id = id;
        }
    }

    public static final class ProductRef {
        public final long id;
        public final String name;

        public ProductRef(long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public static final class Summary {
        public final long id;
        public final String type;
        public final String description;
        public final long orderId;
        public final long packageId;
        public final String date;
        public final double value;
        public final String unit;

        public Summary(long id, String type, String description, long orderId, long packageId, String date, double value, String unit) {
            this.id = id;
            this.type = type;
            this.description = description;
            this.orderId = orderId;
            this.packageId = packageId;
            this.date = date;
            this.value = value;
            this.unit = unit;
        }
    }

    public static final class Mine {
        public final long id;
        public final String type;
        public final String description;
        public final long orderId;
        public final long packageId;
        public final String date;

        public Mine(long id, String type, String description, long orderId, long packageId, String date) {
            this.id = id;
            this.type = type;
            this.description = description;
            this.orderId = orderId;
            this.packageId = packageId;
            this.date = date;
        }
    }

    public static final class OrderAlert {
        public final long id;
        public final String type;
        public final String description;
        public final long packageId;
        public final String date;
        public final double value;
        public final String unit;

        public OrderAlert(long id, String type, String description, long packageId, String date, double value, String unit) {
            this.id = id;
            this.type = type;
            this.description = description;
            this.packageId = packageId;
            this.date = date;
            this.value = value;
            this.unit = unit;
        }
    }

    public static final class Event {
        public final long id;
        public final String type;
        public final String description;
        public final String date;
        public final double value;
        public final String unit;

        public Event(long id, String type, String description, String date, double value, String unit) {
            this.id = id;
            this.type = type;
            this.description = description;
            this.date = date;
            this.value = value;
            this.unit = unit;
        }
    }

    public static final class Detail {
        public final long id;
        public final String type;
        public final String description;
        public final String date;
        public final double value;
        public final String unit;
        public final long sensorId;
        @jakarta.json.bind.annotation.JsonbProperty("package")
        public final PackageViews.Ref shippingPackage;
        public final OrderRef order;
        public final ProductRef product;

        public Detail(long id, String type, String description, String date, double value, String unit, long sensorId, PackageViews.Ref shippingPackage, OrderRef order, ProductRef product) {
            this.id = id;
            this.type = type;
            this.description = description;
            this.date = date;
            this.value = value;
            this.unit = unit;
            this.sensorId = sensorId;
            this.shippingPackage = shippingPackage;
            this.order = order;
            this.product = product;
        }
    }
}
