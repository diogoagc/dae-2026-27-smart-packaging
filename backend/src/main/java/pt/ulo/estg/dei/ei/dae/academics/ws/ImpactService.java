package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.AlertBean;
import pt.ulo.estg.dei.ei.dae.academics.security.Authenticated;

@Path("alerts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class ImpactService {
    @EJB private AlertBean bean;
    @Context private SecurityContext security;

    @GET
    @RolesAllowed({"MANAGER", "ADMIN"})
    public List<AlertViews.Summary> alerts() throws Exception {
        return bean.alerts(security.getUserPrincipal().getName());
    }

    @GET
    @Path("{id}")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public AlertViews.Detail alert(@PathParam("id") long id) throws Exception {
        return bean.alert(id, security.getUserPrincipal().getName());
    }

    @GET
    @Path("mine")
    @RolesAllowed("CUSTOMER")
    public List<AlertViews.Mine> myAlerts() throws Exception {
        return bean.myAlerts(security.getUserPrincipal().getName());
    }
}
