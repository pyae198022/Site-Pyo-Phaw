package com.agripredict.auth.security;

import com.agripredict.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.IncorrectClaimException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtServiceTest {

    private static final String SECRET = "c2FpdC1weW8tcGhhdy10ZXN0LW9ubHktand0LWtleSEh";
    private static final String OTHER_SECRET = Base64.getEncoder().encodeToString(
            "01234567890123456789012345678901".getBytes(StandardCharsets.UTF_8));
    private static final SecretKey KEY = Keys.hmacShaKeyFor(
            Base64.getDecoder().decode(SECRET));
    private static final UUID USER_ID =
            UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final Instant NOW = Instant.now().truncatedTo(ChronoUnit.SECONDS);

    private final User user = userWithId(USER_ID);

    @Test
    void generateAccessTokenProducesThreePartHs256Token() {
        String token = service(NOW, 30).generateAccessToken(user);

        assertThat(token.split("\\.")).hasSize(3);
        assertThat(Jwts.parser()
                .verifyWith(KEY)
                .build()
                .parseSignedClaims(token)
                .getHeader()
                .getAlgorithm()).isEqualTo("HS256");
    }

    @Test
    void tokenContainsOnlyStandardClaims() {
        String token = service(NOW, 30).generateAccessToken(user);
        Claims claims = claims(token, NOW);

        assertThat(claims.getIssuer()).isEqualTo(JwtService.ISSUER);
        assertThat(claims.getSubject()).isEqualTo(USER_ID.toString());
        assertThat(claims.getIssuedAt()).isEqualTo(Date.from(NOW));
        assertThat(claims.getExpiration())
                .isEqualTo(Date.from(NOW.plus(Duration.ofMinutes(30))));
        assertThat(claims.get("email")).isNull();
        assertThat(claims.get("role")).isNull();
        assertThat(claims.keySet()).containsExactlyInAnyOrder("iss", "sub", "iat", "exp");
    }

    @Test
    void exposesConfiguredExpirationInSeconds() {
        assertThat(service(NOW, 30).getExpirationSeconds()).isEqualTo(1800);
    }

    @Test
    void parseUserIdReturnsOriginalUserId() {
        JwtService service = service(NOW, 30);

        assertThat(service.parseUserId(service.generateAccessToken(user)))
                .isEqualTo(USER_ID);
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService service = service(NOW.minus(Duration.ofMinutes(31)), 30);
        String token = service.generateAccessToken(user);

        assertThatThrownBy(() -> service.parseUserId(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void tokenSignedWithDifferentKeyIsRejected() {
        JwtService otherService = service(OTHER_SECRET, NOW, 30);
        String token = otherService.generateAccessToken(user);

        assertThatThrownBy(() -> service(NOW, 30).parseUserId(token))
                .isInstanceOf(SignatureException.class);
    }

    @Test
    void tokenWithWrongIssuerIsRejected() {
        String token = Jwts.builder()
                .issuer("other-issuer")
                .subject(USER_ID.toString())
                .issuedAt(Date.from(NOW))
                .expiration(Date.from(NOW.plus(Duration.ofMinutes(30))))
                .signWith(KEY, Jwts.SIG.HS256)
                .compact();

        assertThatThrownBy(() -> service(NOW, 30).parseUserId(token))
                .isInstanceOf(IncorrectClaimException.class);
    }

    @Test
    void tokenWithNonUuidSubjectIsRejected() {
        String token = tokenWithSubject("not-a-uuid");

        assertThatThrownBy(() -> service(NOW, 30).parseUserId(token))
                .isInstanceOf(JwtException.class)
                .hasMessage("JWT subject is not a valid user id");
    }

    @Test
    void tokenWithMissingSubjectIsRejected() {
        String token = Jwts.builder()
                .issuer(JwtService.ISSUER)
                .issuedAt(Date.from(NOW))
                .expiration(Date.from(NOW.plus(Duration.ofMinutes(30))))
                .signWith(KEY, Jwts.SIG.HS256)
                .compact();

        assertThatThrownBy(() -> service(NOW, 30).parseUserId(token))
                .isInstanceOf(JwtException.class)
                .hasMessage("JWT subject is missing");
    }

    @Test
    void malformedTokenIsRejected() {
        assertThatThrownBy(() -> service(NOW, 30).parseUserId("not-a-jwt"))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtService service = service(NOW, 30);
        String token = service.generateAccessToken(user);
        String tampered = token.substring(0, token.length() - 1)
                + (token.endsWith("A") ? "B" : "A");

        assertThatThrownBy(() -> service.parseUserId(tampered))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void blankSecretIsRejected() {
        assertThatThrownBy(() -> service(null, NOW, 30))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("agripredict.jwt.secret must not be blank");
        assertThatThrownBy(() -> service("   ", NOW, 30))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("agripredict.jwt.secret must not be blank");
    }

    @Test
    void invalidBase64SecretIsRejected() {
        assertThatThrownBy(() -> service("not base64!!!", NOW, 30))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("agripredict.jwt.secret must be valid Base64");
    }

    @Test
    void shortSecretIsRejected() {
        String shortSecret = Base64.getEncoder().encodeToString(new byte[31]);

        assertThatThrownBy(() -> service(shortSecret, NOW, 30))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("agripredict.jwt.secret must decode to at least 32 bytes");
    }

    @Test
    void nonPositiveExpirationIsRejected() {
        assertThatThrownBy(() -> service(NOW, 0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("agripredict.jwt.expiration-minutes must be greater than zero");
        assertThatThrownBy(() -> service(NOW, -1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("agripredict.jwt.expiration-minutes must be greater than zero");
    }

    @Test
    void nullClockIsRejected() {
        assertThatThrownBy(() -> new JwtService(SECRET, 30, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("clock must not be null");
    }

    @Test
    void nullUserOrUserIdIsRejected() {
        JwtService service = service(NOW, 30);

        assertThatThrownBy(() -> service.generateAccessToken(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("user must not be null");

        User userWithoutId = mock(User.class);
        assertThatThrownBy(() -> service.generateAccessToken(userWithoutId))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("user id must not be null");
    }

    @Test
    void nullTokenIsRejected() {
        assertThatThrownBy(() -> service(NOW, 30).parseUserId(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("token must not be null");
    }

    private static JwtService service(Instant instant, long minutes) {
        return service(SECRET, instant, minutes);
    }

    private static JwtService service(String secret, Instant instant, long minutes) {
        return new JwtService(secret, minutes, Clock.fixed(instant, ZoneOffset.UTC));
    }

    private static Claims claims(String token, Instant instant) {
        return Jwts.parser()
                .verifyWith(KEY)
                .requireIssuer(JwtService.ISSUER)
                .clock(() -> Date.from(instant))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private static String tokenWithSubject(String subject) {
        return Jwts.builder()
                .issuer(JwtService.ISSUER)
                .subject(subject)
                .issuedAt(Date.from(NOW))
                .expiration(Date.from(NOW.plus(Duration.ofMinutes(30))))
                .signWith(KEY, Jwts.SIG.HS256)
                .compact();
    }

    private static User userWithId(UUID id) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(id);
        return user;
    }
}
