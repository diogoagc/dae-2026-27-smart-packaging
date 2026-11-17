package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.PackageQueryBean;
import pt.ulo.estg.dei.ei.dae.academics.security.Authenticated;

@Path("packages")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class PackageService {
    @EJB private PackageQueryBean bean;
    @Context private SecurityContext security;

    @GET
    @Path("{id}")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public PackageViews.Detail packageDetail(@PathParam("id") long id) throws Exception {
        return bean.packageDetail(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/status")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public PackageViews.Status packageStatus(@PathParam("id") long id) throws Exception {
        return bean.packageStatus(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/history")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public List<OrderViews.History> packageHistory(@PathParam("id") long id) throws Exception {
        return bean.packageHistory(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/sensors")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public List<SensorViews.Brief> packageSensors(@PathParam("id") long id) throws Exception {
        return bean.packageSensors(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/readings")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public List<SensorViews.Latest> packageReadings(@PathParam("id") long id) throws Exception {
        return bean.packageReadings(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/location")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public PackageViews.Location location(@PathParam("id") long id) throws Exception {
        return bean.location(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/events")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public List<AlertViews.Event> events(@PathParam("id") long id) throws Exception {
        return bean.events(id, security.getUserPrincipal().getName());
    }
}
