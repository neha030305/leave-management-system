package com.leaveEmp.Security;

import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	    private final String SECRET = "mysecretkeymysecretkeymysecretkey"; // 32+ chars
	    private final long EXPIRATION = 1000 * 60 * 60; // 1 hour

	    private Key getSignKey() {
	        return Keys.hmacShaKeyFor(SECRET.getBytes());
	    }

	    public String generateToken(String email, String role) {
	        return Jwts.builder()
	                .setSubject(email)
	                .claim("role", role)
	                .setIssuedAt(new Date())
	                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1 hour
	                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes()), SignatureAlgorithm.HS256)
	                .compact();
	    }


	    public String extractEmail(String token) {
	        return getClaims(token).getSubject();
	    }

	    public String extractRole(String token) {
	        return getClaims(token).get("role", String.class);
	    }

	    public boolean isValid(String token) {
	        return !getClaims(token).getExpiration().before(new Date());
	    }

	    private Claims getClaims(String token) {
	        return Jwts.parserBuilder()
	                .setSigningKey(SECRET.getBytes())
	                .build()
	                .parseClaimsJws(token)
	                .getBody();
	    }
}
