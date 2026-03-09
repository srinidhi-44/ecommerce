package com.example.ecommerce.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {
    private SecretKey secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256); 

    public String extractUsername(String token) {
        String username = extractClaim(token, Claims::getSubject);
        System.out.println("JwtUtil.extractUsername() - Extracted username: " + username);
        return username;
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        System.out.println("JwtUtil.extractClaim() - Extracting claim from token");
        final Claims claims = Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token).getBody();
        T result = claimsResolver.apply(claims);
        System.out.println("JwtUtil.extractClaim() - Claim extracted successfully");
        return result;
    }

    public String generateToken(String username, String role) {
        System.out.println("JwtUtil.generateToken() - Generating token for username: " + username + ", role: " + role);
        String token = Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) 
                .signWith(secretKey)
                .compact();
        System.out.println("JwtUtil.generateToken() - Token generated successfully");
        return token;
    }

    public Boolean validateToken(String token, String username) {
        System.out.println("JwtUtil.validateToken() - Validating token for username: " + username);
        try {
            final String extractedUsername = extractUsername(token);
            final Date expiration = getExpirationDateFromToken(token);
            boolean isValid = (extractedUsername.equals(username) && !expiration.before(new Date()));
            System.out.println("JwtUtil.validateToken() - Token validation result: " + isValid + 
                             " (username match: " + extractedUsername.equals(username) + 
                             ", not expired: " + !expiration.before(new Date()) + ")");
            return isValid;
        } catch (Exception e) {
            System.out.println("JwtUtil.validateToken() - Token validation failed with exception: " + e.getMessage());
            return false;
        }
    }

    public String extractRole(String token) {
        String role = extractClaim(token, claims -> claims.get("role", String.class));
        System.out.println("JwtUtil.extractRole() - Extracted role: " + role);
        return role;
    }

    public Long getTokenExpirationTime() {
        // Token expiration duration in seconds (10 hours)
        return 1000 * 60 * 60 * 10 / 1000L;
    }

    public Date getExpirationDateFromToken(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}