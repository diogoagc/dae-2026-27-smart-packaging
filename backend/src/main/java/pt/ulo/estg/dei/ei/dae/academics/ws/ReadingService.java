package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.TemperatureBean;
import pt.ulo.estg.dei.ei.dae.academics.security.Authenticated;

@Path("readings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class ReadingService {
    @EJB private TemperatureBean bean;
    @Context private SecurityContext security;

    @GET
    @Path("temperature/latest")
    @RolesAllowed({"MANAGER", "ADMIN"})
    public List<SensorViews.Temperature> temperatures() throws Exception {
        return bean.temperatures();
    }

    @GET
    @Path("temperature/mine/latest")
    @RolesAllowed("CUSTOMER")
    public List<SensorViews.Mine> myTemperatures() throws Exception {
        return bean.myTemperatures(security.getUserPrincipal().getName());
    }
}
