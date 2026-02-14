package com.example.demo.Service;

import java.sql.Date;


import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;


import com.example.demo.Entity.User;


import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {
    private final String SECRET = "your-very-secure-secret-key-that-is-at-least-32-chars-long";
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());

    public String generateToken(User user) {
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("role", user.getRole().name())
                .issuedAt(new Date(0))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1 час
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {
        return Jwts
        .parser()
        .verifyWith(key)
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .getSubject();
        
    }
    public String extractRole(String token) {
        return Jwts
        .parser()
        .verifyWith(key)
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .get("role", String.class);
        
    }
}