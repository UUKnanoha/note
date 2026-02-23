package com.note.platform.modules.auth.security;

import com.note.platform.modules.auth.domain.UserAccount;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class JwtService {

    private final JwtProperties properties;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
    }

    public String generateAccessToken(UserAccount user, boolean twoFactorVerified) {
        Instant now = Instant.now();
        Instant expireAt = now.plusSeconds(properties.getAccessTokenExpireMinutes() * 60L);
        return Jwts.builder()
                .issuer(properties.getIssuer())
                .subject(user.username())
                .claim("uid", user.id())
                .claim("role", user.normalizedRole())
                .claim("twoFactorVerified", twoFactorVerified)
                .claim("tokenType", TokenType.ACCESS.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expireAt))
                .signWith(signingKey())
                .compact();
    }

    public String generateTwoFactorAccessToken(UserAccount user) {
        Instant now = Instant.now();
        Instant expireAt = now.plusSeconds(properties.getTwoFactorTokenMinutes() * 60L);
        return Jwts.builder()
                .issuer(properties.getIssuer())
                .subject(user.username())
                .claim("uid", user.id())
                .claim("role", user.normalizedRole())
                .claim("twoFactorVerified", true)
                .claim("tokenType", TokenType.ACCESS.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expireAt))
                .signWith(signingKey())
                .compact();
    }

    public String generateRefreshToken(UserAccount user) {
        Instant now = Instant.now();
        Instant expireAt = now.plusSeconds(properties.getRefreshTokenExpireDays() * 24L * 60L * 60L);
        return Jwts.builder()
                .issuer(properties.getIssuer())
                .subject(user.username())
                .claim("uid", user.id())
                .claim("role", user.normalizedRole())
                .claim("tokenType", TokenType.REFRESH.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expireAt))
                .signWith(signingKey())
                .compact();
    }

    public Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signingKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
    }

    public AuthPrincipal parseAccessPrincipal(String token) {
        Claims claims = parseClaims(token);
        String type = claims.get("tokenType", String.class);
        if (!TokenType.ACCESS.name().equals(type)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid access token");
        }

        Number userIdNumber = claims.get("uid", Number.class);
        String username = claims.getSubject();
        String role = claims.get("role", String.class);
        Boolean twoFactorVerified = claims.get("twoFactorVerified", Boolean.class);

        if (userIdNumber == null || username == null || role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token payload");
        }

        return new AuthPrincipal(userIdNumber.longValue(), username, role, Boolean.TRUE.equals(twoFactorVerified));
    }

    public AuthPrincipal parseRefreshPrincipal(String token) {
        Claims claims = parseClaims(token);
        String type = claims.get("tokenType", String.class);
        if (!TokenType.REFRESH.name().equals(type)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }

        Number userIdNumber = claims.get("uid", Number.class);
        String username = claims.getSubject();
        String role = claims.get("role", String.class);
        if (userIdNumber == null || username == null || role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token payload");
        }
        return new AuthPrincipal(userIdNumber.longValue(), username, role, false);
    }

    public long accessTokenExpiresInSeconds() {
        return properties.getAccessTokenExpireMinutes() * 60L;
    }

    public LocalDateTime refreshTokenExpiresAtFromNow() {
        return LocalDateTime.now().plusDays(properties.getRefreshTokenExpireDays());
    }

    private SecretKey signingKey() {
        byte[] secretBytes;
        String secret = properties.getSecret();
        try {
            secretBytes = Decoders.BASE64.decode(secret);
        } catch (RuntimeException ex) {
            secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        }
        if (secretBytes.length < 32) {
            throw new IllegalStateException("JWT secret must be at least 32 bytes");
        }
        return Keys.hmacShaKeyFor(secretBytes);
    }
}
