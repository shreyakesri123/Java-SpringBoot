
package com.example.jwt.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.jwt.service.CustomUserDetailsService;


// @Configuration tells Spring that this class contains security configuration
@Configuration
public class SecurityConfig {

    // Our custom JWT filter.
    // It checks the JWT token sent in the Authorization header.
    private final JwtAuthenticationFilter jwtFilter;

    // Our custom service that loads users from the MySQL database.
    private final CustomUserDetailsService userDetailsService;


    // Constructor injection:
    // Spring automatically provides the required objects.
    public SecurityConfig(
            JwtAuthenticationFilter jwtFilter,
            CustomUserDetailsService userDetailsService) {

        // Store the JWT filter object for later use.
        this.jwtFilter = jwtFilter;

        // Store the user details service object.
        this.userDetailsService = userDetailsService;
    }


    // @Bean tells Spring to create and manage this object.
    // PasswordEncoder is used to encrypt passwords.
    @Bean
    public PasswordEncoder passwordEncoder() {

        // BCryptPasswordEncoder converts plain passwords
        // into secure hashed passwords.
        return new BCryptPasswordEncoder();
    }


    // Creates an authentication provider.
    // This provider checks login credentials using MySQL user details.
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        // Create a DaoAuthenticationProvider object.
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        // Tell the provider where to find user information.
        // It calls loadUserByUsername() in CustomUserDetailsService.
        provider.setUserDetailsService(userDetailsService);

        // Tell the provider how to compare passwords.
        // It uses BCrypt to verify the entered password.
        provider.setPasswordEncoder(passwordEncoder());

        // Return the configured authentication provider.
        return provider;
    }


    // AuthenticationManager is responsible for processing login requests.
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {

        // Get the AuthenticationManager configured by Spring Security.
        return config.getAuthenticationManager();
    }


    // Defines the security rules for all incoming HTTP requests.
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            // Disable CSRF protection.
            // Useful for stateless REST APIs using JWT authentication.
            .csrf(csrf -> csrf.disable())


            // Configure how user sessions are managed.
            .sessionManagement(session ->
            session.sessionCreationPolicy(
                // STATELESS means Spring Security does not
                // create or maintain an HTTP session for authentication.
                SessionCreationPolicy.STATELESS))


            // Register our custom authentication provider.
            // It uses CustomUserDetailsService and BCrypt.
            .authenticationProvider(authenticationProvider())


            // Define which API endpoints are public
            // and which endpoints require authentication.
            .authorizeHttpRequests(auth -> auth

                // Allow registration, login and other auth endpoints
                // without requiring a JWT token.
                .requestMatchers("/api/auth/**", "/error").permitAll()

                // Every other endpoint requires authentication.
                .anyRequest().authenticated()
            )


            // Execute our JWT filter before Spring's
            // UsernamePasswordAuthenticationFilter.
            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );


        // Build and return the configured security filter chain.
        return http.build();
    }
}
