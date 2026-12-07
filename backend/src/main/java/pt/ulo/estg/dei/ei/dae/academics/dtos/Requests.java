package pt.ulo.estg.dei.ei.dae.academics.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import jakarta.json.JsonValue;

public final class Requests {
    private Requests() {}

    public static class Login {
        @NotBlank public String username;
        @NotBlank public String password;
    }
    public static class Password {
        @NotBlank public String currentPassword;
        @NotBlank public String newPassword;
    }
    public static class Edit {
        @NotBlank @Size(max=120) public String name;
        @Email @NotBlank @Size(max=254) public String email;
    }
    public static class User extends Edit {
        @NotBlank @Size(max=64) public String username;
        @NotBlank public String password;
        @NotBlank public String role;
    }
    public static class Role { @NotBlank public String role; }
    public static class Active { @NotNull public Boolean active; }
    public static class Status { @NotBlank public String status; }
    public static class Delivery { @NotNull public java.time.LocalDateTime deliveryDate; }
    public static class Reading {
        @NotBlank public String identifier;
        @NotNull public JsonValue value;
    }
    public static class Customer {
        @Positive public long id;
        @NotBlank @Size(max=120) public String name;
    }
    public static class Product {
        @Positive public long id;
        @NotBlank @Size(max=160) public String name;
        @Positive public int quantity;
    }
    public static class Sensor {
        @NotBlank @Size(max=64) public String identifier;
        @Pattern(regexp="TEMPERATURE|PRESSURE|ACCELERATION|GPS") @NotNull public String type;
    }
    public static class Parcel {
        @Positive public long number;
        @NotBlank public String packagingType;
        @NotEmpty public List<@NotNull @Valid Product> products;
        @NotEmpty public List<@NotNull @Valid Sensor> sensors;
    }
    public static class Packages { @NotEmpty public List<@NotNull @Valid Parcel> packages; }
    public static class CustomerOrder extends Packages { }
    public static class Order extends Packages {
        @Positive public long id;
        @Valid @NotNull public Customer customer;
    }
}
