
package com.example.ecommerce.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);
    
    @Value("${jwt.secret:ThisIsAVerySecureSecretKeyForJWTTokenGeneration12345}")
    private String secretKeyString;

    private SecretKey getSecretKey() {
        try {
            logger.debug("Decoding JWT secret key from Base64");
            byte[] keyBytes = Base64.getDecoder().decode(secretKeyString);
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (IllegalArgumentException e) {
            logger.debug("JWT secret key not Base64 encoded, using as raw string");
            return Keys.hmacShaKeyFor(secretKeyString.getBytes());
        }
    }

    public String extractUsername(String token) {
        try {
            String username = extractClaim(token, Claims::getSubject);
            logger.debug("Extracted username from token: {}", username);
            return username;
        } catch (Exception e) {
            logger.error("Error extracting username from token: {}", e.getMessage());
            return null;
        }
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claimsResolver.apply(claims);
    }

    public String generateToken(String username, String role) {
        logger.info("Generating JWT token for user: {} with role: {}", username, role);
        String token = Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10))
                .signWith(getSecretKey())
                .compact();
        logger.debug("JWT token generated successfully, length: {}", token.length());
        return token;
    }

    public Boolean validateToken(String token, String username) {
        try {
            logger.debug("Validating token for username: {}", username);
            final String extractedUsername = extractUsername(token);
            final Date expiration = getExpirationDateFromToken(token);
            boolean isValid = (extractedUsername != null && extractedUsername.equals(username) && !expiration.before(new Date()));
            logger.debug("Token validation result: {} | Extracted: {} | Expected: {}", isValid, extractedUsername, username);
            return isValid;
        } catch (Exception e) {
            logger.error("Error validating token: {}", e.getMessage());
            return false;
        }
    }

    public String extractRole(String token) {
        try {
            String role = extractClaim(token, claims -> claims.get("role", String.class));
            logger.debug("Extracted role from token: {}", role);
            return role;
        } catch (Exception e) {
            logger.error("Error extracting role from token: {}", e.getMessage());
            return null;
        }
    }

    public Long getTokenExpirationTime() {
        return 1000 * 60 * 60 * 10 / 1000L;
    }

    public Date getExpirationDateFromToken(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}
