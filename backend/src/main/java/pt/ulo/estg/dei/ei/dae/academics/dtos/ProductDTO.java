package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;

public class ProductDTO implements Serializable {
    private String code;
    private String name;
    private ProductType type;
    private int quantity;

    private Long id;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ProductDTO() {
    }

    public ProductDTO(String code, String name, ProductType type, int quantity) {
        this.code = code;
        this.name = name;
        this.type = type;
        this.quantity = quantity;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ProductType getType() {
        return type;
    }

    public void setType(ProductType type) {
        this.type = type;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public static ProductDTO from(Product entity) {

        return new ProductDTO(entity.getCode(), entity.getName(), entity.getType(), entity.getQuantity());
    }

    public static List<ProductDTO> from(List<Product> entities) {
        return entities.stream().map(ProductDTO::from).collect(Collectors.toList());
    }
}
