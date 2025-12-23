package com.pxil.config.jwt;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * JwtProperties
 *
 * <p>
 * Centralized configuration holder for all JWT-related properties used across
 * the BidAggregator application.
 * </p>
 *
 * <p>
 * Acts as a single source of truth for JWT configuration, including:
 * </p>
 * <ul>
 * <li>Signing secret</li>
 * <li>Cryptographic algorithm</li>
 * <li>Issuer and audience</li>
 * <li>Access token validity</li>
 * <li>Refresh token validity</li>
 * </ul>
 *
 * <h3>Configuration Sources</h3>
 * <p>
 * Values are resolved dynamically from Spring {@link Environment}, supporting:
 * </p>
 * <ul>
 * <li>application.properties</li>
 * <li>application-{profile}.properties</li>
 * <li>Environment variables</li>
 * <li>Externalized configuration (Docker, Kubernetes, Cloud)</li>
 * </ul>
 *
 * <p>
 * No secrets are hardcoded in source code, ensuring security compliance and
 * safe deployment.
 * </p>
 *
 * <h3>Usage</h3>
 * <ul>
 * <li>Consumed by {@link JwtService} during token generation</li>
 * <li>Used during JWT parsing and validation</li>
 * <li>Supports token lifecycle management</li>
 * </ul>
 *
 * <p>
 * <b>Author:</b> Sanjeev Kumar<br>
 * <b>Since:</b> 13-Dec-2025
 * </p>
 */

@Configuration
public class JwtProperties {

	/**
	 * Spring Environment abstraction used to read configuration from property
	 * files, profiles, and environment variables.
	 */
	private final Environment env;

	public JwtProperties(Environment env) {
		this.env = env;
	}

	// =========================================================================================
	// ACCESS TOKEN & JWT CORE CONFIGURATION
	// =========================================================================================

	/**
	 * Returns the signing secret used to cryptographically sign JWTs.
	 *
	 * <p>
	 * This property is mandatory and application startup will fail if it is
	 * missing.
	 * </p>
	 *
	 * @return signing secret key
	 */
	public String getSigningSecret() {
		return env.getRequiredProperty("pxil.api.jwt.signing-secret");
	}

	/**
	 * Returns legacy or alternate JWT secret if configured.
	 *
	 * <p>
	 * Kept for backward compatibility or migration scenarios.
	 * </p>
	 *
	 * @return JWT secret
	 */
	public String getJwtSecret() {
		return env.getRequiredProperty("pxil.api.jwtSecret");
	}

	/**
	 * Returns the JWT signing algorithm.
	 *
	 * <p>
	 * Defaults to <code>HS512</code> if not explicitly configured.
	 * </p>
	 *
	 * @return JWT algorithm
	 */
	public String getAlgorithm() {
		return env.getProperty("pxil.api.jwt.algorithm", "HS512");
	}

	/**
	 * Returns the JWT issuer claim (<code>iss</code>).
	 *
	 * <p>
	 * Used to identify the authority that issued the token.
	 * </p>
	 *
	 * @return issuer value
	 */
	public String getIssuer() {
		return env.getProperty("pxil.api.jwt.issuer", "pxil");
	}

	/**
	 * Returns the JWT audience claim (<code>aud</code>).
	 *
	 * <p>
	 * Used to restrict which clients can consume the token.
	 * </p>
	 *
	 * @return audience value
	 */
	public String getAudience() {
		return env.getProperty("pxil.api.jwt.audience", "pxil-clients");
	}

	/**
	 * Returns access token validity duration in minutes.
	 *
	 * <p>
	 * Default: <b>180 minutes (3 hours)</b>
	 * </p>
	 *
	 * @return access token validity in minutes
	 */
	public int getAccessTokenValidityInMin() {
		return Integer.parseInt(env.getProperty("pxil.api.jwtExpirationInMin", "180"));
	}

	/**
	 * Returns refresh token validity duration in minutes.
	 *
	 * <p>
	 * Default: <b>1440 minutes (24 hours)</b>
	 * </p>
	 *
	 * @return refresh token validity in minutes
	 */
	public int getRefreshTokenValidityInMin() {
		return Integer.parseInt(env.getProperty("pxil.api.jwtRefreshExpirationInMin", "1440"));
	}
}
