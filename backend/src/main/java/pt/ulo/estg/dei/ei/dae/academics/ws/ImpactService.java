package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import pt.ulo.estg.dei.ei.dae.academics.dtos.ImpactDTO;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.ReadingBean;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import java.util.List;

@Path("impacts")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"LOGISTICS", "MANAGER", "CUSTOMER"})
public class ImpactService {
    @EJB
    private ReadingBean readingBean;
    @Context
    private SecurityContext securityContext;

    @GET
    @Path("/")
    public List<ImpactDTO> getImpacts(@QueryParam("orderId") String orderId, @QueryParam("packageNumber") String number,
                                     @QueryParam("from") String from, @QueryParam("to") String to)
            throws MyEntityNotFoundException {
        return ImpactDTO.from(readingBean.findImpacts(securityContext.getUserPrincipal().getName(),
                QueryParameters.optionalId(orderId, "orderId"), QueryParameters.optionalId(number, "packageNumber"),
                QueryParameters.time(from, "from"), QueryParameters.time(to, "to")));
    }
}
