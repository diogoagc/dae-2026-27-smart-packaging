package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.LogisticsBean;
import pt.ulo.estg.dei.ei.dae.academics.security.Authenticated;

@Path("integration/logistics")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class LogisticsService {
    @EJB private LogisticsBean bean;

    @POST
    @Path("orders")
    @RolesAllowed("LOGISTICS")
    public Response register(@NotNull @Valid Requests.Order body) throws Exception {
        return Response.status(Response.Status.CREATED).entity(bean.register(body)).build();
    }

    @POST
    @Path("orders/{id}/packages")
    @RolesAllowed("LOGISTICS")
    public Response add(@PathParam("id") long id, @NotNull @Valid Requests.Packages body) throws Exception {
        return Response.status(Response.Status.CREATED).entity(bean.add(id, body)).build();
    }

    @PATCH
    @Path("orders/{id}/status")
    @RolesAllowed("LOGISTICS")
    public LogisticsViews.Status dispatch(@PathParam("id") long id, @NotNull @Valid Requests.Status body) throws Exception {
        return bean.dispatch(id, body);
    }

    @PATCH
    @Path("packages/{id}/delivery")
    @RolesAllowed("LOGISTICS")
    public LogisticsViews.PackageDelivery deliverPackage(@PathParam("id") long id, @NotNull @Valid Requests.Delivery body) throws Exception {
        return bean.deliverPackage(id, body);
    }

    @PATCH
    @Path("orders/{id}/delivery")
    @RolesAllowed("LOGISTICS")
    public LogisticsViews.Delivery deliverOrder(@PathParam("id") long id) throws Exception {
        return bean.deliverOrder(id);
    }
}
