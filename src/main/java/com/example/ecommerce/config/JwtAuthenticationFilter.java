package com.example.ecommerce.config;

import com.example.ecommerce.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        
        logger.debug("=== JWT Filter Processing ===");
        logger.debug("Request URI: {} | Method: {}", requestURI, method);
        logger.debug("Authorization Header: {}", request.getHeader("Authorization"));
        
        // Skip filtering for auth endpoints
        if (requestURI.startsWith("/api/auth")) {
            logger.debug("Skipping filter for auth endpoint: {}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }
        
        // Skip filtering for Swagger endpoints
        if (requestURI.startsWith("/swagger-ui") || requestURI.startsWith("/v3/api-docs") 
            || requestURI.startsWith("/swagger-resources") || requestURI.startsWith("/webjars")) {
            logger.debug("Skipping filter for Swagger endpoint: {}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }
        
        String authHeader = request.getHeader("Authorization");
        String jwt = null;

        // Handle both "Bearer TOKEN" and just "TOKEN" formats
        if (authHeader != null) {
            if (authHeader.startsWith("Bearer ")) {
                jwt = authHeader.substring(7);
                logger.debug("JWT extracted with Bearer prefix, length: {}", jwt != null ? jwt.length() : 0);
            } else {
                // Swagger might send token without "Bearer " prefix
                jwt = authHeader;
                logger.debug("JWT extracted without Bearer prefix, length: {}", jwt != null ? jwt.length() : 0);
            }
        } else {
            logger.debug("No Authorization header found");
        }

        if (jwt != null) {
            try {
                logger.debug("Attempting to validate JWT token");
                String username = jwtUtil.extractUsername(jwt);
                String role = jwtUtil.extractRole(jwt);
                
                logger.debug("Extracted username: {}, role: {}", username, role);
                
                if (username != null && jwtUtil.validateToken(jwt, username)) {
                    logger.info("JWT validation successful for user: {}", username);
                    List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                    if (role != null && !role.isEmpty()) {
                        authorities.add(new SimpleGrantedAuthority(role));
                        logger.debug("Added authority: {}", role);
                    }
                    
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            username, null, authorities);
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    logger.info("Authentication set in SecurityContext for user: {}", username);
                } else {
                    logger.warn("JWT validation failed for token");
                }
            } catch (Exception e) {
                logger.error("Error processing JWT token: {}", e.getMessage(), e);
                // Invalid token - continue without authentication
            }
        } else {
            logger.debug("No JWT token found, proceeding without authentication");
        }
        
        filterChain.doFilter(request, response);
    }
}

