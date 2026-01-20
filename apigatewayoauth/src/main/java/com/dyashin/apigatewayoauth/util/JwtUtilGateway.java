package com.dyashin.apigatewayoauth.util;

import java.util.Base64;
import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtilGateway {

	  private final SecretKey key;

	    @Value("${jwt.expiration-ms:3600000}") // default 1 hour
	    private long jwtExpirationMs;

	    public JwtUtilGateway(@Value("${spring.jwt.secret}") String secret) {
	        this.key = Keys.hmacShaKeyFor(secret.getBytes());
	    }

	    // ✅Existing methods (validateToken, extractUsername, extractRole)...

	    public String generateToken(String username,String roles) {
	        return Jwts.builder()
	                .setSubject(username)
	                .claim("role","user")
	                .setIssuedAt(new Date())
	                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
	                .signWith(key, SignatureAlgorithm.HS256)
	                .compact();
	    }
    
}
