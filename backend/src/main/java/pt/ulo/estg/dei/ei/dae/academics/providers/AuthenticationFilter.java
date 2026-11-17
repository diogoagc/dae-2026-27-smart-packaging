package pt.ulo.estg.dei.ei.dae.academics.providers;

import io.jsonwebtoken.JwtException;
import jakarta.annotation.Priority;
import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.*;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.Principal;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.UserBean;
import pt.ulo.estg.dei.ei.dae.academics.security.*;

@Provider
@Authenticated
@Priority(Priorities.AUTHENTICATION)
public class AuthenticationFilter implements ContainerRequestFilter {
    @Inject private TokenIssuer issuer;
    @EJB private UserBean users;

    private boolean serviceToken(String token, String variable) {
        String expected = System.getenv(variable);
        return expected != null && !expected.isBlank() && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8));
    }
    public void filter(ContainerRequestContext request) {
        String header = request.getHeaderString("Authorization");
        if (header == null || !header.regionMatches(true, 0, "Bearer ", 0, 7))
            throw new NotAuthorizedException("Bearer");
        String token = header.substring(7);
        String username;
        String role;
        if (serviceToken(token, "LOGISTICS_TOKEN")) {
            username = "logistics-service";
            role = "LOGISTICS";
        } else if (serviceToken(token, "SENSOR_TOKEN")) {
            username = "sensor-service";
            role = "SENSOR";
        } else {
            try {
                var claims = issuer.verify(token);
                var user = users.find(claims.getSubject());
                if (user == null || !user.isActive() || !user.getRole().name().equals(claims.get("role"))
                        || user.getTokenVersion() != claims.get("version", Long.class))
                    throw new NotAuthorizedException("Bearer");
                username = user.getUsername();
                role = user.getRole().name();
            } catch (JwtException | IllegalArgumentException e) {
                throw new NotAuthorizedException("Bearer");
            }
        }
        boolean secure = request.getSecurityContext().isSecure();
        request.setSecurityContext(new SecurityContext() {
            public Principal getUserPrincipal() { return () -> username; }
            public boolean isUserInRole(String required) { return role.equals(required); }
            public boolean isSecure() { return secure; }
            public String getAuthenticationScheme() { return "Bearer"; }
        });
    }
}
