package com.shopsphere_auth_service.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;

@Service
public class JwtService {

	@Value("${jwt.secret.api}")
	private String secretKey;

	@Value("${jwt.expiration-ms}")
	private long tokenExpiry;

	private SecretKey getSigningKey() {

		return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
	}

	public boolean validateToken(String token) {

		try {

			Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token);

			return true;

		} catch (ExpiredJwtException e) {
			System.err.println("JWT Token has expired: " + e.getMessage());

		} catch (SignatureException e) {
			System.err.println("JWT Signature is invalid: " + e.getMessage());

		} catch (MalformedJwtException e) {
			System.err.println("JWT Token is malformed: " + e.getMessage());

		} catch (Exception e) {
			System.err.println("Error validating JWT Token: " + e.getMessage());
		}

		return false;
	}

	public String extractUserId(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public String extractRole(String token) {
		return extractClaim(token, claims -> claims.get("role", String.class));
	}

	private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {

		Claims claims = extractAllClaims(token);

		return claims != null ? claimsResolver.apply(claims) : null;
	}

	public Claims extractAllClaims(String token) {

		try {

			return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();

		} catch (Exception e) {

			System.err.println("Error extracting claims from JWT Token: " + e.getMessage());

			return null;
		}
	}

<<<<<<< HEAD
	public String generateToken(
	        Long userId,
	        String email,
	        String role) {

	    return Jwts.builder()
	            .subject(email)
	            .claim("userId", userId)
	            .claim("role", role)
	            .issuedAt(new java.util.Date())
	            .expiration(
	                    new java.util.Date(
	                            System.currentTimeMillis() + tokenExpiry
	                    )
	            )
=======
	public String generateToken(String email, String role) {

	    return Jwts.builder()
	            .subject(email)
	            .claim("role", role)
	            .issuedAt(new java.util.Date())
	            .expiration(new java.util.Date(System.currentTimeMillis() + tokenExpiry))
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
	            .signWith(getSigningKey())
	            .compact();
	}
}