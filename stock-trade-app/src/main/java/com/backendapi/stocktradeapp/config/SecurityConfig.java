package com.backendapi.stocktradeapp.config;

import com.backendapi.stocktradeapp.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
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
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Security configuration for the application
 * Enables JWT Authentication following best practices:
 * - Stateless session management
 * - Token-based authentication
 * - Role-based access control
 * - Security headers
 * - CORS configuration
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@Slf4j
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Configure HTTP security with JWT Authentication
     * Best practices:
     * - Stateless sessions for REST APIs
     * - Bearer token authentication
     * - Proper authorization rules
     * - Security headers
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        log.info("Configuring security with JWT Authentication");

        http
                // Disable basic auth - using JWT instead
                .httpBasic(basic -> basic.disable())
                // Use stateless session management (JWT approach)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Add JWT filter before authentication filter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                // Authorize requests
                .authorizeHttpRequests(authz -> authz
                        // Public endpoints - no authentication required
                        .requestMatchers("/api/v1/health").permitAll()
                        .requestMatchers("/api/v1/auth/login").permitAll()
                        .requestMatchers("/api/v1/auth/refresh").permitAll()
                        // Swagger/OpenAPI endpoints - public for development, restrict in production
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-resources/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/h2-console/**").permitAll() // H2 console for development only
                        // All other endpoints require authentication
                        .anyRequest().authenticated()
                )
                // Add security headers (best practice)
                .headers(headers -> headers
                        .frameOptions(frame -> frame.disable()) // Allow H2 console in iframes
                        .xssProtection(xss -> xss.disable()) // XSS protection disabled for modern browsers
                        .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'"))
                )
                // CORS configuration - adjust for production
                .cors(cors -> cors.disable())
                // CSRF protection - disabled for REST APIs with JWT
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    /**
     * AuthenticationManager bean - required for authentication
     * Uses the authentication configuration from Spring Security
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * In-memory user details service with demo users
     * For production, replace with database-backed UserDetailsService
     * Best practice: Load users from database with proper role management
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

        log.info("Created demo users: admin (ADMIN, USER), trader (USER), user (USER)");

        return new InMemoryUserDetailsManager(admin, trader, user);
    }

    /**
     * Password encoder bean using BCrypt (best practice)
     * BCrypt automatically handles salt generation and is adaptive to computational power
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
