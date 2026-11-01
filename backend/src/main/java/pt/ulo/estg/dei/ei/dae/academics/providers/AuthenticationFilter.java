package pt.ulo.estg.dei.ei.dae.academics.providers;

import jakarta.annotation.Priority;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;
import pt.ulo.estg.dei.ei.dae.academics.dtos.ErrorDTO;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.UserBean;
import pt.ulo.estg.dei.ei.dae.academics.entities.User;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Arrays;
import java.util.Base64;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthenticationFilter implements ContainerRequestFilter {
    @EJB
    private UserBean userBean;
    @Context
    private ResourceInfo resourceInfo;

    @Override
    public void filter(ContainerRequestContext request) {
        String authorization = request.getHeaderString("Authorization");
        User user = null;
        if (authorization != null && authorization.length() <= 4096
                && authorization.regionMatches(true, 0, "Basic ", 0, 6)) {
            try {
                String credentials = new String(Base64.getDecoder().decode(authorization.substring(6).trim()),
                        StandardCharsets.UTF_8);
                int separator = credentials.indexOf(':');
                if (separator > 0) {
                    user = userBean.authenticate(credentials.substring(0, separator), credentials.substring(separator + 1));
                }
            } catch (IllegalArgumentException ignored) {
                // Malformed Base64 is an authentication failure, not an internal error.
            }
        }
        if (user == null) {
            request.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .header("WWW-Authenticate", "Basic realm=\"Monitoring API\", charset=\"UTF-8\"")
                    .type(MediaType.APPLICATION_JSON).entity(new ErrorDTO("UNAUTHORIZED", "Valid credentials are required"))
                    .build());
            return;
        }
        final User authenticated = user;
        final boolean secure = request.getSecurityContext().isSecure();
        request.setSecurityContext(new SecurityContext() {
            @Override
            public Principal getUserPrincipal() { return authenticated::getUsername; }
            @Override
            public boolean isUserInRole(String role) { return authenticated.getRole().name().equals(role); }
            @Override
            public boolean isSecure() { return secure; }
            @Override
            public String getAuthenticationScheme() { return SecurityContext.BASIC_AUTH; }
        });
        RolesAllowed allowed = resourceInfo.getResourceMethod().getAnnotation(RolesAllowed.class);
        if (allowed == null) allowed = resourceInfo.getResourceClass().getAnnotation(RolesAllowed.class);
        if (allowed == null || Arrays.stream(allowed.value()).noneMatch(request.getSecurityContext()::isUserInRole)) {
            request.abortWith(Response.status(Response.Status.FORBIDDEN).type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorDTO("FORBIDDEN", "This role is not allowed to perform this operation")).build());
        }
    }
}
