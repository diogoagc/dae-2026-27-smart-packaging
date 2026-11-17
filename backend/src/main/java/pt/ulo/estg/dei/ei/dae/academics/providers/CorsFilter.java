package pt.ulo.estg.dei.ei.dae.academics.providers;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import pt.ulo.estg.dei.ei.dae.academics.dtos.ErrorDTO;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Provider
@PreMatching
@Priority(Priorities.AUTHENTICATION - 10)
public class CorsFilter implements ContainerRequestFilter, ContainerResponseFilter {
    private static final Set<String> ALLOWED_ORIGINS = Arrays.stream(
            System.getenv().getOrDefault("FRONTEND_ORIGINS", "http://localhost:3000,http://127.0.0.1:3000,http://localhost:5173")
                    .split(",")).map(String::trim).collect(Collectors.toSet());

    @Override
    public void filter(ContainerRequestContext request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            String origin = request.getHeaderString("Origin");
            if (origin != null && !ALLOWED_ORIGINS.contains(origin)) {
                request.abortWith(Response.status(Response.Status.FORBIDDEN).type(MediaType.APPLICATION_JSON)
                        .entity(new ErrorDTO("FORBIDDEN", "Origin not allowed")).build());
            } else {
                request.abortWith(Response.noContent().build());
            }
        }
    }

    @Override
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        response.getHeaders().putSingle("Cache-Control", "no-store");
        String origin = request.getHeaderString("Origin");
        if (origin != null && ALLOWED_ORIGINS.contains(origin)) {
            response.getHeaders().putSingle("Access-Control-Allow-Origin", origin);
            response.getHeaders().putSingle("Access-Control-Allow-Credentials", "true");
            response.getHeaders().putSingle("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, OPTIONS");
            response.getHeaders().putSingle("Access-Control-Allow-Headers", "Content-Type, Authorization");
            response.getHeaders().putSingle("Access-Control-Expose-Headers", "Location");
            response.getHeaders().putSingle("Access-Control-Max-Age", "3600");
            response.getHeaders().add("Vary", "Origin");
        }
    }
}
