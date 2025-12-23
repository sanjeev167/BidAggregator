package com.pxil.config.jwt;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import com.pxil.entities.sec.AppUser;
import com.pxil.entities.sec.UserToken;
import com.pxil.repo.sec.UserTokenRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

/**
 * JwtService
 *
 * <p>
 * Provides JWT token management for the BidAggregator application. Handles
 * token creation, signing, validation, and persistence for authenticated users.
 * </p>
 *
 * <h3>Responsibilities</h3>
 * <ul>
 * <li>Generate access and refresh tokens for {@link AppUser}</li>
 * <li>Sign tokens using application-specific {@link JwtProperties}</li>
 * <li>Persist {@link UserToken} entities via {@link UserTokenRepository}</li>
 * <li>Parse and validate JWT tokens</li>
 * <li>Provide utility methods for token TTL and hashing</li>
 * </ul>
 *
 * <h3>Security Notes</h3>
 * <ul>
 * <li>Token signing uses HMAC SHA algorithm specified in
 * {@link JwtProperties}</li>
 * <li>Refresh tokens are stored as MD5 hashes for extra safety</li>
 * <li>Claims include userId and username for traceability</li>
 * </ul>
 *
 * <h3>Logging</h3>
 * <ul>
 * <li>Structured logging for token creation and parsing</li>
 * <li>Traceability includes tokenId, subject, and userId</li>
 * </ul>
 *
 * <p>
 * Author: Sanjeev Kumar<br>
 * Since: 13-Dec-2025
 * </p>
 */
@Service
public class JwtService {

	private static final Logger log = LoggerFactory.getLogger(JwtService.class);

	private final JwtProperties jwtProperties;
	private final UserTokenRepository tokenRepo;

	public JwtService(JwtProperties jwtProperties, UserTokenRepository tokenRepo) {
		this.jwtProperties = jwtProperties;
		this.tokenRepo = tokenRepo;
	}

	/**
	 * Generates a user token with the given claims and TTL.
	 */
	public UserToken generateUserToken(AppUser user, Map<String, Object> claims, long ttlMs) {
		return generateTokenInternal(user.getUsername(), claims, ttlMs, user);
	}

	/**
	 * Internal token generation method.
	 *
	 * <p>
	 * Creates a JWT with the provided claims, subject, and TTL. Defensive copy of
	 * claims is made to avoid modifying immutable maps.
	 * </p>
	 */
	private UserToken generateTokenInternal(String subject, Map<String, Object> claims, long ttlMs, AppUser user) {
		OffsetDateTime now = OffsetDateTime.now();
		UUID tokenId = UUID.randomUUID();

		Map<String, Object> jwtClaims = new HashMap<>(claims);

		log.debug("[JWT-CREATE] Claims input type={} | mutableCopyCreated=true",
				claims != null ? claims.getClass().getName() : "null");

		if (user != null) {
			jwtClaims.put("userId", user.getId().toString());
			jwtClaims.put("username", user.getUsername());
		}

		log.debug("[JWT-CREATE] Creating token | tokenId={} | subject={} | userId={}", tokenId, subject,
				user != null ? user.getId() : "N/A");

		String jwt = Jwts.builder().setId(tokenId.toString()).setSubject(subject).setIssuer(jwtProperties.getIssuer())
				.setAudience(jwtProperties.getAudience()).setIssuedAt(Date.from(now.toInstant()))
				.setExpiration(Date.from(now.plusSeconds(ttlMs / 1000).toInstant())).addClaims(jwtClaims)
				.signWith(Keys.hmacShaKeyFor(jwtProperties.getSigningSecret().getBytes(StandardCharsets.UTF_8)),
						SignatureAlgorithm.forName(jwtProperties.getAlgorithm()))
				.compact();

		UserToken token = new UserToken();
		token.setId(tokenId);
		token.setUser(user);
		token.setAccessToken(jwt);
		token.setRefreshToken(hash(UUID.randomUUID().toString()));
		token.setIssuedAt(now);
		token.setExpiresAt(now.plusSeconds(ttlMs / 1000));
		token.setRevoked(false);

		log.debug("[JWT-CREATE] Token persisted | tokenId={} | expiresAt={}", tokenId, token.getExpiresAt());

		return tokenRepo.save(token);
	}

	/**
	 * Parses and validates a JWT token, returning claims.
	 *
	 * @throws JwtException if the token is invalid or expired
	 */
	@SuppressWarnings("unchecked")
	public JwtClaims parseAndValidate(String token) {
		try {
			Claims claims = Jwts.parserBuilder().requireIssuer(jwtProperties.getIssuer())
					.requireAudience(jwtProperties.getAudience())
					.setSigningKey(
							Keys.hmacShaKeyFor(jwtProperties.getSigningSecret().getBytes(StandardCharsets.UTF_8)))
					.build().parseClaimsJws(token).getBody();

			JwtClaims jwtClaims = new JwtClaims();
			jwtClaims.setTokenId(UUID.fromString(claims.getId()));
			jwtClaims.setUsername(claims.getSubject());

			String userIdClaim = claims.get("userId", String.class);
			if (userIdClaim != null) {
				jwtClaims.setUserId(UUID.fromString(userIdClaim));
			}

			jwtClaims.setIssuedAt(claims.getIssuedAt());
			jwtClaims.setExpiration(claims.getExpiration());

			log.debug("[JWT-PARSE] Token parsed | tokenId={} | subject={} | userId={}", jwtClaims.getTokenId(),
					jwtClaims.getUsername(), userIdClaim);

			return jwtClaims;

		} catch (JwtException | IllegalArgumentException ex) {
			log.error("[JWT-PARSE] Token validation failed", ex);
			throw new JwtException("Invalid or expired JWT token", ex);
		}
	}

	/**
	 * Computes MD5 hash of a string for refresh tokens.
	 */
	private String hash(String value) {
		return DigestUtils.md5DigestAsHex(value.getBytes(StandardCharsets.UTF_8));
	}

	/**
	 * Returns access token TTL in milliseconds.
	 */
	public long accessTokenTtlMs() {
		return jwtProperties.getAccessTokenValidityInMin() * 60_000L;
	}

	/**
	 * Returns refresh token TTL in milliseconds.
	 */
	public long refreshTokenTtlMs() {
		return jwtProperties.getRefreshTokenValidityInMin() * 60_000L;
	}
}
