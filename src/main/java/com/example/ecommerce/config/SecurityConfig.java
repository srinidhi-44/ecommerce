package com.example.ecommerce.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        System.out.println("SecurityConfig.filterChain() - Configuring security filter chain");
        http
            // FIX 2: Disable CSRF so Postman can send POST requests
            .csrf(csrf -> {
                csrf.disable();
                System.out.println("SecurityConfig.filterChain() - CSRF disabled");
            })
            
            // Set session to stateless (required for JWT)
            .sessionManagement(session -> {
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
                System.out.println("SecurityConfig.filterChain() - Session management set to STATELESS");
            })
            
            // Handle exceptions for authentication and authorization
            .exceptionHandling(exception -> {
                exception.authenticationEntryPoint((request, response, authException) -> {
                    System.out.println("SecurityConfig - Handling authentication exception: " + authException.getMessage());
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType("application/json;charset=UTF-8");
                    response.setCharacterEncoding("UTF-8");
                    
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("errorCode", "AUTHENTICATION_FAILED");
                    errorResponse.put("message", "401 Unauthorized: " + authException.getMessage());
                    errorResponse.put("timestamp", LocalDateTime.now().toString());
                    errorResponse.put("path", request.getRequestURI());
                    
                    Map<String, String> fieldErrors = new HashMap<>();
                    fieldErrors.put("authentication", "Valid authentication token required");
                    errorResponse.put("fieldErrors", fieldErrors);
                    
                    try {
                        response.getWriter().write(new ObjectMapper().writeValueAsString(errorResponse));
                        response.getWriter().flush();
                    } catch (Exception e) {
                        System.err.println("Error writing authentication error response: " + e.getMessage());
                    }
                });
                
                exception.accessDeniedHandler((request, response, accessDeniedException) -> {
                    System.out.println("SecurityConfig - Handling access denied exception: " + accessDeniedException.getMessage());
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setContentType("application/json;charset=UTF-8");
                    response.setCharacterEncoding("UTF-8");
                    
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("errorCode", "ACCESS_DENIED");
                    errorResponse.put("message", "403 Forbidden: You don't have permission to access this resource");
                    errorResponse.put("timestamp", LocalDateTime.now().toString());
                    errorResponse.put("path", request.getRequestURI());
                    
                    Map<String, String> fieldErrors = new HashMap<>();
                    fieldErrors.put("authorization", "Insufficient permissions to access this resource");
                    fieldErrors.put("required_role", "Check your user roles and permissions");
                    errorResponse.put("fieldErrors", fieldErrors);
                    
                    try {
                        response.getWriter().write(new ObjectMapper().writeValueAsString(errorResponse));
                        response.getWriter().flush();
                    } catch (Exception e) {
                        System.err.println("Error writing authorization error response: " + e.getMessage());
                    }
                });
            })
            
            // Define who can access what based strictly on the 10 APIs requirement
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // Allow pre-flight requests
                .requestMatchers("/api/auth/**").permitAll() // Open to all (Auth register, login)
                .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**").permitAll() // Public access to view products
                .requestMatchers(HttpMethod.POST, "/api/products").hasAuthority("ROLE_ADMIN") // Admin only
                .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasAuthority("ROLE_ADMIN") // Admin only
                .requestMatchers("/error").permitAll() // Allow error responses to be shown
                .requestMatchers("/api/cart/**", "/api/orders/**").hasAuthority("ROLE_USER") // Users
                .anyRequest().authenticated() // Everything else needs a token
            )
            
            // FIX 4: Add JWT filter before UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        System.out.println("SecurityConfig.filterChain() - Security filter chain configured successfully");
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}