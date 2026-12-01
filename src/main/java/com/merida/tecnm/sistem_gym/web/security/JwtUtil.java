package com.merida.tecnm.sistem_gym.web.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
    private static final String ISSUER = "sistem-gym";
    private final SecretKey key;
    private final long expirationSeconds;

    public JwtUtil(@Value("${security.jwt.secret}") String secret,
                   @Value("${security.jwt.expiration-seconds:3600}") long expirationSeconds) {
        key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        if (expirationSeconds <= 0) {
            throw new IllegalArgumentException("La duración del JWT debe ser positiva");
        }
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(UserDetails user) {
        Instant now = Instant.now();
        return Jwts.builder().issuer(ISSUER).subject(user.getUsername())
                .issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(expirationSeconds)))
                .signWith(key, Jwts.SIG.HS256).compact();
    }

    public String getUsername(String token) {
        return Jwts.parser().verifyWith(key).requireIssuer(ISSUER).build()
                .parseSignedClaims(token).getPayload().getSubject();
    }

    public long getExpirationSeconds() { return expirationSeconds; }
}
