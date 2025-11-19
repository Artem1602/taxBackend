package com.taxes.taxBackend.jwt.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtUtil {

	// TODO: Replace this with external configuration (e.g., from application properties)
	// This is the secret key used to sign the JWT. It should be kept secure and not hard-coded in production.
	private static final String SECRET_KEY = "c3VwZXItaGVsbVwZXItaGVsbG8td29ybGQtbm93c2VkQtbm93c2Vk";

	// SecretKey object generated from the secret key, used for signing the JWT.
	private final SecretKey secretKey;

	// Static initializer block that decodes the secret key from Base64 and generates the SecretKey object.
	{
		byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY); // Decode the Base64 encoded secret key
		secretKey = Keys.hmacShaKeyFor(keyBytes); // Generate the SecretKey using HMAC SHA algorithm
	}

	// Method to create a JWT token with claims and subject (usually the username).
	private String createToken(Map<String, Object> claims, String subject) {
		return Jwts.builder() // Start building the JWT
				.claims(claims) // Add claims to the JWT payload
				.subject(subject) // Set the subject, typically the username of the user
				.issuedAt(new Date(System.currentTimeMillis())) // Set the current timestamp as the issued time
				.expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // Set expiration time to 10
																						// hours from now
				.signWith(secretKey, Jwts.SIG.HS256) // Sign the JWT with the secret key and specify the algorithm
				.compact(); // Compact the JWT to a URL-safe string
	}

	// Method to generate a token for a specific user. It uses the createToken method internally.
	public String generateToken(UserDetails userDetails) {
		Map<String, Object> claims = new HashMap<>(); // Create an empty claims map
		return createToken(claims, userDetails.getUsername()); // Generate the token using the username as the subject
	}

	// Method to extract a specific claim from the JWT token using a function.
	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token); // Extract all claims from the token
		return claimsResolver.apply(claims); // Apply the provided function to the claims and return the result
	}

	// Method to extract all claims from the JWT token.
	private Claims extractAllClaims(String token) {
		return Jwts.parser() // Create a parser for the JWT
				.verifyWith(secretKey) // Set the signing key to validate the token's signature
				.build() // Build the parser
				.parseSignedClaims(token) // Parse the JWT token and extract claims from it
				.getPayload(); // Return the claims contained in the token's body
	}

	// private Claims extractAllClaims2(String token) {
	// return Jwts.parserBuilder()
	// .setSigningKey(secretKey) // Set the signing key to validate the token's signature
	// .build() // Build the parser
	// .parseClaimsJws(token) // Parse the JWT token and extract claims from it
	// .getBody(); // Return the claims contained in the token's body
	// }

	public Boolean validateToken(String token, UserDetails userDetails) {
		final String username = extractUsername(token);
		return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
	}

	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	private Boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}

	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

}
// Claims - are pieces of information asserted about the entity (typically, the user) and additional metadata.
// These are essentially key-value pairs within the JWT's payload that contain various data.
// Types of Claims:
//
// Registered Claims: Predefined claims that are not mandatory but are recommended to provide a set of useful,
// interoperable information. Examples include:
// iss (Issuer): Identifies who issued the token.
// sub (Subject): Identifies the principal that is the subject of the token.
// exp (Expiration): Identifies the expiration time of the token.
// iat (Issued At): Identifies the time at which the token was issued.
// Public Claims: Custom claims that are defined in the JWT for public use and should avoid collisions by using a URI as
// a name.
// Private Claims: Custom claims created to share information between parties that agree on using them and are not meant
// for public use.

// Subject - The subject claim (sub) is a registered claim that typically holds the unique identifier for the principal
// (usually a user) that the JWT represents.
// It answers the question, "Who is this token about?".