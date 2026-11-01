package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ws.rs.ForbiddenException;
import pt.ulo.estg.dei.ei.dae.academics.entities.CustomerOrder;
import pt.ulo.estg.dei.ei.dae.academics.entities.UserRole;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;

@Stateless
public class AccessBean {
    @EJB
    private UserBean userBean;

    public Long customerIdFor(String username) {
        var user = userBean.find(username);
        if (user == null || user.getRole() == UserRole.SENSOR) {
            throw new ForbiddenException("This account cannot read monitoring data");
        }
        if (user.getRole() == UserRole.CUSTOMER && user.getCustomerId() == null) {
            throw new ForbiddenException("Customer identity is missing");
        }
        return user.getRole() == UserRole.CUSTOMER ? user.getCustomerId() : null;
    }

    public void checkOrder(CustomerOrder order, String username) throws MyEntityNotFoundException {
        Long customerId = customerIdFor(username);
        if (order == null || (customerId != null && order.getCustomer().getId() != customerId)) {
            // Do not reveal whether another customer's order exists.
            throw new MyEntityNotFoundException("Order not found");
        }
    }
}
