package com.lab.Geotech.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.JwtParser;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    private final SecretKey accessKey;
    private final SecretKey refreshKey;

    // 15 min access, 14 days refresh (adjust if you prefer)
    private final long accessTtlMs;
    private final long refreshTtlMs;

    private final JwtParser accessParser;
    private final JwtParser refreshParser;

    public JwtUtil(
            @Value("${jwt.access.secret:default-access-secret-please-change}") String accessSecret,
            @Value("${jwt.refresh.secret:default-refresh-secret-please-change}") String refreshSecret,
            @Value("${jwt.access.exp.ms:900000}") long accessTtlMs,       // 15 min
            @Value("${jwt.refresh.exp.ms:1209600000}") long refreshTtlMs  // 14 days
    ) {
        this.accessKey = Keys.hmacShaKeyFor(accessSecret.getBytes());
        this.refreshKey = Keys.hmacShaKeyFor(refreshSecret.getBytes());
        this.accessTtlMs = accessTtlMs;
        this.refreshTtlMs = refreshTtlMs;

        this.accessParser = Jwts.parserBuilder()
                .setSigningKey(accessKey)
                .setAllowedClockSkewSeconds(60)  // small skew
                .build();

        this.refreshParser = Jwts.parserBuilder()
                .setSigningKey(refreshKey)
                .setAllowedClockSkewSeconds(60)
                .build();
    }

    // ===== Access token API =====
    public String generateAccessToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(Instant.now().toEpochMilli() + accessTtlMs))
                .signWith(accessKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims extractAccessClaims(String token) {
        return accessParser.parseClaimsJws(token).getBody();
    }

    // ===== Refresh token API =====
    public String generateRefreshToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(Instant.now().toEpochMilli() + refreshTtlMs))
                .signWith(refreshKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims extractRefreshClaims(String token) {
        return refreshParser.parseClaimsJws(token).getBody();
    }

    // ===== Common helpers =====
    public String extractUsername(String token) {
        // default to access parser here; callers should use appropriate parser
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        // By default parse with access key; for refresh, call extractRefreshClaims directly
        return resolver.apply(accessParser.parseClaimsJws(token).getBody());
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isExpired(token));
    }

    // Build an Authentication object the same way you already do in your project
    public org.springframework.security.authentication.UsernamePasswordAuthenticationToken
    buildAuthentication(UserDetails userDetails) {
        return new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );
    }
}
