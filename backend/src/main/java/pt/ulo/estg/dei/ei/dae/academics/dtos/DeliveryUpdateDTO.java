package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.io.Serializable;

public class DeliveryUpdateDTO implements Serializable {
    private String status;

    public DeliveryUpdateDTO() {
    }

    public DeliveryUpdateDTO(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


}
