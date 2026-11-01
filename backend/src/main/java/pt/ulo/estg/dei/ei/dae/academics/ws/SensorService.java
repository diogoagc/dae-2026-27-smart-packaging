package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.SensorBean;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.ReadingBean;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;
import java.util.List;

@Path("sensors")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"LOGISTICS", "MANAGER", "CUSTOMER"})
public class SensorService {
    @EJB
    private SensorBean sensorBean;
    @EJB
    private ReadingBean readingBean;
    @Context
    private SecurityContext securityContext;

    @GET
    @Path("/")
    public List<SensorDTO> getAllSensors(@QueryParam("type") String type, @QueryParam("active") String active,
                                       @QueryParam("orderId") String orderId, @QueryParam("packageNumber") String number)
            throws MyEntityNotFoundException {
        return SensorDTO.from(sensorBean.findAll(securityContext.getUserPrincipal().getName(),
                QueryParameters.type(type), QueryParameters.active(active),
                QueryParameters.optionalId(orderId, "orderId"), QueryParameters.optionalId(number, "packageNumber")));
    }

    @GET
    @Path("{sensorId}")
    public SensorDTO getSensor(@PathParam("sensorId") String id) throws MyEntityNotFoundException {
        return SensorDTO.from(sensorBean.find(QueryParameters.sensorId(id), securityContext.getUserPrincipal().getName()));
    }

    @GET
    @Path("{sensorId}/readings")
    public List<ReadingDTO> getReadings(@PathParam("sensorId") String id,
                                       @QueryParam("from") String from, @QueryParam("to") String to)
            throws MyEntityNotFoundException {
        return ReadingDTO.from(readingBean.findHistory(QueryParameters.sensorId(id), securityContext.getUserPrincipal().getName(),
                QueryParameters.time(from, "from"), QueryParameters.time(to, "to")));
    }
}
