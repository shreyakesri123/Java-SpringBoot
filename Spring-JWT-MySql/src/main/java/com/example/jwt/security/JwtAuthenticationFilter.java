package com.example.jwt.security;

import com.example.jwt.service.CustomUserDetailsService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
/**
 * intercept incoming HTTP requests, extract the JWT token, validate it,
 *  identify the user and authenticate that user in Spring Security.
 */

// @Component tells Spring to create and manage this class as a bean.
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // JwtService is responsible for extracting information from JWT
    // and validating the token.
    private final JwtService jwtService;

    // This service loads user details from MySQL using email.
    private final CustomUserDetailsService userDetailsService;


    // Constructor injection: Spring automatically provides both objects.
    public JwtAuthenticationFilter(
            JwtService jwtService,
            CustomUserDetailsService userDetailsService) {

        // Store the injected JwtService object.
        this.jwtService = jwtService;

        // Store the injected CustomUserDetailsService object.
        this.userDetailsService = userDetailsService;
    }


    // This method is automatically executed for incoming HTTP requests.
    // OncePerRequestFilter ensures this filter runs once per request
    // within a single request dispatch.
    @Override
    protected void doFilterInternal(

            // Contains request information such as URL, method and headers.
            HttpServletRequest request,

            // Used to send a response back to the client.
            HttpServletResponse response,

            // Passes the request to the next filter in the security chain.
            FilterChain filterChain)

            // Handles servlet-related exceptions.
            throws ServletException, IOException {


        // Read the Authorization header from the HTTP request.
        // Example: Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
        String authHeader = request.getHeader("Authorization");


        // Check two conditions:
        // 1. Authorization header is missing.
        // 2. Authorization header does not start with "Bearer ".
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {

            // Continue processing the request through the next filter.
            // This allows public APIs like register and login to work
            // without requiring a JWT token.
            filterChain.doFilter(request, response);

            // Stop executing the remaining code in this filter method.
            return;
        }


        // Remove "Bearer " from the header.
        // substring(7) extracts the actual JWT token.
        String token = authHeader.substring(7);


        // try block contains JWT extraction and validation logic.
        try {

            // Extract the email (username) stored inside the JWT token.
            String email = jwtService.extractUsername(token);


            // Check two conditions:
            // 1. Email must not be null.
            // 2. SecurityContext must not already contain authentication.
            if (email != null &&
                SecurityContextHolder.getContext().getAuthentication() == null) {


                // Find the user in MySQL using the extracted email.
                // Returns the User object implementing UserDetails.
                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(email);


                // Check whether the JWT is valid for this user.
                // Typically checks token signature and expiration,
                // and verifies that the token belongs to this user.
                if (jwtService.isTokenValid(token, userDetails)) {


                    // Create an authentication object.
                    // This tells Spring Security that the user is authenticated.
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(

                                    // The authenticated user details.
                                    userDetails,

                                    // No password is needed here because
                                    // authentication is based on the JWT.
                                    null,

                                    // Pass the user's roles and authorities.
                                    // Example: ROLE_USER or ROLE_ADMIN.
                                    userDetails.getAuthorities()
                            );


                    // Get the current Spring Security context
                    // and store the authenticated user inside it.
                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }
            }


        // Catch JWT-related errors such as invalid signature or expiry.
        } catch (io.jsonwebtoken.JwtException |

                 // Also catches invalid arguments, such as malformed tokens.
                 IllegalArgumentException ex) {


            // Remove any existing authentication information.
            SecurityContextHolder.clearContext();


            // Send HTTP 401 Unauthorized to the client.
            // This indicates that the supplied JWT is invalid or expired.
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired JWT token"
            );

            // Stop processing this request.
            return;


        // Catch the exception when the email in the token
        // does not correspond to a user in MySQL.
        } catch (org.springframework.security.core.userdetails.UsernameNotFoundException ex) {


            // Clear the current authentication information.
            SecurityContextHolder.clearContext();


            // Return HTTP 401 Unauthorized.
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "User not found"
            );

            // Stop processing this request.
            return;
        }


        // Continue to the next filter in the Spring Security filter chain.
        // If authentication was successful, the next filters and controllers
        // can access the authenticated user through SecurityContextHolder.
        filterChain.doFilter(request, response);
    }
}
