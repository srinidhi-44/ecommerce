package com.example.ecommerce.config;

import com.example.ecommerce.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        System.out.println("JwtAuthenticationFilter.doFilterInternal() - Processing request: " + method + " " + requestURI);
        
        String authHeader = request.getHeader("Authorization");
        System.out.println("JwtAuthenticationFilter.doFilterInternal() - Authorization header: " + 
                         (authHeader != null ? authHeader.substring(0, Math.min(20, authHeader.length())) + "..." : "null"));
        
        String username = null;
        String jwt = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            System.out.println("JwtAuthenticationFilter.doFilterInternal() - JWT token found, extracting username");
            try {
                username = jwtUtil.extractUsername(jwt);
                System.out.println("JwtAuthenticationFilter.doFilterInternal() - Username extracted: " + username);
            } catch (Exception e) {
                System.out.println("JwtAuthenticationFilter.doFilterInternal() - Unable to extract username from token: " + e.getMessage());
                throw new BadCredentialsException("Invalid JWT token: " + e.getMessage());
            }
        } else {
            System.out.println("JwtAuthenticationFilter.doFilterInternal() - No Bearer token found in request");
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            System.out.println("JwtAuthenticationFilter.doFilterInternal() - No existing authentication found, validating token");
            if (jwtUtil.validateToken(jwt, username)) {
                System.out.println("JwtAuthenticationFilter.doFilterInternal() - Token validation successful");
                String role = jwtUtil.extractRole(jwt);
                System.out.println("JwtAuthenticationFilter.doFilterInternal() - Extracted role from token: " + role);
                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                if (role != null && !role.isEmpty()) {
                    authorities.add(new SimpleGrantedAuthority(role));
                    System.out.println("JwtAuthenticationFilter.doFilterInternal() - Setting authorities: " + authorities);
                } else {
                    System.out.println("JwtAuthenticationFilter.doFilterInternal() - No role found in token, setting empty authorities");
                }
                
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        username, null, authorities);
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                System.out.println("JwtAuthenticationFilter.doFilterInternal() - Authentication set for user: " + username + " with authorities: " + authorities);
            } else {
                System.out.println("JwtAuthenticationFilter.doFilterInternal() - Token validation failed for user: " + username);
                throw new BadCredentialsException("Invalid or expired JWT token");
            }
        } else if (username != null) {
            System.out.println("JwtAuthenticationFilter.doFilterInternal() - Authentication already exists for user: " + username);
        } else {
            System.out.println("JwtAuthenticationFilter.doFilterInternal() - No username found, proceeding without authentication");
        }
        
        System.out.println("JwtAuthenticationFilter.doFilterInternal() - Continuing filter chain");
        filterChain.doFilter(request, response);
    }
}