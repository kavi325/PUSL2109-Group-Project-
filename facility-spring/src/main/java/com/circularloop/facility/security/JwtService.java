package com.circularloop.facility.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey key;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.base64:false}") boolean base64) {
        byte[] bytes = base64 ? Decoders.BASE64.decode(secret) : secret.getBytes(StandardCharsets.UTF_8);
        this.key = Keys.hmacShaKeyFor(bytes);
    }

    /** Checks the signature and reads who the user is. Throws if the token is bad or expired. */
    public AuthUser parse(String token) {
        Claims c = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        Object id = c.get("id");
        if (id == null) id = c.get("userId");
        if (id == null) id = c.get("_id");
        if (id == null) id = c.getSubject();
        Object role = c.get("role");
        return new AuthUser(String.valueOf(id), role == null ? "public" : role.toString().toLowerCase());
    }

    /** Only used for testing (/dev/token). */
    public String create(String id, String role) {
        return Jwts.builder()
                .claim("id", id)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 7L * 24 * 3600 * 1000))
                .signWith(key)
                .compact();
    }
}
