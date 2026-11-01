package pt.ulo.estg.dei.ei.dae.academics.exceptions.mappers;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import pt.ulo.estg.dei.ei.dae.academics.dtos.ErrorDTO;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.MyBusinessRuleViolationException;

@Provider
public class MyBusinessRuleViolationExceptionMapper implements ExceptionMapper<MyBusinessRuleViolationException> {
    @Override
    public Response toResponse(MyBusinessRuleViolationException exception) {
        return Response.status(Response.Status.CONFLICT).type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDTO("CONFLICT", exception.getMessage())).build();
    }
}
