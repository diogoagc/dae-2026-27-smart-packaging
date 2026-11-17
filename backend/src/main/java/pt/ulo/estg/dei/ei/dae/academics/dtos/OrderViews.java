package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.util.List;

public final class OrderViews {
    private OrderViews() {}

    public static final class Customer {
        public final long id;
        public final String name;

        public Customer(long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public static final class Summary {
        public final long id;
        public final Customer customer;
        public final String status;
        public final String shipmentDate;
        public final int packageCount;
        public final long activeSensorCount;

        public Summary(long id, Customer customer, String status, String shipmentDate, int packageCount, long activeSensorCount) {
            this.id = id;
            this.customer = customer;
            this.status = status;
            this.shipmentDate = shipmentDate;
            this.packageCount = packageCount;
            this.activeSensorCount = activeSensorCount;
        }
    }

    public static final class Mine {
        public final long id;
        public final String status;
        public final String shipmentDate;
        public final int packageCount;
        public final long alertCount;

        public Mine(long id, String status, String shipmentDate, int packageCount, long alertCount) {
            this.id = id;
            this.status = status;
            this.shipmentDate = shipmentDate;
            this.packageCount = packageCount;
            this.alertCount = alertCount;
        }
    }

    public static final class Status {
        public final long id;
        public final String status;
        public final String shipmentDate;
        public final int packageCount;

        public Status(long id, String status, String shipmentDate, int packageCount) {
            this.id = id;
            this.status = status;
            this.shipmentDate = shipmentDate;
            this.packageCount = packageCount;
        }
    }

    public static final class Detail {
        public final long id;
        public final Customer customer;
        public final String status;
        public final String shipmentDate;
        public final int packageCount;
        public final List<PackageViews.Brief> packages;

        public Detail(long id, Customer customer, String status, String shipmentDate, int packageCount, List<PackageViews.Brief> packages) {
            this.id = id;
            this.customer = customer;
            this.status = status;
            this.shipmentDate = shipmentDate;
            this.packageCount = packageCount;
            this.packages = packages;
        }
    }

    public static final class History {
        public final long id;
        public final String action;
        public final String date;
        public final String details;

        public History(long id, String action, String date, String details) {
            this.id = id;
            this.action = action;
            this.date = date;
            this.details = details;
        }
    }
}
