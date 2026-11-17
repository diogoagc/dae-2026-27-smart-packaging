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

@Path("auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthService {
    @EJB private AccountBean bean;
    @Context private SecurityContext security;

    @POST
    @Path("login")
    public AccountViews.Login login(@NotNull @Valid Requests.Login body) throws Exception {
        return bean.login(body);
    }

    @GET
    @Path("me")
    @Authenticated
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public AccountViews.Profile me() throws Exception {
        return bean.me(security.getUserPrincipal().getName());
    }

    @PUT
    @Path("password")
    @Authenticated
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public Response password(@NotNull @Valid Requests.Password body) throws Exception {
        bean.password(security.getUserPrincipal().getName(), body);
        return Response.ok(new AccountViews.Message("Password changed successfully")).build();
    }

    @POST
    @Path("logout")
    @Authenticated
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public Response logout() throws Exception {
        bean.logout(security.getUserPrincipal().getName());
        return Response.ok(new AccountViews.Message("Logout completed successfully")).build();
    }
}
