package pt.ulo.estg.dei.ei.dae.academics.security;

import jakarta.annotation.Priority;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.Provider;
import java.util.Arrays;

@Provider
@Authenticated
@Priority(Priorities.AUTHORIZATION)
public class AuthorizationFilter implements ContainerRequestFilter {
    @Context private ResourceInfo resource;
    public void filter(ContainerRequestContext request) {
        var roles = resource.getResourceMethod().getAnnotation(RolesAllowed.class);
        if (roles == null) roles = resource.getResourceClass().getAnnotation(RolesAllowed.class);
        if (roles == null || Arrays.stream(roles.value()).noneMatch(request.getSecurityContext()::isUserInRole))
            throw new ForbiddenException();
    }
}
