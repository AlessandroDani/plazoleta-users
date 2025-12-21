package com.pragma.powerup.infrastructure.out.jpa.security.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Component
public class JwtUtil {

    private final Algorithm algorithm;
    private final long expirationMillis;

    public JwtUtil(@Value("${jwt.secret}") String jwtSecret,
                   @Value("${jwt.expiration-days:15}") int  expirationDays) {
        this.algorithm = Algorithm.HMAC256(jwtSecret);
        this.expirationMillis = TimeUnit.DAYS.toMillis(expirationDays);
    }


    public String create(String username, Long userId, String role) {
        return JWT.create()
                .withClaim("id", userId)
                .withClaim("role", role)
                .withSubject(username)
                .withIssuer("pragma")
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + expirationMillis))
                .sign(algorithm);
    }

    public boolean isValid(String jwt) {
        try {
            JWT.require(algorithm).build().verify(jwt);
            return true;
        } catch (JWTVerificationException e) {
            return false;
        }
    }

    public String getUsername(String jwt) {
        return JWT.require(algorithm).build().verify(jwt).getSubject();
    }
}
