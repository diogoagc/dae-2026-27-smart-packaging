package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.AccountBean;
import pt.ulo.estg.dei.ei.dae.academics.security.Authenticated;

@Path("users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class UserService {
    @EJB private AccountBean bean;

    @GET
    @RolesAllowed("ADMIN")
    public List<AccountViews.Profile> list() throws Exception {
        return bean.list();
    }

    @POST
    @RolesAllowed("ADMIN")
    public Response create(@NotNull @Valid Requests.User body) throws Exception {
        return Response.status(Response.Status.CREATED).entity(bean.create(body)).build();
    }

    @PUT
    @Path("{id}/role")
    @RolesAllowed("ADMIN")
    public AccountViews.Role role(@PathParam("id") long id, @NotNull @Valid Requests.Role body) throws Exception {
        return bean.role(id, body);
    }

    @PATCH
    @Path("{id}/status")
    @RolesAllowed("ADMIN")
    public AccountViews.Status status(@PathParam("id") long id, @NotNull @Valid Requests.Active body) throws Exception {
        return bean.status(id, body);
    }

    @PUT
    @Path("{id}")
    @RolesAllowed("ADMIN")
    public AccountViews.Edited edit(@PathParam("id") long id, @NotNull @Valid Requests.Edit body) throws Exception {
        return bean.edit(id, body);
    }

    @GET
    @Path("{id}/history")
    @RolesAllowed("ADMIN")
    public List<OrderViews.History> history(@PathParam("id") long id) throws Exception {
        return bean.history(id);
    }
}
