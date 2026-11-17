package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.util.List;

public final class PackageViews {
    private PackageViews() {}

    public static final class Ref {
        public final long id;
        public final long number;

        public Ref(long id, long number) {
            this.id = id;
            this.number = number;
        }
    }

    public static final class Brief {
        public final long id;
        public final long number;
        public final String status;
        public final String packagingType;

        public Brief(long id, long number, String status, String packagingType) {
            this.id = id;
            this.number = number;
            this.status = status;
            this.packagingType = packagingType;
        }
    }

    public static final class Summary {
        public final long id;
        public final long number;
        public final String status;
        public final String packagingType;
        public final int sensorCount;
        public final int productCount;

        public Summary(long id, long number, String status, String packagingType, int sensorCount, int productCount) {
            this.id = id;
            this.number = number;
            this.status = status;
            this.packagingType = packagingType;
            this.sensorCount = sensorCount;
            this.productCount = productCount;
        }
    }

    public static final class Detail {
        public final long id;
        public final long number;
        public final long orderId;
        public final String status;
        public final String packagingType;
        public final List<ProductLine> products;
        public final List<SensorViews.Brief> sensors;

        public Detail(long id, long number, long orderId, String status, String packagingType, List<ProductLine> products, List<SensorViews.Brief> sensors) {
            this.id = id;
            this.number = number;
            this.orderId = orderId;
            this.status = status;
            this.packagingType = packagingType;
            this.products = products;
            this.sensors = sensors;
        }
    }

    public static final class Status {
        public final long id;
        public final long number;
        public final String status;
        public final String shipmentDate;
        public final String deliveryDate;

        public Status(long id, long number, String status, String shipmentDate, String deliveryDate) {
            this.id = id;
            this.number = number;
            this.status = status;
            this.shipmentDate = shipmentDate;
            this.deliveryDate = deliveryDate;
        }
    }

    public static final class ProductLine {
        public final long id;
        public final String name;
        public final int quantity;

        public ProductLine(long id, String name, int quantity) {
            this.id = id;
            this.name = name;
            this.quantity = quantity;
        }
    }

    public static final class OrderProduct {
        public final long id;
        public final String name;
        public final int quantity;
        public final long packageId;

        public OrderProduct(long id, String name, int quantity, long packageId) {
            this.id = id;
            this.name = name;
            this.quantity = quantity;
            this.packageId = packageId;
        }
    }

    public static final class Product {
        public final long id;
        public final String name;
        public final int quantity;
        @jakarta.json.bind.annotation.JsonbProperty("package")
        public final Ref shippingPackage;
        public final long orderId;

        public Product(long id, String name, int quantity, Ref shippingPackage, long orderId) {
            this.id = id;
            this.name = name;
            this.quantity = quantity;
            this.shippingPackage = shippingPackage;
            this.orderId = orderId;
        }
    }

    public static final class Location {
        public final long packageId;
        public final double latitude;
        public final double longitude;
        public final String timestamp;

        public Location(long packageId, double latitude, double longitude, String timestamp) {
            this.packageId = packageId;
            this.latitude = latitude;
            this.longitude = longitude;
            this.timestamp = timestamp;
        }
    }
}
