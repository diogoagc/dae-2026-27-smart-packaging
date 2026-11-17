package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.SensorQueryBean;
import pt.ulo.estg.dei.ei.dae.academics.security.Authenticated;

@Path("sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class SensorService {
    @EJB private SensorQueryBean bean;
    @Context private SecurityContext security;

    @GET
    @RolesAllowed({"MANAGER", "ADMIN"})
    public List<SensorViews.Summary> sensors() throws Exception {
        return bean.sensors();
    }

    @GET
    @Path("{id}")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public SensorViews.Detail sensorDetail(@PathParam("id") long id) throws Exception {
        return bean.sensorDetail(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("active")
    @RolesAllowed({"MANAGER", "ADMIN"})
    public List<SensorViews.Brief> active() throws Exception {
        return bean.active();
    }

    @GET
    @Path("{id}/latest-reading")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public SensorViews.Latest latestReading(@PathParam("id") long id) throws Exception {
        return bean.latestReading(id, security.getUserPrincipal().getName());
    }

    @POST
    @Path("{id}/readings")
    @RolesAllowed("SENSOR")
    public Response receive(@PathParam("id") long id, @NotNull @Valid Requests.Reading body) throws Exception {
        var reading = bean.receive(id, body);
        return reading == null ? Response.noContent().build() : Response.status(201).entity(reading).build();
    }

    @GET
    @Path("{id}/readings")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public List<SensorViews.Reading> readings(@PathParam("id") long id) throws Exception {
        return bean.readings(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}/readings/acceleration")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public List<SensorViews.Acceleration> acceleration(@PathParam("id") long id) throws Exception {
        return bean.acceleration(id, security.getUserPrincipal().getName());
    }
}
