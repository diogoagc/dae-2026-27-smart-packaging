package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;
import pt.ulo.estg.dei.ei.dae.academics.entities.SensorType;

public class SensorRegistrationDTO implements Serializable {
    private String id;
    private SensorType type;
    private String productCode;

    public SensorRegistrationDTO() {
    }

    public SensorRegistrationDTO(String id, SensorType type, String productCode) {
        this.id = id;
        this.type = type;
        this.productCode = productCode;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public SensorType getType() {
        return type;
    }

    public void setType(SensorType type) {
        this.type = type;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }


}
