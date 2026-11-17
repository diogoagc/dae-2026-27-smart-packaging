package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.ProductQueryBean;
import pt.ulo.estg.dei.ei.dae.academics.security.Authenticated;

@Path("products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class ProductService {
    @EJB private ProductQueryBean bean;
    @Context private SecurityContext security;

    @GET
    @Path("{id}")
    @RolesAllowed({"MANAGER", "ADMIN", "CUSTOMER"})
    public PackageViews.Product product(@PathParam("id") long id) throws Exception {
        return bean.product(id, security.getUserPrincipal().getName());
    }
}
