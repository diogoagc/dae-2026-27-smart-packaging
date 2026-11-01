package pt.ulo.estg.dei.ei.dae.academics.exceptions.mappers;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import pt.ulo.estg.dei.ei.dae.academics.dtos.ErrorDTO;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class ThrowableMapper implements ExceptionMapper<Throwable> {
    private static final Logger logger = Logger.getLogger(ThrowableMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {
        if (pt.ulo.estg.dei.ei.dae.academics.ejbs.PackageBean.isUniqueViolation(exception)) {
            return Response.status(409).type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorDTO("CONFLICT", "A requested identifier is already registered")).build();
        }
        // EJB boundaries can wrap validation or persistence exceptions.
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof MyEntityNotFoundException e) return new MyEntityNotFoundExceptionMapper().toResponse(e);
            if (cause instanceof MyEntityExistsException e) return new MyEntityExistsExceptionMapper().toResponse(e);
            if (cause instanceof MyBusinessRuleViolationException e) return new MyBusinessRuleViolationExceptionMapper().toResponse(e);
            if (cause instanceof MyConstraintViolationException e) return new MyConstraintViolationExceptionMapper().toResponse(e);
            if (cause instanceof IllegalArgumentException e) return new IllegalArgumentExceptionMapper().toResponse(e);
            if (cause instanceof WebApplicationException e) return new WebApplicationExceptionMapper().toResponse(e);
            if (cause instanceof ConstraintViolationException) {
                return Response.status(400).type(MediaType.APPLICATION_JSON)
                        .entity(new ErrorDTO("BAD_REQUEST", "Request data violates a validation constraint")).build();
            }
        }
        logger.log(Level.SEVERE, "Unexpected API error", exception);
        return Response.serverError().type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDTO("INTERNAL_ERROR", "An internal error occurred")).build();
    }
}
