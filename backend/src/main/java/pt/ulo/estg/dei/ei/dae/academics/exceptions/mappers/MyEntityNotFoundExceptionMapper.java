package pt.ulo.estg.dei.ei.dae.academics.exceptions.mappers;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import pt.ulo.estg.dei.ei.dae.academics.dtos.ErrorDTO;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.MyEntityNotFoundException;

@Provider
public class MyEntityNotFoundExceptionMapper implements ExceptionMapper<MyEntityNotFoundException> {
    @Override
    public Response toResponse(MyEntityNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND).type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDTO("NOT_FOUND", exception.getMessage())).build();
    }
}
