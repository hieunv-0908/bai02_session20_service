package app.product.ex02.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.*;

@Service
public class JwtService {

	@Value("${jwt.secret-key:your-secret-key-that-is-at-least-256-bits-long-for-hs256-algorithm-please-change-this}")
	private String secretKey;

	@Value("${jwt.access-token-expiry:900000}") // 15 minutes in milliseconds
	private long accessTokenExpiration;

	@Value("${jwt.refresh-token-expiry:604800000}") // 7 days in milliseconds
	private long refreshTokenExpiration;

	private Key getSigningKey() {
		byte[] keyBytes = Base64.getDecoder().decode(secretKey);
		return Keys.hmacShaKeyFor(keyBytes);
	}

	public String generateAccessToken(String username, List<String> roles) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("roles", roles);
		return createToken(claims, username, accessTokenExpiration);
	}

	public String generateRefreshToken(String username) {
		Map<String, Object> claims = new HashMap<>();
		return createToken(claims, username, refreshTokenExpiration);
	}

	private String createToken(Map<String, Object> claims, String subject, long expiration) {
		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + expiration);

		return Jwts.builder()
				.claims(claims)
				.subject(subject)
				.issuedAt(now)
				.expiration(expiryDate)
				.signWith(getSigningKey(), SignatureAlgorithm.HS256)
				.compact();
	}

	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	@SuppressWarnings("unchecked")
	public List<String> extractRoles(String token) {
		Claims claims = extractAllClaims(token);
		return (List<String>) claims.get("roles", List.class);
	}

	public <T> T extractClaim(String token, java.util.function.Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parser()
				.setSigningKey(getSigningKey())
				.build()
				.parseClaimsJws(token)
				.getBody();
	}

	public boolean isTokenValid(String token) {
		try {
			Jwts.parser()
					.setSigningKey(getSigningKey())
					.build()
					.parseClaimsJws(token);
			return true;
		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}

	public boolean isTokenExpired(String token) {
		return extractClaim(token, Claims::getExpiration).before(new Date());
	}
}


