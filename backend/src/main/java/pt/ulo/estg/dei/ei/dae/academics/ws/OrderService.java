package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.OrderQueryBean;
import pt.ulo.estg.dei.ei.dae.academics.security.Authenticated;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.LogisticsBean;

@Path("orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class OrderService {
    @EJB private OrderQueryBean bean;
    @EJB private LogisticsBean logistics;
    @Context private SecurityContext security;

    @GET
    @RolesAllowed({"MANAGER", "ADMIN"})
    public List<OrderViews.Summary> orders() throws Exception {
        return bean.orders();
    }

    @GET
    @Path("{id}")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public OrderViews.Detail detail(@PathParam("id") long id) throws Exception {
        return bean.detail(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("mine")
    @RolesAllowed("CUSTOMER")
    public List<OrderViews.Mine> mine() throws Exception {
        return bean.mine(security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/status")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public OrderViews.Status status(@PathParam("id") long id) throws Exception {
        return bean.status(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/history")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public List<OrderViews.History> orderHistory(@PathParam("id") long id) throws Exception {
        return bean.orderHistory(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/packages")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public List<PackageViews.Summary> packages(@PathParam("id") long id) throws Exception {
        return bean.packages(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/products")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public List<PackageViews.OrderProduct> products(@PathParam("id") long id) throws Exception {
        return bean.products(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/alerts")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public List<AlertViews.OrderAlert> orderAlerts(@PathParam("id") long id) throws Exception {
        return bean.orderAlerts(id, security.getUserPrincipal().getName());
    }

    @POST
    @RolesAllowed("CUSTOMER")
    public Response create(@NotNull @Valid Requests.CustomerOrder body) throws Exception {
        return Response.status(Response.Status.CREATED)
                .entity(logistics.registerForCustomer(
                        body, security.getUserPrincipal().getName()))
                .build();
    }
}
