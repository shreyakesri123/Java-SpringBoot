
package com.example.jwt.security; // Defines the package where JwtService is located.

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service // Tells Spring that this is a service class and Spring should create its object (bean).
public class JwtService {

    // Creates a random secret key using the HS256 algorithm when the application starts.
    // This key is used to sign JWT tokens and verify their signatures.
    private final SecretKey signingKey = Jwts.SIG.HS256.key().build();

    // Reads the JWT expiration value from application.properties.
    // Example: 86400000 milliseconds means 24 hours.
    @Value("${jwt.expiration}")
    private long expiration;

    // Returns the secret key whenever another method needs it.
    // The same key must be used for generating and validating tokens.
    private SecretKey getSigningKey() {
        return signingKey; // Returns the randomly generated signing key.
    }

    // Generates a new JWT token for the given user.
    // UserDetails contains information about the authenticated user.
    public String generateToken(UserDetails userDetails) {

        // Starts building a new JWT token.
        return Jwts.builder()

                // Stores the user's username (email in our project) in the subject (sub) claim.
                .subject(userDetails.getUsername())

                // Stores the current date and time when the token is generated (iat).
                .issuedAt(new Date())

                // Sets the token's expiry date and time (exp).
                // Current time + expiration duration = token expiry time.
                .expiration(new Date(System.currentTimeMillis() + expiration))

                // Digitally signs the token using our secret key.
                // This helps detect whether someone has modified the token.
                .signWith(getSigningKey())

                // Converts the JWT builder into a final compact JWT string.
                .compact();
    }

    // Extracts the username (email) from the JWT token.
    public String extractUsername(String token) {

        // Extracts all claims from the token and returns its subject (email).
        return extractAllClaims(token).getSubject();
    }

    // Reads the claims from the JWT after verifying its signature.
    private Claims extractAllClaims(String token) {

        // Creates a JWT parser to read and verify the token.
        return Jwts.parser()

                // Uses our secret key to verify that the token was signed by the expected key.
                .verifyWith(getSigningKey())

                // Builds the JWT parser.
                .build()

                // Parses the signed JWT and verifies its signature and standard validity.
                .parseSignedClaims(token)

                // Returns the payload containing claims such as subject, issued time and expiry.
                .getPayload();
    }

    // Checks whether the JWT token belongs to the given user and is still valid.
    public boolean isTokenValid(
            String token, UserDetails userDetails) {

        // Extracts the email stored in the JWT token.
        String username = extractUsername(token);

        // First condition: email in the token must match the email of the loaded user.
        // Second condition: token expiry date must be later than the current date and time.
        // Both conditions must be true because we use the AND (&&) operator.
        return username.equals(userDetails.getUsername())

                // Gets the token's expiry date and checks whether it is still in the future.
                && extractAllClaims(token).getExpiration()

                // Returns true if the expiry date is after the current date and time.
                .after(new Date());
    }
}
