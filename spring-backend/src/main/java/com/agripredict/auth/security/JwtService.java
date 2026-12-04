package com.agripredict.auth.security;

import com.agripredict.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;

@Service
public class JwtService {

    static final String ISSUER = "sait-pyo-phaw";
    private static final int MIN_KEY_BYTES = 32;

    private final SecretKey signingKey;
    private final Duration expiration;
    private final Clock clock;

    @Autowired
    public JwtService(
            @Value("${agripredict.jwt.secret}") String base64Secret,
            @Value("${agripredict.jwt.expiration-minutes}") long expirationMinutes) {
        this(base64Secret, expirationMinutes, Clock.systemUTC());
    }

    JwtService(String base64Secret, long expirationMinutes, Clock clock) {
        if (expirationMinutes <= 0) {
            throw new IllegalStateException(
                    "agripredict.jwt.expiration-minutes must be greater than zero");
        }
        this.signingKey = buildSigningKey(base64Secret);
        this.expiration = Duration.ofMinutes(expirationMinutes);
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public String generateAccessToken(User user) {
        Objects.requireNonNull(user, "user must not be null");
        UUID userId = Objects.requireNonNull(user.getId(), "user id must not be null");
        Instant issuedAt = clock.instant();
        Instant expiresAt = issuedAt.plus(expiration);

        return Jwts.builder()
                .issuer(ISSUER)
                .subject(userId.toString())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public long getExpirationSeconds() {
        return expiration.toSeconds();
    }

    public UUID parseUserId(String token) {
        Objects.requireNonNull(token, "token must not be null");

        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(ISSUER)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String subject = claims.getSubject();
        if (subject == null) {
            throw new JwtException("JWT subject is missing");
        }

        try {
            return UUID.fromString(subject);
        } catch (IllegalArgumentException ex) {
            throw new JwtException("JWT subject is not a valid user id", ex);
        }
    }

    private static SecretKey buildSigningKey(String base64Secret) {
        if (base64Secret == null || base64Secret.isBlank()) {
            throw new IllegalStateException("agripredict.jwt.secret must not be blank");
        }

        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(base64Secret.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "agripredict.jwt.secret must be valid Base64", ex);
        }

        if (keyBytes.length < MIN_KEY_BYTES) {
            throw new IllegalStateException(
                    "agripredict.jwt.secret must decode to at least 32 bytes");
        }

        return Keys.hmacShaKeyFor(keyBytes);
    }
}
