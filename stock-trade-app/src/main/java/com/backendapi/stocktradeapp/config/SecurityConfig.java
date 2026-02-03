package com.backendapi.stocktradeapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import lombok.extern.slf4j.Slf4j;

/**
 * Security configuration for the application
 * Enables Basic Authentication and secures all endpoints
 */
@Configuration
@EnableWebSecurity
@Slf4j
public class SecurityConfig {

    /**
     * Configure HTTP security with Basic Auth
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        log.info("Configuring security with Basic Authentication");

        http
                // Enable HTTP Basic authentication
                .httpBasic(basic -> basic.realmName("Stock Trade API"))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Authorize requests
                .authorizeHttpRequests(authz -> authz
                        // Public endpoints (if any)
                        .requestMatchers("/api/v1/health").permitAll()
                        // Swagger/OpenAPI endpoints - optional, adjust as needed
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-resources/**").permitAll()
                        // All other endpoints require authentication
                        .anyRequest().authenticated()
                )
                // CORS configuration
                .cors(cors -> cors.disable())
                // CSRF protection
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    /**
     * In-memory user details service with demo users
     * For production, replace with database-backed UserDetailsService
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        log.info("Initializing in-memory user details service");

        // Demo users for testing
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles("ADMIN", "USER")
                .build();

        UserDetails trader = User.builder()
                .username("trader")
                .password(passwordEncoder.encode("trader123"))
                .roles("USER")
                .build();

        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder.encode("user123"))
                .roles("USER")
                .build();

        log.info("Created demo users: admin, trader, user");

        return new InMemoryUserDetailsManager(admin, trader, user);
    }

    /**
     * Password encoder bean
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
