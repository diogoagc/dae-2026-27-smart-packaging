package pt.ulo.estg.dei.ei.dae.academics.providers;

import jakarta.annotation.Priority;
import jakarta.json.*;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.ext.MessageBodyReader;
import jakarta.ws.rs.ext.Provider;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.Set;

@Provider
@Consumes(MediaType.APPLICATION_JSON)
@Priority(3900)
public class StrictJsonBodyReader implements MessageBodyReader<Object> {
    private static final Set<Class<?>> REQUEST_TYPES = Set.of(
            OrderCreateDTO.class, PackageCreateDTO.class, DeliveryUpdateDTO.class, ReadingInputDTO.class);

    @Override
    public boolean isReadable(Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType) {
        return REQUEST_TYPES.contains(type);
    }

    @Override
    public Object readFrom(Class<Object> type, Type genericType, Annotation[] annotations,
                           MediaType mediaType, MultivaluedMap<String, String> headers, InputStream stream) {
        try (var reader = Json.createReader(stream); var jsonb = JsonbBuilder.create()) {
            JsonValue value = reader.readValue();
            if (!(value instanceof JsonObject object)) {
                throw new IllegalArgumentException("The request body must be a JSON object");
            }
            if (type.equals(OrderCreateDTO.class)) {
                keys(object, Set.of("id", "customer", "packages"), Set.of("id", "customer", "packages"));
                positive(object, "id", Long.MAX_VALUE);
                var customer = object(object, "customer");
                keys(customer, Set.of("id", "name"), Set.of("id", "name"));
                positive(customer, "id", Long.MAX_VALUE);
                text(customer, "name", 120, false);
                for (var item : array(object, "packages")) packageBody(asObject(item));
            } else if (type.equals(PackageCreateDTO.class)) {
                packageBody(object);
            } else if (type.equals(DeliveryUpdateDTO.class)) {
                keys(object, Set.of("status"), Set.of("status"));
                if (!"DELIVERED".equals(text(object, "status", 20, false))) {
                    throw new IllegalArgumentException("Only DELIVERED is supported");
                }
            } else {
                keys(object, Set.of("sensorId", "value"), Set.of("sensorId", "value"));
                text(object, "sensorId", 64, true);
                JsonValue reading = object.get("value");
                if (reading instanceof JsonNumber number) {
                    if (!Double.isFinite(number.doubleValue())) {
                        throw new IllegalArgumentException("value must be finite");
                    }
                } else {
                    var position = asObject(reading);
                    keys(position, Set.of("latitude", "longitude"), Set.of("latitude", "longitude"));
                    coordinate(position, "latitude", -90, 90);
                    coordinate(position, "longitude", -180, 180);
                }
            }
            return jsonb.fromJson(object.toString(), type);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(e.getMessage());
        } catch (Exception e) {
            throw new BadRequestException("The body is not valid JSON for this operation");
        }
    }

    private void packageBody(JsonObject object) {
        keys(object, Set.of("number", "warehouseId", "packagingType", "products", "sensors"),
                Set.of("number", "warehouseId", "packagingType", "products", "sensors"));
        positive(object, "number", Long.MAX_VALUE);
        positive(object, "warehouseId", Long.MAX_VALUE);
        enumValue(object, "packagingType", PackagingType.class);
        for (var value : array(object, "products")) {
            var product = asObject(value);
            keys(product, Set.of("code", "name", "type", "quantity"), Set.of("code", "name", "type", "quantity"));
            text(product, "code", 64, true);
            text(product, "name", 160, false);
            enumValue(product, "type", ProductType.class);
            positive(product, "quantity", Integer.MAX_VALUE);
        }
        for (var value : array(object, "sensors")) {
            var sensor = asObject(value);
            keys(sensor, Set.of("id", "type", "productCode"), Set.of("id", "type"));
            text(sensor, "id", 64, true);
            enumValue(sensor, "type", SensorType.class);
            if (sensor.containsKey("productCode") && !sensor.isNull("productCode")) {
                text(sensor, "productCode", 64, true);
            }
        }
    }

    private void keys(JsonObject object, Set<String> allowed, Set<String> required) {
        for (var name : object.keySet()) {
            if (!allowed.contains(name)) throw new IllegalArgumentException("Unknown property: " + name);
        }
        for (var name : required) {
            if (!object.containsKey(name) || object.isNull(name)) {
                throw new IllegalArgumentException("Missing required property: " + name);
            }
        }
    }

    private JsonObject asObject(JsonValue value) {
        if (!(value instanceof JsonObject object)) throw new IllegalArgumentException("Expected a JSON object");
        return object;
    }

    private JsonObject object(JsonObject parent, String name) {
        return asObject(parent.get(name));
    }

    private JsonArray array(JsonObject parent, String name) {
        if (!(parent.get(name) instanceof JsonArray array) || array.isEmpty()) {
            throw new IllegalArgumentException(name + " must be a non-empty array");
        }
        return array;
    }

    private String text(JsonObject object, String name, int maximum, boolean identifier) {
        if (!(object.get(name) instanceof JsonString string)) {
            throw new IllegalArgumentException(name + " must be a string");
        }
        String value = string.getString();
        if (value.isBlank() || value.length() > maximum
                || (identifier && !value.matches("[A-Za-z0-9][A-Za-z0-9._-]*"))) {
            throw new IllegalArgumentException("Invalid " + name);
        }
        return value;
    }

    private void positive(JsonObject object, String name, long maximum) {
        try {
            if (!(object.get(name) instanceof JsonNumber number)
                    || number.longValueExact() < 1 || number.longValueExact() > maximum) {
                throw new IllegalArgumentException(name + " must be a positive integer within range");
            }
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(name + " must be a positive integer within range");
        }
    }

    private void coordinate(JsonObject object, String name, double minimum, double maximum) {
        if (!(object.get(name) instanceof JsonNumber number) || !Double.isFinite(number.doubleValue())
                || number.doubleValue() < minimum || number.doubleValue() > maximum) {
            throw new IllegalArgumentException("Invalid GPS " + name);
        }
    }

    private <E extends Enum<E>> void enumValue(JsonObject object, String name, Class<E> type) {
        try {
            Enum.valueOf(type, text(object, name, 40, false));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported " + name);
        }
    }
}
