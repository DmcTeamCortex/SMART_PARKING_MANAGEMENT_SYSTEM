package com.smartparking.Service;

import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	 private final String SECRET_KEY =
	            "SmartParkingManagementSystemSecretKey2026";

	    private Key getSigningKey() {
	        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
	    }

	    // Generate JWT token
	    public String generateToken(String email, String role) {

	        return Jwts.builder()
	                .subject(email)
	                .claim("role", role)
	                .issuedAt(new Date())
	                .expiration(new Date(System.currentTimeMillis() + 86400000))
	                .signWith(getSigningKey())
	                .compact();
	    }

	    // Extract email from token
	    public String extractEmail(String token) {
	        return extractAllClaims(token).getSubject();
	    }

	    // Extract claims
	    private Claims extractAllClaims(String token) {
	        return Jwts.parser()
	                .verifyWith((javax.crypto.SecretKey) getSigningKey())
	                .build()
	                .parseSignedClaims(token)
	                .getPayload();
	    }

	    // Validate token
	    public boolean validateToken(String token, String email) {

	        String tokenEmail = extractEmail(token);

	        return tokenEmail.equals(email)
	                && extractAllClaims(token).getExpiration().after(new Date());
	    }
}
