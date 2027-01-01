package com.bolsin.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class TokenService {

    private static final String ISSUER = "bolsin";
    private static final Duration VALIDADE = Duration.ofHours(24);

    private final Algorithm algorithm;

    public TokenService(@Value("${jwt.secret}") String secret) {
        if (secret.length() < 32) {
            throw new IllegalStateException("JWT_SECRET precisa ter pelo menos 32 caracteres.");
        }
        this.algorithm = Algorithm.HMAC256(secret);
    }

    public String gerar(Long userId) {
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(userId.toString())
                .withExpiresAt(Instant.now().plus(VALIDADE))
                .sign(algorithm);
    }

    /** Lança JWTVerificationException se o token for inválido ou estiver expirado. */
    public Long validar(String token) {
        return Long.valueOf(JWT.require(algorithm).withIssuer(ISSUER).build().verify(token).getSubject());
    }
}
