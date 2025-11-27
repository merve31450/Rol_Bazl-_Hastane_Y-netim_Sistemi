package com.backend.hastane.util;

import com.backend.hastane.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtil {

    // ⭐ Gizli key’i doğrudan burada tanımlıyoruz (min 32 karakter!)
    private final String secret = "mySuperSecretJwtKeyThatIsLongEnough123!";
    private Key key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateToken(User user) {
        long now = System.currentTimeMillis();
        long expiry = now + (1000 * 60 * 60 * 24); // 1 gün

        return Jwts.builder()
                .setSubject(user.getEmail())
                .addClaims(Map.of(
                        "id", user.getId(),
                        "role", user.getRole().name(),
                        "name", user.getFirstName() + " " + user.getLastName()
                ))
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(expiry))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token, User user) {
        String email = extractClaims(token).getSubject();
        return email.equals(user.getEmail()) && !isExpired(token);
    }

    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean isExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }
}
