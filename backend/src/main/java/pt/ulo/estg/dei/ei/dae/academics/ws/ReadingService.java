package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.ReadingBean;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import java.util.List;
import java.util.stream.Collectors;

@Path("readings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReadingService {
    @EJB
    private ReadingBean readingBean;
    @Context
    private SecurityContext securityContext;

    @POST
    @Path("/")
    @RolesAllowed("SENSOR")
    public Response receiveReading(ReadingInputDTO dto) throws MyEntityNotFoundException {
        if (dto == null) throw new IllegalArgumentException("The request body is required");
        var reading = readingBean.receive(QueryParameters.sensorId(dto.getSensorId()), dto.getValue());
        if (reading == null) {
            return Response.ok(new IgnoredReadingDTO(dto.getSensorId(), false, "INACTIVE_SENSOR")).build();
        }
        return Response.status(Response.Status.CREATED).entity(ReadingDTO.from(reading)).build();
    }

    @GET
    @Path("latest")
    @RolesAllowed({"LOGISTICS", "MANAGER", "CUSTOMER"})
    public List<LatestReadingDTO> getLatestReadings(@QueryParam("type") String type,
                                                  @QueryParam("orderId") String orderId,
                                                  @QueryParam("packageNumber") String number)
            throws MyEntityNotFoundException {
        return readingBean.findLatest(securityContext.getUserPrincipal().getName(), QueryParameters.type(type),
                        QueryParameters.optionalId(orderId, "orderId"), QueryParameters.optionalId(number, "packageNumber"))
                .entrySet().stream().map(entry -> LatestReadingDTO.from(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }
}
