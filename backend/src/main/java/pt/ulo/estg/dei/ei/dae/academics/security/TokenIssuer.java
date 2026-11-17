package pt.ulo.estg.dei.ei.dae.academics.security;

import io.jsonwebtoken.*;
import jakarta.enterprise.context.ApplicationScoped;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import pt.ulo.estg.dei.ei.dae.academics.entities.User;

@ApplicationScoped
public class TokenIssuer {
    private final SecretKey key = Jwts.SIG.HS384.key().build();
    public String issue(User user) {
        Instant now = Instant.now();
        return Jwts.builder().subject(user.getUsername()).claim("role", user.getRole().name())
                .claim("version", user.getTokenVersion()).issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(900))).signWith(key, Jwts.SIG.HS384).compact();
    }
    public Claims verify(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
