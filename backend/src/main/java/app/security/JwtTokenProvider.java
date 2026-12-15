package app.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-token-expiration}")
    private long accessTokenExpiration;

    // Generate signing key
    private SecretKey getSigningKey() {

        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);

        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Generate JWT access token
    public String generateAccessToken(
            String vendorId,
            String username,
            String role) {

        Date currentDate = new Date();

        Date expiryDate = new Date(
                currentDate.getTime() + accessTokenExpiration
        );

        return Jwts.builder()
                .subject(vendorId)
                .claim("username", username)
                .claim("role", role)
                .issuedAt(currentDate)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    // Extract vendor ID from token
    public String getVendorIdFromToken(String token) {

        return getClaims(token).getSubject();
    }

    // Extract username from token
    public String getUsernameFromToken(String token) {

        return getClaims(token).get("username", String.class);
    }

    // Extract role from token
    public String getRoleFromToken(String token) {

        return getClaims(token).get("role", String.class);
    }

    // Extract expiration date
    public Date getExpirationFromToken(String token) {

        return getClaims(token).getExpiration();
    }

    // Extract all claims after signature verification
    private Claims getClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Validate JWT token
    public boolean validateToken(String token) {

        try {

            getClaims(token);

            return true;

        } catch (JwtException | IllegalArgumentException e) {

            return false;
        }
    }

    // Get access token expiration in seconds
    public long getAccessTokenExpirationInSeconds() {

        return accessTokenExpiration / 1000;
    }
}