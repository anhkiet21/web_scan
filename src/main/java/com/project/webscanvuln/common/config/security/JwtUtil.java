package com.project.webscanvuln.common.config.security;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;
import io.jsonwebtoken.Claims;


@Component
public class JwtUtil {
    private final Key secretAccessKey;
    private final Key secretRefreshKey;

    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;

    public JwtUtil(
            @Value("${jwt.access.secret}") String accessSecret,
            @Value("${jwt.refresh.secret}") String refreshSecret,
            @Value("${jwt.access.expiration-ms:900000}") long accessTokenExpiration,
            @Value("${jwt.refresh.expiration-ms:604800000}") long refreshTokenExpiration) {
        this.secretAccessKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(accessSecret));
        this.secretRefreshKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(refreshSecret));
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    public String generateAccessToken(CustomUserDetails userDetails) {
        return Jwts.builder()
                .setSubject(userDetails.getId())
                .claim("role", userDetails.getAuthorities().iterator().next().getAuthority())
                .claim("username", userDetails.getUsername())
                .claim("email", userDetails.getEmail())
                .claim("status", userDetails.getStatus())
                .claim("avatarUrl", userDetails.getAvatarUrl())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .signWith(secretAccessKey)
                .compact();
    }

    public String generateRefreshToken(CustomUserDetails userDetails) {
        return Jwts.builder()
                .setSubject(userDetails.getId())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(secretRefreshKey)
                .compact();
    }

    //check token co hop le hay khong
    public boolean validateAccessToken(String token) {
        return validateToken(token, secretAccessKey);
    }

    public boolean validateRefreshToken(String token) {
        return validateToken(token, secretRefreshKey);
    }

    private boolean validateToken(String token, Key secretKey) {
        try {
            Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token);
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    //check token da het han hay chua
    public boolean isAccessTokenExpired(String token) {
        return isTokenExpired(token, secretAccessKey);
    }

    public boolean isRefreshTokenExpired(String token) {
        return isTokenExpired(token, secretRefreshKey);
    }

    private boolean isTokenExpired(String token, Key secretKey) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
    //lay thoi gian het han cua token
    public Date getAccessTokenExpiration(String token) {
        return getTokenExpiration(token, secretAccessKey);
    }

    public Date getRefreshTokenExpiration(String token) {
        return getTokenExpiration(token, secretRefreshKey);
    }

    private Date getTokenExpiration(String token, Key secretKey) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getExpiration();
        } catch (Exception e) {
            return null;
        }
    }

    public Key getSecretAccessKey() {
        return secretAccessKey;
    }

    public Claims getClaimsFromAccessToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(secretAccessKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }

    public Claims getClaimsFromRefreshToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(secretRefreshKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }

    public String getUserIdFromAccessToken(String token) {
        Claims claims = getClaimsFromAccessToken(token);
        return claims != null ? claims.getSubject() : null;
    }

    public String getUserIdFromRefreshToken(String token) {
        Claims claims = getClaimsFromRefreshToken(token);
        return claims != null ? claims.getSubject() : null;
    }
}